# Évaluation de la Refonte Globale : Ports, Stubs et Tests Use Case

Suite aux précisions apportées, il est nécessaire de revoir l'architecture et la stratégie de test des **deux projets** (`biblio-white-box` et `biblio-black-box`) afin d'appliquer strictement les principes de l'**Architecture Hexagonale**.

## 1. Constat Actuel

1.  **Absence de Ports IN / OUT explicites** : L'architecture actuelle utilise des Services (`AdherentService`, etc.) qui n'implémentent pas d'interfaces (Ports IN), et des `Repositories` (`AdherentRepository`, etc.) qui agissent implicitement comme Ports OUT, mais sans nomenclature claire ni séparation en packages dédiés.
2.  **Stratégie de Test Black Box (BB) inadéquate** : Les tests de la BB passent actuellement par l'interface REST (Spring `MockMvc`) et utilisent une base de données réelle (H2).
    *   *Attendu* : Les tests BB doivent cibler les **Use Cases** (les implémentations des Ports IN) directement, et simuler l'infrastructure via des **Stubs** implémentant les Ports OUT.
3.  **Nature des Stubs et Assertions** : 
    *   *Constat* : Un stub ne doit pas polluer l'interface du Port OUT avec des méthodes de vérification de test.
    *   *Attendu* : Le test de Use Case appelle le stub via l'interface du Port OUT (ex: `portOut.save()`), mais les assertions se font via des méthodes spécifiques exposées **seulement** par la classe Stub (ex: `assertThat(stub.containsAdherent("alice@email.com")).isTrue()`).

---

## 2. Plan d'Action Structurant (Pour les DEUX projets)

### A. Refonte Architecturale (Ports & Adapters formels)

1.  **Création du package `ports.in`** (dans `biblio-application` ou `biblio-domain` selon préférence, idéalement `application` pour l'orchestration) :
    *   Création des interfaces : `AdherentUseCase`, `BookUseCase`, `LoanUseCase`.
    *   Les services actuels (`AdherentService`, etc.) implémenteront ces interfaces.
2.  **Création du package `ports.out`** (dans `biblio-domain`) :
    *   Les interfaces existantes `AdherentRepository`, `BookRepository`, `LoanRepository` obtiendront un vrai rôle de Port OUT. Nous pouvons les renommer (`AdherentPort`, `BookPort`) ou les conserver telles quelles pourvu qu'elles soient dans `ports.out`.
3.  **Adaptation des Adapters** : 
    *   Les Repositories Spring Data (Infrastructure) implémenteront les Ports OUT.
    *   Les Controllers REST (Exposition) injecteront les Ports IN (`UseCase`) au lieu des implémentations concrètes (`Service`).

### B. Refonte Stratégie de Test (Black Box)

1.  **Création des Stubs** (dans `biblio-application/src/test/java/.../stubs`) :
    *   `InMemoryAdherentStub implements AdherentPort` (ou Repository).
    *   *Ajout de méthodes de test pures* : `public boolean hasAdherentEmail(String email)`, `public Adherent getSavedAdherent(Long id)`, etc.
2.  **Remplacement des Tests d'Intégration par des Tests de Use Case** :
    *   Suppression des classes `*IntegrationTest` actuelles utilisant `@SpringBootTest`.
    *   Création de classes `*UseCaseTest` (ex: `AdherentUseCaseTest`) utilisant du TDD pur, sans framework Spring :
        ```java
        InMemoryAdherentStub stub = new InMemoryAdherentStub();
        AdherentUseCase useCase = new AdherentService(stub); // Injection manuelle
        
        useCase.inscrire("Alice", "alice@email.com", 20);
        
        assertThat(stub.hasAdherentEmail("alice@email.com")).isTrue();
        ```

### C. Refonte Stratégie de Test (White Box)

La stratégie White Box existante se concentre sur les entités (domain) et mocque les repositories. Elle reste globalement valide avec l'architecture hexagonale formelle, mais :
1.  Les tests de l'application (ex: `AdherentServiceTest`) devront injecter l'interface du Port OUT en utilisant des *Mocks* (Mockito), et ainsi valider les interactions (`verify(portOut).save(captor.capture())`).

---

## 3. Reprise de l'Historique Git

Pour que cette refonte soit cohérente avec la démarche d'apprentissage du Dojo (où chaque commit représente une itération fonctionnelle qui passe les tests), il est indispensable de **réécrire l'historique complet (rebase ou soft reset)** des deux dépôts `biblio-white-box` et `biblio-black-box`.

**Stratégie recommandée : Soft Reset Itératif**
1.  Faire un `git reset --soft` sur le premier commit (Socle technique) dans chaque projet pour annuler les commits d'itérations tout en préservant tout le code actuel.
2.  Appliquer les restructurations architecturales (Ports In/Out, Stubs, Tests Use Case).
3.  Re-découper et re-commiter le code brique par brique, en reconstituant :
    *   Commit 1 : US1 (Adhérents + Ports + Tests)
    *   Commit 2 : US2 (Livres + Ports + Tests)
    *   Commit 3 : US3 & 4 (Emprunts + Ports + Tests)
    *   Commit 4 : Exposition REST & Seeding

*Effort estimé* : **Conséquent** (nécessite une refactorisation transversale des deux projets et un rejeu soigné via Git pour maintenir l'illusion d'une progression linéaire parfaite).

---

## Conclusion 

Cette refonte permettra de coller à 100% aux canons académiques de l'Architecture Hexagonale (Ports/Adapters formels) et d'opposer parfaitement une stratégie de tests basés sur les **états globaux (Stubs BB sur Uses Cases)** contre une vérification des **règles internes et interactions (Unit/Mocks WB)**.

Pouvons-nous acter cette refonte globale et lancer le processus de réécriture ?
