package fr.ensicaen.genielogiciel.project.model;

public class Piece {
    private int state;
    private boolean status;

    public Piece() {
        this(false, 0);
    }

    public Piece(Boolean status, int state) {
        this.state = state;
        this.status = status;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}
