# Dojo TDD : Gestion de Bibliothèque (Boîte Noire vs Boîte Blanche)

Ce Dojo compare deux approches de tests pour un système de gestion de bibliothèque utilisant une stack Spring Boot moderne et une architecture hexagonale.

## 1. Stack Technique

- **Langage** : Java 17+
- **Framework** : Spring Boot 3.x
- **Interface** : API REST (Spring Web)
- **Persistance** : Spring Data JPA
- **Base de données** : H2 (Base de données en mémoire)
- **Documentation API** : OpenAPI 3 / Swagger UI
- **Tests** : JUnit 5, Mockito, AssertJ

---

## 2. Architecture Hexagonale (5 Modules)

Le projet est structuré en 5 modules distincts pour assurer une séparation claire des responsabilités :

1. **Module Exposition** : Contient les adaptateurs d'entrée. Ici, les classes `@RestController` qui exposent les points d'entrée (endpoints) de l'API REST.
2. **Module Application** : Contient les ports d'entrée (interfaces) et les services de Use Case qui orchestrent la logique métier.
3. **Module Domain** : Le cœur du système. Contient les entités métier et les règles de gestion pures. **Le domaine doit être riche (DDD)** : les entités portent leur propre logique et leur état (pas d'objets anémiques). Il contient aussi les ports de sortie (interfaces de repository).
4. **Module Infrastructure** : Contient les adaptateurs de sortie. Ici, l'implémentation JPA des repositories et la configuration H2.
5. **Module Configuration** : Point d'entrée de l'application. Configure l'injection de dépendances entre les modules, lance l'application Spring Boot, et expose l'interface Swagger UI ainsi qu'une redirection de la racine (`/`) vers la documentation.

---

## 3. Interface REST (Points d'entrée)

L'application expose une API REST documentée (Swagger/OpenAPI). Les principaux endpoints sont :

- **Adhérents** : `POST /api/adherents`, `GET /api/adherents`, `GET /api/adherents/{id}`.
- **Livres** : `POST /api/books`, `GET /api/books`, `GET /api/books/search`, `GET /api/books/{id}/history`.
- **Emprunts** : `POST /api/loans`, `PATCH /api/loans/return`, `GET /api/loans/overdue`.

> [!TIP]
> **Accès rapide** : La racine de l'application (`/`) redirige automatiquement vers l'interface Swagger UI (`/swagger-ui.html`).

---

## 4. Les Modules Fonctionnels

### A. Gestion des Adhérents

- **Inscrire un adhérent** : Validation du nom, email et majorité.
- **Consultation** : Détails, **Emprunts en cours** et **Historique complet**.

### B. Gestion des Livres (Ouvrages)

- **Ajouter un livre** : ISBN unique.
- **Consultation** : Statut actuel (Disponible/Emprunteur) et **Historique des emprunteurs**.

### C. Gestion des Emprunts

- **Enregistrer un emprunt** : Vérification de l'éligibilité et disponibilité.
- **Retourner un livre** : Mise à jour et calcul d'amende.

---

## 5. Initialisation des Données (Seeding H2)

Au démarrage, un `CommandLineRunner` (dans le module Configuration) peuple la base H2 avec un jeu de données initial (Adhérents, Livres, Emprunts passés et présents).

---

## 6. Structure de Comparaison des Tests

### Implémentation A (Boîte Blanche) - Focus Domaine & DDD

- **Cible** : Les classes du cœur métier (Module Domain).
- **Tests Unitaires** : Vérification des règles de gestion complexes au sein des entités. Mocking des interfaces externes si nécessaire.
- **Vérifications** : Focus sur la logique pure, l'absence d'objets anémiques et le respect des invariants métier.

### Implémentation B (Boîte Noire) - Focus Comportement & Interaction

- **Cible** : L'interface de l'hexagone (Module Application / Exposition).
- **Tests d'Intégration** : Teste la chaîne complète au travers des interfaces REST, du service jusqu'à l'Infrastructure (H2 réelle).
- **Vérifications** : Focus sur le comportement observable par l'utilisateur final et l'état cohérent du système après une interaction.

---

## 7. Exercice pour les Participants

1. **Analyser** : Étudier comment la structure hexagonale impacte la visibilité des classes pour les tests.
2. **Refactorer** : Déplacer une règle du module Application vers le module Domain.
3. **Observer** : Quelle suite de tests est impactée par ce changement structurel ?
