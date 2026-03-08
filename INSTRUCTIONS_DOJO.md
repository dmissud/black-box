# Dojo TDD : Évolution "Mineurs & Familles"

Bienvenue dans ce Dojo TDD. L'objectif est de faire évoluer le système de gestion de bibliothèque en comparant deux approches de tests : **Boîte Blanche (White Box)** et **Boîte Noire (Black Box)**.

## 1. Contexte Technique

- **Architecture** : Hexagonale.
- **Stack** : Java 17, Spring Boot 3.2, API REST (Swagger UI), H2.
- **Projets** :
  - `biblio-white-box` : Tests unitaires et d'intégration granulaires (Mocks).
  - `biblio-black-box` : Tests de scénarios complets via l'API REST (Dépôt réel).

## 2. Nouvelles Règles de Gestion (User Stories)

### US-1 : Catégorisation des Livres

Chaque livre doit désormais porter une étiquette de catégorie :

- **ENFANT** : Destiné aux plus jeunes.
- **TOUS_PUBLICS** : Accessible à tous.
- **ADULTE** : Contenu réservé aux personnes majeures.

### US-2 : Inscription des Mineurs

- Un adhérent est **Mineur** s'il a moins de 18 ans.
- Un mineur **doit** être rattaché à un adhérent Adulte (le responsable légal).
- Un adulte peut être responsable de plusieurs mineurs.

### US-3 : Contrôle Parental

- Un mineur **ne peut pas** emprunter un livre de catégorie `ADULTE`.
- Les catégories `ENFANT` et `TOUS_PUBLICS` sont autorisées.

### US-4 : Responsabilité Solidaire (Retards)

- Si un mineur a au moins un emprunt **en retard**, son responsable adulte est **bloqué** : il ne peut plus effectuer de nouvel emprunt pour lui-même jusqu'à ce que le mineur régularise sa situation.

---

## 3. Votre Mission

Implémentez ces évolutions en suivant votre stratégie de test respective :

### Équipe Boîte Blanche

1. Modifiez les entités et le domaine.
2. Ajoutez des tests unitaires sur `Adherent` et `Livre`.
3. Enrichissez `EmpruntServiceTest` en utilisant des **Mocks** pour simuler les relations parent/enfant et les retards.

### Équipe Boîte Noire

1. Modifiez les entités et l'infrastructure.
2. Mettez à jour vos scripts SQL d'initialisation (`data.sql`) avec une famille (1 parent, 2 enfants).
3. Créez des tests de scénarios dans `AdherentServiceBBTest` validant le blocage du parent via l'interface API REST.

## 4. Points de Vigilance

- Respectez le principe **"Tell, Don't Ask"** : c'est à l'objet `Adherent` de savoir s'il peut emprunter un livre donné. **Évitez les objets anémiques** : le domaine doit être riche et porter la logique métier, pas seulement des données.
- Attention aux impacts sur les tests existants (régression).
