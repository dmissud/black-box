# Document Projet : Architecture et Modélisation (Black Box)

Ce document fournit l'analyse de l'architecture du système de gestion de bibliothèque, implémenté selon les principes de l'**Architecture Hexagonale** (Ports & Adapters) et du **Domain-Driven Design (DDD)**. Les choix d'implémentation sont partagés entre les deux projets, la différence résidant dans la stratégie de tests (ici, TDD classique se limitant à tester le système dans son ensemble par ses points d'entrées REST externes).

## 1. Modèle du Domaine (Aspect Statique)

Le système empêche la création d'états invalides par des règles s'appliquant de bout en bout et validées au sein de la racine de l'agrégat. L'ensemble est implémenté sous forme d'une API REST qui expose le domaine.

```mermaid
classDiagram
    %% Entités du Domaine (API visible via REST endpoints)
    class Adherent {
        -Long id
        -String nom
        -String email
        -int age
        +Adherent(nom, email, age)
        -validate()
    }
    
    class Book {
        -Long id
        -String isbn
        -String titre
        -String auteur
        -boolean disponible
        +Book(isbn, titre, auteur)
        -validate()
        +emprunter()
        +retourner()
    }
    
    class Loan {
        -Long id
        -Adherent adherent
        -Book book
        -LocalDate dateEmprunt
        -LocalDate dateRetourPrevue
        -LocalDate dateRetourEffective
        +Loan(adherent, book, dateEmprunt)
        +retourner(dateRetour)
    }
    
    %% Interfaces (Ports Sortants)
    class AdherentRepository {
        <<interface>>
        +findById(id) Optional~Adherent~
        +findByEmail(email) Optional~Adherent~
        +findAll() List~Adherent~
    }
    
    class BookRepository {
        <<interface>>
        +findById(id) Optional~Book~
        +findByIsbn(isbn) Optional~Book~
        +findAll() List~Book~
        +findByTitreContainingOrAuteurContaining(t, a) List~Book~
    }
    
    class LoanRepository {
        <<interface>>
        +save(loan) Loan
        +findById(id) Optional~Loan~
        +findByBookId(bookId) List~Loan~
        +findByAdherentId(adherentId) List~Loan~
        +findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(date) List~Loan~
    }

    %% Relations
    Loan "*" --> "1" Adherent : emprunteur
    Loan "*" --> "1" Book : livre
    AdherentRepository ..> Adherent : gère
    BookRepository ..> Book : gère
    LoanRepository ..> Loan : gère
```

## 2. Cas d'Usage (Diagrammes de Séquence)

L'approche Black Box valide ces processus uniquement depuis les contrôleurs (API REST) en utilisant des mocks ou une en ligne de commande (MockMvc).

### 2.1. Cas d'Usage : Inscrire un Adhérent via API

Ce diagramme montre l'exécution appelée par le test ou le frontal.

```mermaid
sequenceDiagram
    actor Client
    participant Controller as AdherentController
    participant Service as AdherentService
    participant Repo as AdherentRepository
    participant Entity as Adherent
    
    Client->>Controller: POST /api/adherents (JSON {nom, email, age})
    Controller->>Service: inscrire(nom, email, age)
    Service->>Repo: findByEmail(email)
    Repo-->>Service: Optional.empty
    Service->>Entity: new Adherent(nom, email, age)
    Note over Entity: Validation DDD (âge >= 18, format email)
    Service->>Repo: save(adherent)
    Repo-->>Service: Adherent (avec généré ID)
    Service-->>Controller: Adherent
    Controller-->>Client: 200 OK (JSON {id, nom, email, age})
```

### 2.2. Cas d'Usage : Emprunter un Livre via API

Le module garantit qu'un emprunt ne peut se faire sur un livre indisponible (validé par LoadIntegrationTest).

```mermaid
sequenceDiagram
    actor Client
    participant Controller as LoanController
    participant Service as LoanService
    participant AdherentRepo as AdherentRepository
    participant BookRepo as BookRepository
    participant Entity as Loan
    participant LoanRepo as LoanRepository
    
    Client->>Controller: POST /api/loans (JSON {adherentId, bookId})
    Controller->>Service: emprunter(adherentId, bookId)
    Service->>AdherentRepo: findById(adherentId)
    AdherentRepo-->>Service: Adherent
    Service->>BookRepo: findById(bookId)
    BookRepo-->>Service: Book
    Service->>Entity: new Loan(Adherent, Book, dateEmprunt)
    
    Note over Entity: L'entité Loan check Book
    Entity->>Book: isDisponible()
    alt Indisponible
        Entity--xService: Throws IllegalStateException
    else Disponible
        Entity->>Book: book.emprunter() (disponible = false)
        Service->>LoanRepo: save(loan)
        LoanRepo-->>Service: Loan (ID persisté)
        Service-->>Controller: Loan
        Controller-->>Client: 200 OK (JSON Representation)
    end
```

### 2.3. Cas d'Usage : Signaler Retards (Report Endpoint)

Consultation des dettes clients via le endpoint d'administration.

```mermaid
sequenceDiagram
    actor Client
    participant Controller as LoanController
    participant Service as LoanService
    participant LoanRepo as LoanRepository
    
    Client->>Controller: GET /api/loans/overdue
    Controller->>Service: getOverdueLoans()
    Service->>LoanRepo: findByDateRetourEffectiveIsNullAndDateRetourPrevueBefore(now)
    Note right of LoanRepo: Filtre Hibernate
    LoanRepo-->>Service: List<Loan>
    Service-->>Controller: List<Loan>
    Controller-->>Client: 200 OK (JSON List)
```

## 3. Stratégie de Tests Existants (Black Box)

La stratégie de test pour la "Boîte Noire" s'écarte de l'isolation extrême classe par classe pour privilégier la validation des comportements fonctionnels (Use Cases) du système :

*   **Tests des Cas d'Utilisation (Use Cases) :** Les tests (ex: `AdherentUseCaseBBTest`, `LoanUseCaseBBTest`) n'utilisent plus de Frameworks comme MockMvc ou Spring Boot Test, mais testent directement l'API Java du couche d'application. Ils instancient et manipulent les véritables services de la couche Application de bout en bout (hormis la base de données réelle).
*   **Utilisation de "Fakes" (InMemory Stubs) :** Au lieu d'utiliser un framework de mock dynamique comme Mockito, le projet utilise de véritables classes implémentant les Ports Sortants en mémoire (ex: `InMemoryAdherentStub`, `InMemoryBookStub`). Ces "Fakes" simulent le comportement d'une base de données réelle en stockant les entités de manière transparente dans de simples `HashMap`.
*   **Vérification par l'état (State Verification) :** Contrairement aux tests White Box qui verifient les "interactions" (`verify(mock)`), l'approche Black Box vérifie les conséquences fonctionnelles. Les Stubs exposent d'ailleurs des méthodes d'assertion dédiées (ex: `assertContainsAdherentWithEmail(...)` ou `assertHasActiveLoan(...)`) pour valider les effets de bord d'une opération complèxe en une ligne de code déclarative.
*   **Bilan de l'approche :**
    *   **Avantages :** Les tests sont extrêmement résilients. Comme ils testent le *QUOI* (comportement observable) et non le *COMMENT* (l'implémentation détaillée), il est possible de refactorer complètement le code interne sans jamais casser les tests, tant que les contrats des Ports IN/OUT sont respectés. C'est l'essence même de l'Architecture Hexagonale.
    *   **Inconvénients :** La localisation exacte d'une régression (bug) suite à un échec de test unitaire Black Box requiert un peu plus d'efforts d'investigation qu'en Boîte Blanche, puisque le test englobe plusieurs classes concrètes d'un coup (Services, Entités, Stubs).
