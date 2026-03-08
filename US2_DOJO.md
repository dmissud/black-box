# US 2 - Inscription des Mineurs (Dojo - Black Box)

## Contexte
L'US 2 introduit la gestion des familles. Voici les nouvelles règles :
- Un adhérent est **Mineur** s'il a moins de 18 ans.
- Un mineur **DOIT** être rattaché à un adhérent Adulte (le responsable légal). Sans cela, son inscription est refusée.
- Un adulte peut bien entendu être responsable de plusieurs mineurs.

## Objectif de l'exercice (TDD Strict)
Vous allez implémenter la logique métier de l'US 2 dans une approche **Boîte Noire (Black Box)**. En Black Box, on va mettre l'accent sur le comportement observable via le Use Case, soutenu par nos Stub en mémoire.

> **⚠️ Prérequis Git : Partez sur une base saine !**
> Avant de commencer à coder, assurez-vous de créer votre branche de travail à partir de la solution de l'US 1 :
> ```bash
> git checkout solution-US1
> git checkout -b dojo-US2
> ```

1. **🔴 RED** : Dans `AdherentUseCaseBBTest`, écrivez un test d'inscription d'un mineur. Pour ce faire, vous allez de voir au préalable "arranger" la base (votre paramètre `InMemoryAdherentStub`) en y sauvant un parent, puis lors de l'appel au Use Case de création de mineur, fournir l'e-mail du parent. Le test doit échouer.
2. **🟢 GREEN** : Modifier l'entité `Adherent` en lui ajoutant un parent et gérant la validation (âge < 18 -> parent requis). Modifiez le service pour rechercher, si besoin, le parent dans le Stub via une nouvelle méthode de contrat. 
3. **🔵 REFACTOR** : Votre `InMemoryAdherentStub` doit évoluer d'un simple `List` (ou de renvois factices) à une collection permettant réellement de retrouver un profil pour fournir un parent valide.

---

## Étude d'impact sur la Boîte Noire (Black Box)

La stratégie Black Box s'articule autour des objets `Fakes/Stubs`. 

**Impact attendu : La complexité est poussée dans l'Infrastructure locale**  
Rappelez-vous, en Black Box, on ne "Mock" pas le repository pour chaque comportement attendu. Le code n'a pas à prévoir des listes à rallonge de `when(...)`. 
L'effort va consister à rendre votre `InMemoryAdherentStub` plus "intelligent". Si avant ce Stub se contentait de simuler l'insertion, il va désormais devoir implémenter une méthode (ex: `Optional<Adherent> findByEmail(...)`) qui fonctionne réellement en interrogeant la `Map` ou la `List` interne du Stub. Une fois le Stub enrichi, les tests de Use Case deviendront triviaux (on pose des données, on appelle la règle frontale, on vérifie l'état).

<details>
<summary>💡 En cas de blocage (Solution détaillée pour Black Box)</summary>

**📋 Instructions pour implémenter l'US 2 :**

1. **Modification du Domaine (`Adherent.java`)** : 
   - Ajoutez le champ `private Adherent adulteResponsable;`.
   - Modifiez le constructeur ou ajoutez-en un nouveau : `public Adherent(String nom, String email, int age, Adherent adulteResponsable)`.
   - Dans `validate()`, ajoutez : si age < 18, `adulteResponsable` ne doit pas être null. S'il est fourni, assurez-vous de vérifier que l'adulteResponsable est majeur.
2. **Mise à jour des Ports (Le Contrat `AdherentUseCase.java`)** : 
   - Modifiez la signature de la méthode d'inscription (ex: `Adherent inscrire(String nom, String email, int age, String emailParent);`).
3. **Mise à jour du Port Sortant (Le Service d'Infrastructure `AdherentRepository.java` et son Implémentation Stub)** :
   - Assurez-vous que l'interface comporte bien `Optional<Adherent> findByEmail(...)`.
   - **L'étape cruciale :** Mettez à jour `InMemoryAdherentStub.java`. Si vous utilisiez une liste, parcourez-la dans `.findByEmail(...)`. Cela va simuler parfaitement le comportement d'une base de données réelle en mémoire.
4. **Implémentation du Service (`AdherentService.java`)** :
   - Modifier `inscrire(...)`. Si `emailParent` est fourni, faites appel à `adherentRepository.findByEmail(...)`.
   - Passez l'objet `Adherent` parent trouvé (ou null) au `new Adherent(...)` pour que le domaine vérifie les règles et lève l'exception si invalide.
   - Appelez le `.save()`.
5. **Modification des Tests (Black Box - `AdherentUseCaseBBTest.java`)** :
   - Les appels existants ne compileront plus ; passez `null` aux adultes.
   - Test "Le mineur s'inscrit" :
     - *Arrange :* `adherentStub.save(new Adherent("Parent", "parent@mail.com", 40, null));`
     - *Act :* `adherentService.inscrire("Enfant", "enfant@mail.com", 12, "parent@mail.com");`
     - *Assert :* Verifier l'ID non nul.
6. **Mise à jour du RestController (`AdherentController.java`)** :
   - Mettre à jour le Web DTO entrant pour accepter `emailParent` ou `parentId` (Optionnel) de la requête HTTP, et adapter l'appel à `adherentUseCase`.
</details>

---
> **Prêts pour le Dojo ?** Exécutez le cycle RED-GREEN-REFACTOR !
