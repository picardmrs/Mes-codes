package fr.ensicaen.genielogiciel.project.view.simulation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimulationLayoutTest {

    @Test
    void should_center_column_when_single_machine() {
        assertEquals(640, SimulationLayout.columnCenterX(0, 1));
    }

    @Test
    void should_spread_columns_symmetrically_when_seven_machines() {
        assertEquals(160, SimulationLayout.columnCenterX(0, 7));
        assertEquals(640, SimulationLayout.columnCenterX(3, 7));
        assertEquals(1120, SimulationLayout.columnCenterX(6, 7));
    }

    @Test
    void should_place_between_two_columns_when_position_is_decimal() {
        assertEquals(560, SimulationLayout.columnCenterX(0, 2));
        assertEquals(720, SimulationLayout.columnCenterX(1, 2));
        assertEquals(640, SimulationLayout.columnCenterX(0.5, 2));
    }

    @Test
    void should_use_center_when_no_machine() {
        assertEquals(640, SimulationLayout.columnCenterX(0, 0));
    }
}
