# DOJO TDD - Équipe Black Box (Classicist)

## User Story 4 : Responsabilité Solidaire (Retards)

**Règle métier :**
Si un mineur a au moins un emprunt **en retard**, son responsable adulte est **bloqué** : il ne peut plus effectuer de nouvel emprunt pour lui-même jusqu'à ce que le mineur régularise sa situation.

### Défi Principal de l'US 4

Vous testez le système depuis ses frontières (Uses Cases), ce qui implique que pour tester cette règle, l'état complet de la base de données (en mémoire) doit être correct *avant* d'appeler le Use Case d'emprunt pour le parent.

1. **Setup de l'état (Arrange)** : Dans `LoanUseCaseBBTest`, vous devez persister un Parent, puis un Mineur rattaché à ce parent. Ensuite, vous devez persister un Emprunt non retourné pour ce mineur, avec une date d'emprunt très lointaine dans le passé (pour simuler un retard).
2. **Améliorer les Stubs** : Le `LoanService` va devoir interroger `AdherentPort` pour trouver les enfants d'un parent, et `LoanPort` pour trouver les retards. Mettez ces méthodes "simulées" dans `InMemoryAdherentStub` et `InMemoryLoanStub`.

### Instructions

1. **Test Fonctionnel (RED)** : Écrivez un scénario dans `LoanUseCaseBBTest` : `shouldThrowExceptionWhenAdultBorrowsButChildHasOverdueLoan()`. Initialisez tout l'état de la bibliothèque en mémoire. Test l'emprunt du parent et attendez-vous à une `IllegalArgumentException`.
2. **Implémentation (GREEN)** : 
   - Ajoutez la méthode au niveau des ports IN/OUT et implémentez la vraie logique métier dans `LoanService.emprunter()`.
   - Vous devrez implémenter le comportement équivalent d'une requête SQL dans vos classes `InMemory...Stub` (ex: filtrer manuellement vos listes et HashMaps pour la recherche).
3. **Refactor (REFACTOR)** : Notez la lourdeur du bloc "Arrange" au début du test et de l'intelligence ajoutée dans les stubs. Discutez-en avec l'animateur.

Bonne chance !
