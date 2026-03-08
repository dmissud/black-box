# Synthèse — Dojo TDD : Boîte Blanche vs Boîte Noire

> Projet : système de gestion de bibliothèque en architecture hexagonale (Spring Boot 3, H2, JUnit 5, API REST)
> Quatre User Stories implémentées dans les deux approches : US-1 (catégorie livre), US-2 (inscription mineur), US-3 (contrôle parental), US-4 (responsabilité solidaire)

---

## 1. Vue d'ensemble chiffrée

| Métrique | Boîte Blanche | Boîte Noire |
|---|---|---|
| Nombre de tests | **34** (20 domaine + 14 application) | **15** (intégration) |
| Frameworks de test | JUnit 5, Mockito, AssertJ | JUnit 5, AssertJ, Spring Boot Test |
| Temps d'exécution (mvn test) | ~0,7 s | ~3 s |
| Couverture de couches | Domaine + Application | Application + Infrastructure + SQL |
| Dépendance à la base de données | Aucune | H2 en mémoire |
| Fichiers de test | 5 fichiers (3 domaine + 2 application) | 3 fichiers (@SpringBootTest) |

---

## 2. Anatomie des tests par User Story

### US-1 — Catégorie des livres

**Boîte Blanche** (`LivreTest`, `LivreServiceTest`) :
```java
// Test domaine : vérifie l'existence et la valeur de l'enum
void livre_shouldHaveCategorie() {
    Livre livre = Livre.builder().categorie(Livre.CategorieLivre.TOUS_PUBLICS).build();
    assertThat(livre.getCategorie()).isEqualTo(Livre.CategorieLivre.TOUS_PUBLICS);
}
```
→ Test pur, sans Spring, sans base. Durée : < 1 ms.

**Boîte Noire** (`LivreServiceBNTest`) :
```java
// Test intégration : persistance + relecture en base
void ajouterLivre_shouldPersistCategorie() {
    Livre livre = livreService.ajouterLivre("ISBN-ADULTE", "Livre Adulte", "Auteur",
                                            Livre.CategorieLivre.ADULTE);
    var result = livreService.chercherParTitre("Livre Adulte");
    assertThat(result.get(0).getCategorie()).isEqualTo(Livre.CategorieLivre.ADULTE);
}
```
→ Vérifie le cycle complet : service → JPA → H2 → lecture en retour.

---

### US-2 — Inscription des mineurs

**Boîte Blanche** (`AdherentTest`, `AdherentServiceTest`) :
- `AdherentTest` : 7 tests unitaires sur `creerMineur()` / `isMineur()` — zéro infra
- `AdherentServiceTest` : vérifie que `inscrire()` appelle `repository.save()` avec `verify()`

**Boîte Noire** (`AdherentServiceBNTest`) :
- Crée un parent via l'API REST/Service, crée un mineur, relit en base via `listerTous()`
- Ne peut pas vérifier un appel à un repository (c'est une boîte noire)

**Différence clé** : la Boîte Blanche teste aussi les cas limites au niveau du domaine (`age >= 18` pour `creerMineur`, `null email`, etc.) dans des tests ultra-rapides. La Boîte Noire teste un scénario complet au travers de l'interface REST/Application.

---

### US-3 — Contrôle parental

**Boîte Blanche** — deux niveaux de tests :
1. `AdherentTest.ControleParentalTest` : 5 tests unitaires sur `verifierDroitEmprunt()`
   — teste tous les cas (ADULTE/ENFANT/TOUS_PUBLICS × mineur/adulte + categorie null)
2. `EmpruntServiceTest` : 1 test mock vérifiant que le service appelle la règle et n'appelle pas `empruntRepository.save()` en cas de rejet

**Boîte Noire** (`EmpruntServiceBNTest`) :
- 2 tests d'intégration : mineur + ADULTE → exception / mineur + ENFANT → succès
- La règle métier dans `Adherent` est implicitement couverte, sans être testée directement

**Avantage Boîte Blanche ici** : les cas limites (`categorie == null` → IllegalArgumentException) sont testés dans la Boîte Blanche mais absents de la Boîte Noire.

---

### US-4 — Responsabilité solidaire

**Boîte Blanche** (`EmpruntServiceTest`) :
```java
// Construit le scénario entier avec des objets Java, sans aucune persistence
when(adherentRepository.findByResponsableId(responsableId))
    .thenReturn(List.of(mineur));
when(empruntRepository.findByAdherentId(mineurId))
    .thenReturn(List.of(empruntEnRetard));

assertThatThrownBy(...)
    .hasMessage("Emprunt bloqué : un mineur dont vous êtes responsable a des emprunts en retard.");
verify(empruntRepository, never()).save(any(Emprunt.class));
```
→ Durée : 1 ms. Test entièrement déterministe. La date du retard est fixée arbitrairement.

**Boîte Noire** (`EmpruntServiceBNTest`) :
```java
// data.sql fournit la famille Dubois + l'emprunt en retard de Lucas (id=5)
assertThatThrownBy(() -> empruntService.enregistrerEmprunt(4L, livreDisponible.getId()))
    .isInstanceOf(IllegalStateException.class);
```
→ Vérifie le comportement à travers la vraie base H2 chargée par `data.sql`.

**Différence clé** : la Boîte Blanche teste aussi le cas inverse (mineur à jour → emprunt autorisé). La Boîte Noire ne teste qu'un seul sens.

---

## 3. Différences structurelles

### Organisation des fichiers de test

```
biblio-white-box/
├── biblio-domain/src/test/          ← Tests unitaires purs
│   ├── AdherentTest.java            (12 tests, ~1 ms)
│   ├── LivreTest.java               (4 tests, ~1 ms)
│   └── EmpruntTest.java             (4 tests, ~1 ms)
└── biblio-application/src/test/     ← Tests avec mocks
    ├── AdherentServiceTest.java     (3 tests, ~580 ms démarrage Mockito)
    ├── EmpruntServiceTest.java      (7 tests)
    └── LivreServiceTest.java        (4 tests)

biblio-black-box/
└── biblio-configuration/src/test/   ← Tous les tests d'intégration ici
    ├── AdherentServiceBNTest.java   (6 tests, ~2 s démarrage Spring)
    ├── EmpruntServiceBNTest.java    (6 tests)
    └── LivreServiceBNTest.java      (3 tests)
```

### Données de test

| | Boîte Blanche | Boîte Noire |
|---|---|---|
| Source | Objets Java construits dans le test | `data.sql` + objets créés via services |
| Contrôle | Total (chaque valeur est explicite) | Partiel (data.sql est externe au test) |
| Réutilisation | Aucune (chaque test est autonome) | `data.sql` partagé entre tous les tests |
| Effets de bord | Impossibles (pas de DB) | Gérés par `@Transactional` (rollback) |

---

## 4. Ce que chaque approche détecte (et ne détecte pas)

### Boîte Blanche détecte :
- ✅ Les bugs dans les règles métier du domaine riche (ex: mauvais seuil d'âge)
- ✅ Les mauvaises orchestrations du service (ex: `save()` appelé deux fois)
- ✅ Les régressions sur les cas limites (null, valeurs extrêmes)
- ✅ Les violations du principe Tell Don't Ask dans le domaine (objets anémiques)
- ❌ Les bugs de mapping JPA (colonne mal nommée, enum non persisté)
- ❌ Les problèmes de transaction (flush, lazy-loading)
- ❌ Les conflits dans `data.sql` ou les migrations de schéma

### Boîte Noire détecte :
- ✅ Les bugs end-to-end (service → mapper → JPA → SQL → retour)
- ✅ Les problèmes d'initialisation de la base (data.sql, schéma)
- ✅ Les effets de bord entre couches (lazy loading, flush implicite)
- ✅ La cohérence du comportement observable pour un utilisateur final
- ❌ L'orchestration interne du service (impossible sans introspection)
- ❌ Les cas limites non couverts par les données de test
- ❌ L'isolation des règles métier (une régression peut masquer son origine)

---

## 5. Observations de mise en œuvre

### Complexité de setup

**Boîte Blanche** :
- Setup simple : `@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks`
- Chaque test configure ses propres `when(...).thenReturn(...)` → verbeux mais clair
- Refactor du domaine `Adherent.validerIdentite()` (méthode privée extraite) visible immédiatement en test

**Boîte Noire** :
- Setup plus délicat : `spring.jpa.defer-datasource-initialization=true` nécessaire pour que `data.sql` s'exécute après la création du schéma Hibernate
- Problème découvert : H2 ne met pas à jour les séquences IDENTITY lors d'inserts explicites → solution : `ALTER TABLE ... ALTER COLUMN id RESTART WITH 1000` dans `data.sql`
- Conflit entre `data.sql` (données permanentes) et tests `@Transactional` (données temporaires) → nécessite des titres uniques ou une connaissance du contenu de `data.sql`

### Cycle RED → GREEN

**Boîte Blanche** :
- RED immédiat : le test de compilation échoue dès que la factory ou la méthode domaine est absente
- GREEN précis : on sait exactement quelle méthode ou quel `verify()` manque
- REFACTOR guidé : le test `verify(repo, never()).save(any())` pousse à mettre la règle AVANT le `save()`

**Boîte Noire** :
- RED moins précis : un échec peut venir du domaine, du mapper, du SQL ou de Spring
- GREEN plus lent : `mvn test` démarre Spring + H2 + insère les données (~3s vs ~0,7s)
- REFACTOR limité : impossible de vérifier si la règle est bien dans `Adherent` plutôt que dans le service

---

## 6. Différences de design induites

### `Adherent.validerIdentite()` — Boîte Blanche seulement

La Boîte Blanche a refactorisé une méthode privée `validerIdentite()` commune à `creerNouveau()` et `creerMineur()`, guidée par la duplication visible dans les tests.

```java
// biblio-white-box
private static void validerIdentite(String nom, String email) {
    if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire.");
    if (email == null || !email.contains("@")) throw new IllegalArgumentException("L'email est invalide.");
}
```

La Boîte Noire a une duplication de code dans `creerNouveau()` et `creerMineur()` — non visible dans les tests d'intégration.

### `verifierDroitEmprunt(null)` — Boîte Blanche seulement

```java
// biblio-white-box : cas null testé explicitement
void verifierDroitEmprunt_shouldThrow_whenCategorieIsNull() {
    assertThatThrownBy(() -> adherent.verifierDroitEmprunt(null))
        .hasMessage("La catégorie du livre est obligatoire.");
}
```

Ce cas n'existe pas dans la Boîte Noire : la `CategorieLivre` d'un livre créé via le service ne peut pas être null si le service est bien implémenté. Mais en cas d'évolution (lecture d'un ancien livre sans catégorie), ce cas deviendrait un bug silencieux.

### Message d'erreur US-4

Les deux équipes ont choisi des messages différents :
- Boîte Blanche : `"Emprunt bloqué : un mineur dont vous êtes responsable a des emprunts en retard."`
- Boîte Noire : `"Le responsable ne peut pas emprunter : un de ses mineurs a un emprunt en retard."`

Révélateur : sans contrat commun sur les messages d'erreur, les deux implémentations divergent.

---

## 7. Complémentarité : ce que le dojo démontre

Les deux approches ne sont pas concurrentes — elles sont **complémentaires** :

```
┌─────────────────────────────────────────────────────────────────┐
│                    Pyramide de tests idéale                     │
│                                                                 │
│                    ╱╲  Boîte Noire (15)                        │
│                   ╱  ╲  @SpringBootTest + H2                   │
│                  ╱────╲                                         │
│                 ╱  BB  ╲  Boîte Blanche application (14)       │
│                ╱ mocks  ╲  @ExtendWith(MockitoExtension)        │
│               ╱──────────╲                                      │
│              ╱  BB domain ╲  Boîte Blanche domaine (20)        │
│             ╱   unitaires  ╲  JUnit pur, 0 dépendance          │
│            ╱────────────────╲                                   │
└─────────────────────────────────────────────────────────────────┘
```

| Niveau | Rôle | Approche |
|---|---|---|
| Tests domaine | Valider le domaine riche et protéger les règles métier (DDD) | Boîte Blanche |
| Tests service | Vérifier l'orchestration et le contrat des ports | Boîte Blanche |
| Tests intégration | Valider le comportement observable via l'interface REST | Boîte Noire |

**Règle pratique** : si un test Boîte Noire échoue, les tests Boîte Blanche aident à localiser l'origine du bug. Si tous les tests Boîte Blanche passent mais qu'un test Boîte Noire échoue, le problème est dans la couche infrastructure ou la configuration Spring.

---

## 8. Verdict

| Critère | Boîte Blanche | Boîte Noire |
|---|---|---|
| Vitesse d'exécution | ⭐⭐⭐⭐⭐ (~0,7 s) | ⭐⭐⭐ (~3 s) |
| Précision du diagnostic | ⭐⭐⭐⭐⭐ | ⭐⭐ |
| Couverture end-to-end | ⭐⭐ | ⭐⭐⭐⭐⭐ |
| Guidage du design | ⭐⭐⭐⭐⭐ | ⭐⭐ |
| Réalisme du test | ⭐⭐ | ⭐⭐⭐⭐⭐ |
| Facilité d'écriture | ⭐⭐⭐ (mocks verbeux) | ⭐⭐⭐⭐ (setup Spring réutilisé) |
| Détection des bugs infra | ❌ | ✅ |

**Recommandation** : utiliser les deux approches ensemble. La Boîte Blanche drive le design et documente les règles métier. La Boîte Noire valide que l'ensemble fonctionne en conditions réelles. Commencer Outside-In (Boîte Noire) pour définir le comportement attendu, puis descendre Inside-Out (Boîte Blanche) pour implémenter proprement les règles, puis remonter valider la colle avec la Boîte Noire.
