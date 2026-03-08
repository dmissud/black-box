# Débriefing US 4 - Équipe Black Box

L'ajout de l'US 4 confirme que les tests d'approche "Classicist" (Black Box) sont excellents pour valider la règle de gestion de bout en bout sans figer l'implémentation. Le test métier lit l'histoire comme un Use Case clair.

Cependant, le coût de cette approche est devenu flagrant dans l'étape d'"Arrange" de notre test ainsi que dans nos "Fakes". 
Pour pouvoir tester cette règle métier, il a fallu au préalable insérer en mémoire : un Parent, un Enfant, un Livre, et un Emprunt daté du passé (pour simuler un retard). 
De plus, la complexité s'est déplacée vers l'infrastructure de test : nos `InMemoryAdherentStub` et `InMemoryLoanStub` ont dû être enrichis de logique de filtrage pour chercher les enfants par parent et identifier les retards, imitant ainsi le comportement métier d'une véritable requête structurée.
