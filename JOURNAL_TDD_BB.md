# Journal TDD - Biblio Black Box

Ce document trace les cycles Red-Green-Refactor pour l'implémentation du projet en mode Boîte Noire.

## Itération 1 : Socle Technique
- **Action** : Bootstrapping Maven et redirection Swagger UI.
- **Résultat** : Structure multi-module opérationnelle.

## Itération 2 : US-Base-1 - Inscription Adhérents

- **PHASE RED** : Création de `AdherentUseCaseBBTest`. Le test instancie directement `AdherentService` en lui passant un `InMemoryAdherentStub` (Fake en mémoire implémentant le `AdherentPort`). Le test échoue car les classes n'existent pas encore.
- **PHASE GREEN** : Création des classes (Entités et Service). Le stub gère le stockage via une simple `HashMap<Long, Adherent>` locale simulant la persistance sans base de données réelle.
- **PHASE REFACTOR** : Au lieu d'utiliser Mockito, création de méthodes sémantiques dans le stub d'aide au test, ex: `assertContainsAdherentWithEmail()`. Le test Black Box valide l'état final et non les interactions internes.

## Itération 3 : US-Base-2 - Catalogue de Livres

- **PHASE RED** : Création de `BookUseCaseBBTest` avec l'implémentation d'un nouveau Fake `InMemoryBookStub` pour gérer le stockage des livres.
- **PHASE GREEN** : Implémentation concrète de l'unicité par `BookService` en interrogeant l'état en mémoire du stub.
- **PHASE REFACTOR** : Ajout de la méthode `assertContainsBookWithIsbn(...)` dans le stub.

## Itération 4 & 5 : Emprunt et Retour de livre (US 3 & 4)

- **PHASE RED** : Création de `LoanUseCaseBBTest` avec `InMemoryLoanStub`. Le test tente d'effectuer le flux complet "Emprunter -> Retourner".
- **PHASE GREEN** : Le `LoanService` orchestre l'appel aux domaines `Book` et `Loan` modifiant mutuellement leurs statuts, puis demande aux stubs de sauvegarder l'état.
- **PHASE REFACTOR** : Ajout des assertions déclaratives `assertHasActiveLoan(...)` et `assertLoanIsReturned(...)` dans l'`InMemoryLoanStub` garantissant que les tests fonctionnels lisent de manière simple les aboutissants complexes du comportement système.

### Itération 6 : Seeding et Validation de l'Infrastructure Réelle

- **Test** : Lancement de l'application réelle (avec H2 et JPA) via `mvn clean test` avec le `DataSeeder` de Configuration activé.
- **Réalisation** : C'est ici que les `JpaRepository` et les `DatabaseAdapter` prennent le relais des Stubs en mémoire lors de l'exécution Spring !
- **Résultat** : Flexibilité totale offerte par les Ports IN/OUT de l'Architecture Hexagonale.

### Itération 7 : Endpoints de Consultation (GET)

- **Test** : Vérification des endpoints de recherche et d'historique.
- **Réalisation** : Implémentation de `GET /api/books/search` et `GET /api/adherents/{id}/history`.
- **Résultat** : Le système permet une consultation complète via REST.

### Itération 8 : Gestion des Emprunts en Retard
- **Besoin** : Garantir la visibilité des emprunts overdue via l'API.
- **Action** : Ajout d'une surcharge de date dans `LoanService` pour simuler le passé.
- **Réalisation** : Mise à jour du `DataSeeder` pour inclure un cas de test de retard visible dès le démarrage.
- **Résultat** : `GET /api/loans/overdue` retourne des données cohérentes immédiatement.

## Conclusion

L'implémentation est robuste et couvre tous les besoins fonctionnels décrits dans les spécifications. Le Swagger permet de manipuler l'intégralité du domaine.
