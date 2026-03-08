# Évaluation de la Reprise du Projet Black Box

Suite à la relecture des consignes initiales, il apparaît que l'approche de test pour la "Boîte Noire" a été mal orientée. Actuellement, les tests utilisent `MockMvc` avec un contexte Spring Boot complet (`@SpringBootTest`) et une base de données H2 réelle.

La consigne exigeait des **tests au niveau des Use Cases (Services Application) avec des Stubs pour l'infrastructure**.

Voici l'évaluation des actions nécessaires pour corriger le tir et reprendre l'historique du projet.

## 1. Modifications Techniques à Réaliser

Pour passer d'une approche "End-to-End API" à une approche "Use Case avec Stubs", il faut restructurer les tests du projet `biblio-black-box` :

1.  **Suppression des tests d'intégration actuels** : 
    *   Supprimer `AdherentIntegrationTest`, `BookIntegrationTest`, et `LoanIntegrationTest` du module `biblio-configuration`.
2.  **Création des Stubs d'Infrastructure** :
    *   Créer des implémentations en mémoire (basées sur des `HashMap` ou `List`) pour les interfaces du domaine : `InMemoryAdherentRepository`, `InMemoryBookRepository`, `InMemoryLoanRepository`.
    *   Ces stubs doivent être placés dans le répertoire `src/test/java/.../infrastructure/stubs` du module `biblio-application` (ou un module dédié aux tests).
3.  **Création des Tests de Use Case (Services)** :
    *   Créer `AdherentServiceTest`, `BookServiceTest`, `LoanServiceTest` dans `biblio-application`.
    *   Ces tests instancieront les Services avec les `InMemory...Repository` (pas de Spring, pas de Mockito).
    *   Réécrire les assertions pour valider l'état via les méthodes d'accès des services ou l'inspection des Stubs.

*Effort technique estimé* : **Faible à Modéré** (L'écriture de stubs en mémoire et des tests de services est rapide et ne nécessite pas de Spring).

## 2. Impact sur l'Historique Git (Réécriture des Commits)

Le projet a été pensé de manière itérative (TDD) avec un commit par étape fonctionnelle. Puisque les tests doivent être présents au moment de la création des fonctionnalités, nous ne pouvons pas simplement ajouter un commit de correction à la fin. Il faut réécrire l'histoire Git du projet `biblio-black-box`.

**Les commits à altérer (`git rebase -i`) :**
1.  *Itération 2 (US Inscription)* : Remplacer `AdherentIntegrationTest` par `AdherentServiceTest` + `InMemoryAdherentRepository`.
2.  *Itération 3 (US Livres)* : Remplacer `BookIntegrationTest` par `BookServiceTest` + `InMemoryBookRepository`.
3.  *Itération 4 & 5 (US Emprunts et Retours)* : Remplacer `LoanIntegrationTest` par `LoanServiceTest` + `InMemoryLoanRepository`.
4.  *Itération 7 (Endpoints GET)* : Mettre à jour les tests de Use Case pour refléter la consultation.
5.  *Mise à jour du Journal TDD et Architecture* : Il faudra également réécrire les itérations dans `JOURNAL_TDD_BB.md` et le schéma dans `ARCHITECTURE.md` pour refléter l'utilisation des tests de Services et de stubs.

**Options de reprise Git :**
*   **Option A : Rebase interactif complexe (`git rebase -i root_commit`)** : Nous arrêtons le rebase à chaque commit, modifions les tests, adaptons le code de production, puis continuons. C'est précis mais fastidieux et risqué en matière de conflits internes.
*   **Option B : Soft Reset global (`git reset --soft <commit_initial>`)** : Nous effaçons l'historique de la Black Box tout en gardant les fichiers actuels. Nous refaisons les tests sous forme de Stubs, puis nous recréons les 5 ou 6 commits ("US1", "US2", etc.) au propre d'un seul coup.

*Effort Git estimé* : **Modéré à Fort** (La manipulation de l'historique nécessite de la rigueur pour que chaque commit re-compilé passe bien au vert).

## Recommandation

L'**Option B (Soft Reset + Re-commit progressif)** est souvent la plus rapide pour un agent car elle permet de travailler sur l'état final du code, de l'adapter (passer aux Stubs), puis de redécouper les commits logiquement en utilisant la commande `git add -p` ou en ajoutant les fichiers module par module.

Êtes-vous d'accord pour que je procède à cette restructuration des tests (Stubs + Use Cases) en utilisant l'approche de réécriture de l'historique ?
