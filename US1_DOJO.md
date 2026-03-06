# US 1 - Catégorisation des Livres (Dojo - Black Box)

## Contexte
Notre gestionnaire de bibliothèque doit évoluer. Il est désormais nécessaire de pouvoir classifier les livres du catalogue.
Chaque livre doit se voir attribuer une **Catégorie** obligatoire parmi les valeurs suivantes : 
- **ENFANT** : Destiné aux plus jeunes.
- **TOUS_PUBLICS** : Accessible à tous.
- **ADULTE** : Contenu réservé aux personnes majeures.

## Objectif de l'exercice (TDD Strict)
Vous allez devoir implémenter cette nouvelle User Story en appliquant rigoureusement le cycle **TDD Strict** (Red - Green - Refactor) dans une approche **Boîte Noire (Black Box)**.

1. **🔴 RED** : Écrire un test (ou adapter un test existant) dans `BookUseCaseBBTest` pour ajouter un livre en stipulant sa catégorie. Le test doit **échouer** ou le code ne pas compiler (la méthode n'accepte pas la catégorie).
2. **🟢 GREEN** : Modifier le contrat d'interface (le Port IN `BookUseCase`) et l'entité métier `Book` pour que le test passe (le Stub en mémoire sauvegardera l'objet transparent).
3. **🔵 REFACTOR** : Nettoyer le code si nécessaire et corriger les autres points d'entrée du système (Seeder, Controller).

---

## Étude d'impact sur la Boîte Noire (Black Box)

En *Boîte Noire*, la stratégie de test valide le comportement des cas d'utilisation (*Use Cases*) de l'API Java, en manipulant des *InMemoryStubs*. Il y a très peu de tests qui construisent manuellement et à répétition des `Book`.

**Impact attendu : Faible à Modéré**  
L'impact de compilation se limite principalement aux frontières d'entrée (le contrat de méthode de création dans les Use Cases et les seeders). Vous n'avez pas de tests focalisés sur des règles isolées "internes" de l'entité qu'il faudrait retoucher. La résilience des tests fonctionnels aux changements de structure interne est bien meilleure que dans la White Box.

<details>
<summary>💡 En cas de blocage (Solution détaillée pour Black Box)</summary>

**📋 Instructions précises pour implémenter l'US 1 :**

1. **Création du type** : Créez une `enum Categorie { ENFANT, TOUS_PUBLICS, ADULTE }` dans le package `org.example.biblio.domain`.
2. **Modification du Domaine** : Dans `Book.java`, ajoutez le champ `private Categorie categorie;` et mettez à jour le constructeur `public Book(String isbn, String titre, String auteur, Categorie categorie)`.
3. **Mise à jour des Ports et Services (Le Contrat)** : 
   - Modifiez la signature dans `BookUseCase.java` : `Book ajouterLivre(String isbn, String titre, String auteur, Categorie categorie);`
   - Dans `BookService.java`, mettez à jour `ajouterLivre` pour passer ce nouveau paramètre à l'instanciation de `Book`.
4. **Correction des Tests Black Box (Compilation)** :
   Vous devez corriger les classes de test qui simulent des actions utilisateur :
   - `BookUseCaseBBTest.java` : Mettez à jour les appels `bookService.ajouterLivre(..., Categorie.TOUS_PUBLICS)` dans vos tests d'ajout de livre.
   - `LoanUseCaseBBTest.java` : Mettez à jour l'initialisation de la base (`bookStub.save(new Book(..., Categorie.TOUS_PUBLICS))`).
5. **Mise à jour du Controller (Exposition)** :
   - Dans `BookController.java`, assurez-vous de lire le paramètre `categorie` de votre payload JSON/DTO entrant et de le transmettre à `bookUseCase.ajouterLivre(..., categorie)`.
6. **Mise à jour du DataSeeder (Configuration)** :
   - Dans `DataSeeder.java`, corrigez la compilation en ajoutant des catégories aux livres exemples (`bookUseCase.ajouterLivre(..., Categorie.ADULTE)`).
</details>

---
> **Prêts pour le Dojo ?** Assurez-vous d'être sur la branche `dojo` et développez l'US 1 avec le cycle RED-GREEN-REFACTOR !
