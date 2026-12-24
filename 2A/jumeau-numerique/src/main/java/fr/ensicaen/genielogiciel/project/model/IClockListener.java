package fr.ensicaen.genielogiciel.project.model;

/** Tout ce qui doit réagir quand le temps de la simulation avance (machines, robot...). */
public interface IClockListener {
    void update( double minutes );
}
