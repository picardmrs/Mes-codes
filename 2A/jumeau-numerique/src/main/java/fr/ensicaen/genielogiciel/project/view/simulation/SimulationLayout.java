package fr.ensicaen.genielogiciel.project.view.simulation;

/** Calculs de placement dans la zone de simulation (1280 x 720), sans JavaFX pour pouvoir les tester. */
final class SimulationLayout {
    static final double CENTER_X = 640;
    static final double COLUMN_SPACING = 160;

    private SimulationLayout() {
        // Classe utilitaire : uniquement des méthodes statiques
    }

    /**
     * Abscisse du centre d'une colonne de la ligne de production.
     * 0 = première machine ; une valeur décimale tombe entre deux colonnes.
     */
    static double columnCenterX( double position, int machineCount ) {
        int columns = Math.max(1, machineCount);
        return CENTER_X + (position - (columns - 1) / 2.0) * COLUMN_SPACING;
    }
}
