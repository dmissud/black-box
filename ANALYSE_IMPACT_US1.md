# Analyse de l'impact de l'US-1 : Catégorisation des Livres

Cette analyse évalue l'impact de l'implémentation de la première US (ajout d'une catégorie `ENFANT`, `TOUS_PUBLICS`, `ADULTE` sur les livres) sur les tests existants des deux projets.

Le but est d'illustrer la fragilité potentielle liée à un excès de tests en "Boîte Blanche" (couplage fort à l'implémentation) par rapport aux tests en "Boîte Noire" (couplage au contrat d'interface).

## 1. Impact sur le projet "White Box" (biblio-white-box)

Dans l'approche Boîte Blanche, les tests instancient souvent directement les objets du domaine et requièrent la mise en place de bouchons (mocks) selon les signatures exactes des méthodes.

### 💥 Tests cassés (Impact fort) :
Dès lors que l'on ajoute un paramètre `Categorie categorie` au constructeur de `Book` :
1.  **`BookTest`** : Toutes les instanciations `new Book("ISBN", "Titre", "Auteur")` ne compileront plus. Il faudra modifier **chaque test unitaire**.
2.  **`LoanTest`** : Ce test instancie aussi `Book` pour tester la disponibilité. Il ne compilera plus.
3.  **`BookServiceTest`** : Instancie `Book` pour vérifier la logique métier et configurer les retours des mocks `bookRepository.save()`. Il ne compilera plus.
4.  **`LoanServiceTest`** (s'il existait) serait également impacté pour la même raison.
5.  **`BookControllerTest`** (ou équivalents de la couche exposition) s'ils instancient directement la classe métier pour mocker le service, ils devront aussi être adaptés.

**Bilan White Box** : 
L'ajout d'une simple règle sur une entité provoque une réaction en chaîne ("Test Fragility"). Le développeur doit mettre à jour une grande quantité de tests unitaires et de configuration de mocks avant même de pouvoir implémenter la nouvelle logique, ce qui rend le processus très "lourd" et décourage le refactoring.

---

## 2. Impact sur le projet "Black Box" (biblio-black-box)

Dans le projet Black Box, les tests interagissent avec le système comme une boîte fermée, uniquement via l'API REST (les contrats).

### 🛠 Tests cassés (Impact faible à modéré) :
1.  **`BookIntegrationTest`** : Ce test envoie un payload JSON pour créer un livre (ex: via `MockMvc` avec `ObjectMapper`).
    *   Si le contrôleur rend le champ catégorie obligatoire, la requête API existante retournera une erreur HTTP 400 (Bad Request).
    *   La modification requise se limite à enrichir le JSON envoyé dans la méthode utilitaire de test (ajouter `"categorie": "TOUS_PUBLICS"`).
2.  **`LoanIntegrationTest`** : Ce test crée des livres via l'API avant de les emprunter. Il nécessitera la même modification (enrichir le JSON de création) en un seul endroit si le code est bien factorisé.
3.  **`AdherentIntegrationTest`** : **Aucun impact**. Les adhérents n'ont pas de lien structurel avec les livres lors de leur simple création.

**Bilan Black Box** :
L'ajout de l'US casse les tests **à l'exécution**, non pas à la compilation (les entités n'étant pas mockées ou instanciées partout de manière isolée). Les tests échouent à la frontière d'entrée (API), ce qui reflète fidèlement comment un vrai client (ex: Frontend) réagirait. L'effort de réparation est concentré sur la mise à jour des requêtes JSON et des scripts de données (`DataSeeder`), ce qui est beaucoup plus rapide et représentatif du comportement attendu.

## Conclusion Pédagogique (à transmettre aux participants)

Cette US démontre très clairement que bien qu'utile pour forcer un design technique propre au cas par cas, une **couverture exhaustive par tests unitaires isolés (avec mocks)** crée une forte adhérence avec la structure de code. Un changement de signature (ex: le constructeur `Book`) demande un effort de retouche manuel considérable (tests cassés). 

À l'inverse, valider les comportements métiers par les **tests de composant/intégration (Black Box)** rend la suite de tests très résiliente aux changements d'implémentation interne, concentrant les casses sur ce qui compte vraiment : les changements de contrat d'interfaces (les inputs de l'API).
