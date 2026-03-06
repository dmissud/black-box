# Journal TDD - Biblio Black Box

Ce document trace les cycles Red-Green-Refactor pour l'implémentation du projet en mode Boîte Noire.

## Itération 1 : Socle Technique
- **Action** : Bootstrapping Maven et redirection Swagger UI.
- **Résultat** : Structure multi-module opérationnelle.

## Itération 2 : US-Base-1 - Inscription Adhérents
- **PHASE RED** : Création de `AdherentIntegrationTest` testant le point d'entrée `POST /api/adherents` (cas succès et échec majorité).
- **PHASE GREEN** : Implémentation complète de la chaîne (Controller -> Service -> Repository -> Entity).
- **PHASE REFACTOR** : Validation de l'encapsulation de la logique dans l'entité.

### Itération 5 : Retour de livre (US 4)

- **PHASE RED** : Extension de `LoanIntegrationTest` avec `PATCH /api/loans/{id}/return`.
- **PHASE GREEN** : Exposition du endpoint `PATCH /api/loans/{id}/return`.
- **PHASE REFACTOR** : Vérification de la cohérence de l'état du livre dans la réponse JSON.

### Itération 6 : Seeding et Validation Globale

- **Test** : Exécution de `LoanIntegrationTest` incluant le retour de livre.
- **Réalisation** : Validation de l'exposition REST complète.
- **Résultat** : MockMvc valide le flux complet (Emprunt -> Retour) avec succès.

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
