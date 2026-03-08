# Guide de l'Animateur - Dojo TDD (White Box vs Black Box)

Ce document est à l'usage exclusif de la personne qui anime le Dojo. Il fournit le cadre d'animation, les concepts clés à introduire et le déroulé pas-à-pas des exercices.

---

## 1. Cadrage du Dojo

### L'Objectif Pédagogique
Ce Dojo n'a pas pour but d'apprendre la syntaxe Java ou Spring, mais bien de **ressentir la différence physiologique** entre deux écoles de TDD (Test-Driven Development) face à l'évolution du code :
*   **École de Londres (Mockist / White Box)** : Teste l'implémentation et les interactions (Mocks).
*   **École de Chicago / Detroit (Classicist / Black Box)** : Teste le contrat et le comportement (Fakes/Stubs locaux ou vrais objets).

### Explication des deux techniques (Introduction)
Prenez 10 minutes avant de coder pour montrer la structure existante aux participants :
1.  **Montrez la White Box** : Ouvrez un `BookServiceTest`. Montrez l'utilisation de `@Mock`, `when(...)`, `verify(...)`. Expliquez que le test vérifie *comment* le service fait son travail.
2.  **Montrez la Black Box** : Ouvrez un `BookUseCaseBBTest` et un `InMemoryBookStub`. Montrez qu'il n'y a pas de Mockito. Le test utilise de véritables objets en mémoire qui simulent le comportement de la base. Le test vérifie ce qui *résulte* de l'opération (l'état final).

### Organisation des Groupes
1.  Séparez vos participants en **deux groupes distincts**.
2.  Attribuez le projet `biblio-white-box` au Groupe A.
3.  Attribuez le projet `biblio-black-box` au Groupe B.
4.  Précisez que chaque groupe dispose de son propre fichier `US1_DOJO.md` à la racine de son projet avec des instructions et des indices.

### La Méthodologie d'Animation
L'animation se fait par *Timeboxing* (ex: sprints de 20 minutes). 
**Très important :** À la fin de chaque étape, réunissez les deux groupes pour une **phase d'échange inter-groupes**. L'apprentissage se fera lors de ce croisement d'expériences.

---

## 2. Étape 1 : Réalisation de l'US 1 (Catégorisation)

### Le Cadrage Métier
Lisez (ou faites lire) la définition de l'US 1 aux deux groupes : *"Chaque livre doit se voir attribuer une Catégorie obligatoire parmi ENFANT, TOUS_PUBLICS, ADULTE."*
Demandez-leur d'appliquer le cycle **TDD Strict : Red -> Green -> Refactor**.

### Ce qui va se passer (Ce que l'animateur doit observer)

*   **Groupe White Box (Le mur de compilation) :**
    *   Dès qu'ils vont ajouter la catégorie au constructeur de `Book` (ou via le constructeur Lombok), presque *tous leurs tests (et pas seulement ceux des livres)* vont arrêter de compiler. 
    *   *Rôle de l'animateur :* Laissez-les ressentir cette frustration. C'est la fameuse "Test Fragility" de l'école de Londres. Ils vont devoir réparer des tests qui n'ont rien à voir fonctionnellement avec leur US (ex: `LoanTest` qui instancie un livre pour tester l'emprunt). S'ils sont trop bloqués, orientez-les vers l'aide dans leur `US1_DOJO.md`.

*   **Groupe Black Box (La modification aux frontières) :**
    *   Ils vont devoir modifier le constructeur de `Book` également. 
    *   Les erreurs de compilation seront plus limitées et se concentreront sur les appels aux *Use Cases* (ex: `BookService.ajouterLivre`) et dans l'initialisation des bases en mémoire (`DataSeeder`, Arrange de tests). Les tests unitaires (qui sont en fait ceux des UseCases) se compileront beaucoup plus vite.
    *   *Rôle de l'animateur :* Assurez-vous qu'ils mettent à jour le Port IN (l'interface publique) en premier.

### Phase d'échange (À faire à la fin de l'étape 1)

**Questions à poser aux deux groupes réunis :**
1.  *Aux deux groupes :* "Combien de fichiers de tests avez-vous dû modifier juste pour que le code compile à nouveau ?"
2.  *Au groupe White Box :* "Avez-vous eu le sentiment de devoir modifier des tests qui fonctionnellement n'avaient aucun lien avec la catégorisation (comme les tests d'emprunt) ? Pourquoi ?"
3.  *Au groupe Black Box :* "Où se situaient vos erreurs de compilation principalement ?"
4.  *Synthèse de l'animateur :* Faites ressortir que le découplage via des Fakes (Black Box) permet de cacher la complexité de construction des objets derrière l'interface du Stub. L'impact se limite aux frontières (contrats d'entrée). À l'inverse, les Mocks (White Box) couplent fortement les tests à l'implémentation interne, obligeant souvent à restructurer manuellement les données (`new Book(...)`) dans presque tous les fichiers de tests isolés, d'où le fameux "mur de compilation" ressenti (test fragility).

---

## 3. Étape 2 : Réalisation de l'US 2 (Inscription des Mineurs)

### Le Cadrage Métier
Lisez (ou faites lire) la définition de l'US 2 aux deux groupes : *"Un adhérent est mineur s'il a moins de 18 ans. Un mineur DOIT être rattaché à un adhérent Adulte (le responsable légal)."*
Demandez-leur d'appliquer à nouveau le cycle **TDD Strict : Red -> Green -> Refactor**.

### Prérequis Git (À annoncer aux participants)
Demandez à chaque équipe de créer une nouvelle branche pour l'US 2 à partir de la solution de l'US 1 afin que tout le monde reparte sur une base saine.
```bash
# Pour s'assurer d'être sur la bonne base
git checkout solution-US1
# Créer et basculer sur la nouvelle branche pour l'US 2
git checkout -b dojo-US2
```
*Note pour l'animateur : Si un participant est totalement bloqué, vous pourrez lui faire `git checkout solution-US2` (quand elle sera disponible) pour lui montrer la fin de l'étape.*

### Ce qui va se passer (Ce que l'animateur doit observer)

*   **Groupe White Box (Le poids des dépendances) :**
    *   Ils devront modifier l'entité `Adherent` pour inclure un champ `Adherent responsable`.
    *   Dans leur `AdherentServiceTest`, lors de tests liés à l'inscription d'un mineur, ils vont devoir fournir l'ID ou l'Email de l'adulte.
    *   *Rôle de l'animateur :* Ils vont devoir *Mocker* une méthode de recherche (ex: `adherentRepository.findById(...)`) pour simuler le fait que le système trouve (ou ne trouve pas) l'adulte responsable avant de valider l'inscription du mineur. Attendez-vous à voir des `when(repository.findById(id)).thenReturn(Optional.of(adulteModele));` apparaître et discutez de la complexité grandissante du paramétrage du contexte de test.

*   **Groupe Black Box (Gestion de l'état en mémoire) :**
    *   L'intégration du Use Case de souscription nécessitera de récupérer le parent. 
    *   L'impact majeur sera sur le Stub : ils devront faire évoluer leur `InMemoryAdherentStub` (qui était potentiellement très basique jusque-là) pour réellement stocker une map d'adhérents afin de pouvoir faire des recherches par ID ou Email.
    *   *Rôle de l'animateur :* Surveillez qu'ils codent bien cette logique de sauvegarde (via `save`) et de requête dans le Stub, car s'ils l'oublient, leurs tests fonctionnels échoueront logiquement par l'absence du parent dans le faux dépôt. Montrez que le test de Use Case reste simple : on peuple le Stub (Arrange), on appelle le Service (Act), on vérifie le Stub (Assert).

### Phase d'échange (À faire à la fin de l'étape 2)

**Questions à poser aux deux groupes réunis :**
1. *Au groupe White Box :* "Avez-vous trouvé facile de configurer le Mock de la recherche du parent pour valider l'inscription d'un mineur ?"
2. *Au groupe Black Box :* "Avez-vous dû rajouter beaucoup de code dans votre InMemoryAdherentStub pour qu'il gère les parents par email ?"
3. *Synthèse de l'animateur :* Montrez que dans l'approche White Box, on passe son temps à configurer le contexte d'appel (`when(...)`) pour simuler l'état du monde, ce qui alourdit les tests et les rend très "bavards". Dans la Black Box, le Stub grandit et devient un mini-moteur, mais les tests qui l'utilisent restent très lisibles et orientés scénario métier.

---

## 4. Étape 3 : Réalisation de l'US 3 (Contrôle Parental)

### Le Cadrage Métier
Lisez (ou faites lire) la définition : *"Un mineur ne peut pas emprunter un livre de catégorie ADULTE. Les autres catégories sont autorisées."*
C'est le moment de relier les concepts de l'US 1 (Catégorie Livre) et de l'US 2 (Mineur).

### Prérequis Git (À annoncer aux participants)
Demandez à chaque équipe de repartir de la branche solution de l'US 2 :
```bash
git checkout solution-US2
git checkout -b dojo-US3
```

### Ce qui va se passer (Ce que l'animateur doit observer)

*   **Groupe White Box (Le test d'état en unitaire vs l'orchestration en Mocks) :**
    *   La validation du droit d'emprunt ("Peut-il emprunter ce livre ?") DOIT se faire dans l'entité `Adherent`. L'animateur doit veiller à ce que les participants ajoutent une méthode `peutEmprunter(Book livre)` dans `Adherent`. Le test associé doit se faire sans Mock, juste en instanciant un mineur et un livre ADULTE en mémoire.
    *   Ensuite, dans `LoanService`, ils devront vérifier la méthode `emprunter`. C'est là que le Mock frappe de nouveau : ils devront Mocker la recherche du livre, la recherche de l'adhérent, **AVANT** de pouvoir tester le refus d'emprunt.
    *   *Rôle de l'animateur :* Focaliser l'équipe sur le *Tell, Don't Ask*. Insister sur le contraste entre la simplicité du test unitaire du modèle de domaine riche (sans mocks) et la complexité du test d'orchestration (`LoanServiceTest`) qui nécessite de refaire tout un setup d'objets mockés.

*   **Groupe Black Box (Arrange lourd mais test fonctionnel) :**
    *   Ils doivent tester la restriction via le scénario principal `LoanUseCaseBBTest`.
    *   Leur but : Instancier un Livre ADULTE, instancier un Parent, instancier un Mineur (rattaché au parent), injecter tout ça dans les stubs (BookStub et AdherentStub), puis tenter l'emprunt.
    *   *Rôle de l'animateur :* Soulignez que la phase d'Arrange de leurs tests commence à devenir très (trop) imposante pour setup un contexte complet. Ils ressentent physiquement le besoin d'outils comme le pattern *Builder* ou les *Object Mothers* pour faciliter la création des entités valides.

### Phase d'échange (À faire à la fin de l'étape 3)

**Questions à poser aux deux groupes réunis :**
1. *Au groupe White Box :* "Avez-vous remarqué que le test métier (`peutEmprunter`) dans `AdherentTest` était très simple, mais que le test du `LoanService` a nécessité beaucoup d'échafaudages avec Mockito ?"
2. *Au groupe Black Box :* "Combien d'objets avez-vous dû instancier dans la phase *Arrange* avant de pouvoir faire votre premier test d'emprunt refusé ?"
3. *Synthèse de l'animateur :* Le White Box isole parfaitement la règle métier (le cœur métier est protégé), mais l'orchestration s'alourdit. Le Black Box commence à souffrir lors du setup (besoin de Builders ou Object Mothers) car on a besoin de l'état complet du monde pour tester une seule règle.

---

## 5. Étape 4 : Réalisation de l'US 4 (Responsabilité Solidaire - Retards)

### Le Cadrage Métier
Lisez la définition : *"Si un mineur a au moins un emprunt en retard, son responsable adulte est bloqué : il ne peut plus emprunter pour lui-même jusqu'à régularisation."*

### Prérequis Git
Chaque équipe repart de la solution de l'US 3 :
```bash
git checkout solution-US3
git checkout -b dojo-US4
```

### Ce qui va se passer (Ce que l'animateur doit observer)

*   **Groupe White Box (Cauchemar des dépendances liées) :**
    *   L'entité `Adherent` Parent ne connaît pas la liste de ses enfants (relation unidirectionnelle).
    *   Dans le `LoanService`, pour qu'un adulte puisse emprunter, il faudra chercher s'il a des enfants (`AdherentPort`), puis pour chaque enfant, chercher s'ils ont des emprunts en retard (`LoanPort`).
    *   *Rôle de l'animateur :* Regardez-les transpirer sur `LoanServiceTest`. Ils vont devoir mocker `adherentPort.findByAdulteResponsable(id)` ET `loanPort.hasOverdueLoans(childId)`. Le test d'orchestration devient extrêmement verbeux et fragile. 

*   **Groupe Black Box (Arrange massif et requêtage du Stub) :**
    *   Côté test, ils vont devoir construire l'état : Adulte -> Enfant -> Emprunt de l'enfant (daté du passé / en retard). Pensez à vérifier qu'ils peuvent forcer une date d'emprunt passée.
    *   Dans l'infrastructure, ils devront améliorer `InMemoryAdherentStub` ou `InMemoryLoanStub` pour simuler les requêtes SQL (trouver les enfants d'un parent, trouver les retards).
    *   *Rôle de l'animateur :* Soulignez que leur UseCaseTest valide une règle complexe de bout en bout avec très peu de mock. Le "prix à payer" est d'avoir écrit des mini-bases de données dans les stubs en mémoire, qui sont devenues presque aussi complexes que les requêtes JPA.

### Phase d'échange (À faire à la fin de l'étape 4)

**Questions à poser aux deux groupes réunis :**
1. *Au groupe White Box :* "Avez-vous trouvé que l'ajout des vérifications de retard pour les enfants a alourdi l'orchestration des Mocks de façon exponentielle ?"
2. *Au groupe Black Box :* "Le setup de test nécessitant des enfants avec emprunts en retard a-t-il été long à écrire ? La complexité s'est-elle déplacée vers vos fakes (Implémentations in-memory) ?"
3. *Synthèse de l'animateur :* L'approche White Box révèle ici ses limites d'orchestration : dès que les opérations s'enchaînent ou font des boucles (vérifier N enfants), le paramétrage des mocks (`when(...).thenReturn(...)`) devient massif et très fragile. L'approche Black Box brille car le UseCase reste simple à lire, mais elle a un coût élevé : nos Mocks (Fakes/Stubs) doivent posséder une vraie logique d'interrogation en mémoire reproduisant le comportement d'une base de données complexe.

---

## Conclusion et Débriefing Général
1. **Bilan sur les deux approches** : Demandez aux participants quelle méthode ils préfèrent sur du code riche en métier (complexe) et sur du code CRUD / anémique.
2. **Les leçons à retenir** :
   - Le **Mock / Stub distant (White Box)** isole instantanément le test, ce qui le rend rapide à écrire au départ, mais il fige l'implémentation (Test Fragility). Le test devient vite un miroir déformant du code.
   - Le **Fake in-memory (Black Box)** vérifie un comportement de bout en bout et résiste magnifiquement aux refactoring (Safe Refactoring). En contrepartie, il coûte cher à développer si le système dépend de dizaines d'infrastructures pour un scénario, déplaçant le poids de la base de données vers le Stub.
