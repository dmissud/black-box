# US 3 : Contrôle Parental (Approche Black Box)

**Préalable** : Assurez-vous d'être sur la bonne branche avant de commencer.
```bash
git checkout solution-US2
git checkout -b dojo-US3
```

## Règle de Gestion Mises à Jour

- **Catégorie de livre** : Les livres ont des catégories (ENFANT, TOUS_PUBLICS, ADULTE).
- **Âge et Parent** : Un adhérent est mineur s'il a moins de 18 ans et doit être rattaché à un adulte.
- ✨ **NOUVEAU** (Contrôle Parental) : Un mineur **ne peut pas** emprunter un livre de catégorie `ADULTE`. Les catégories `ENFANT` et `TOUS_PUBLICS` sont autorisées.

## La Mission de l'Équipe Black Box

Votre approche se base sur le test des scénarios (Use Cases) d'intégration via des implémentations simulées, les fakes (`InMemory`).

### 1- Phase RED (Test Driven)
*   Dans votre fichier de scénario (ex: `LoanUseCaseBBTest`), écrivez un nouveau test : `shouldThrowExceptionWhenMinorBorrowsAdultBook`. 
*   Ce test va valider que lorsque l'on tente de simuler un emprunt (API `LoanUseCase.emprunter(...)`), une exception est levée.

***Attention*** : pour simuler l'état correct du domaine, vous devez instancier dans vos Stubs (`InMemoryBookStub`, `InMemoryAdherentStub`) un parent, un enfant, et un livre `ADULTE`, et vous n'utiliserez que leurs IDs pour le déclenchement de l'erreur !

### 2- Phase GREEN (Implémentation)
*   Implémentez la protection au niveau de votre Modèle et UseCase.
*   Comme vous testez uniquement l'API publique (`LoanUseCase`), l'implémentation métier en mode Black Box *peut* (par facilité) se retrouver concentrée dans un service technique anémique, ou bien (et c'est l'un des buts de cet exercice) être ramenée dans le domaine (`Adherent.peutEmprunter(...)`), mais cette mécanique vous sera invisible d'un point de vue scénario de test.

### 3- Phase REFACTOR
*   Vérifiez que `mvn clean test` valide bien le scénario.
*   Constatez à quel point la partie "Arrange" (préparation des données du test fonctionnel dans les Stubs) devient gigantesque ! Pensez à la manière de la simplifier.
*   Assurez la mise à jour potentielle de votre exposition si besoin, et vérifiez que `DataSeeder` peut instancier des nouveaux livres avec différentes catégories sous cette règle.

---
*💡 Indice : Sans objets Builders ou Data Factories, la Black Box engendre souvent beaucoup de code répétitif pour simuler l'état valide complet d'un objet (Un livre a besoin d'un auteur, isbn, de catégorie... un Enfant a besoin d'un Parent valide avec un email, nom complet...).*
