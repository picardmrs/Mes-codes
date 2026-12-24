# Presenter : intégration locale

Branche de travail : codex/presenter-local. Aucun push.

SimulationPresenter est indépendant de JavaFX. SimulationModel est le contrat que le moteur métier devra implémenter, et non un moteur simulé. Les états métier ne sont pas transmis à la vue sous forme d'objets du Model.

IView distingue displayMachineStock(machineId, lotState), displayRawStock(machineId) et displayFinishedStock(machineId, count). Le stock machine possède trois valeurs d'affichage convenues : EMPTY, WAITING, FINISHED. Le compteur finishedOutput représente uniquement la production finale. Les décisions d'implantation des stocks appartiennent au modèle, pas au Presenter.

SimulationLoop.pulse(nowNanos) convertit une horloge monotone en minutes. Le point de lancement graphique doit lui fournir les impulsions et un dispatcher adapté au thread graphique. Aucune horloge n'est lancée automatiquement. Après pause/reprise, réinitialiser l'horloge via reset pour ne pas compter la durée de pause si les impulsions ont été suspendues.

Éléments restant à intégrer avant un exécutable complet :
- Adaptateur SimulationModel sur le modèle métier définitif : la branche Machine a update vide ; la branche Stock/Robot appelle des méthodes de Machine absentes de cette version.
- Assemblage dans Main avec la MainView et les composants de visualisation, actuellement sur deux branches distinctes non fusionnées.
- Raccordement des événements MainView (actuellement vides) au SimulationPresenter et des méthodes d'affichage aux composants graphiques.
- Configuration, choix de règle, réorganisation, langues et persistance : les contrats préexistants subsistent mais ne sont pas encore implémentés par SimulationPresenter. Ne pas les présenter comme opérationnels.
- Remplacer dans MainView les deux anciens compteurs machine par les trois méthodes de stock avant de fusionner sa branche.

L'ancien Presenter de démonstration (connexion et image) est conservé pour éviter de casser son lancement et ses tests. Il n'est pas le Presenter de simulation.
