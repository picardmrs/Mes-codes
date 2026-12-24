package fr.ensicaen.genielogiciel.project.model;

public interface IMachine extends IClockListener {
    boolean isFailing();

    void setFailingStatus(boolean failing);

    boolean isEmpty();

    boolean isWorking();

    void receivePile();

    void takeStack();

    void putStack();

    void pause();

    void unpause();

    boolean needsRobot();

    int getFinishedPiles();

    MachineState getState();

    void update(double minutes);
}