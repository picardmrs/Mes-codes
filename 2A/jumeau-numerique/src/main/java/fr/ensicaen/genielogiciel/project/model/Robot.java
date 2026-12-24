package fr.ensicaen.genielogiciel.project.model;

public class Robot {
    private boolean isFull;
    private boolean isPaused;
    private Piece piece;

    public Robot() {
        isFull = false;
        isPaused = true;
        piece = null;
    }

    public Robot(boolean isFull, boolean isPaused, Piece piece) {
        this.isFull = isFull;
        this.isPaused = isPaused;
        this.piece = piece;
    }

    public boolean isFull() {
        return isFull;
    }

    public void setFull() {
        isFull = true;
    }

    public void setEmpty() {
        isFull = false;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void setPaused() {
        isPaused = true;
    }

    public void setResumed() {
        isPaused = false;
    }
    
    public void takePiece(Machine machine) {
        if (isFull) {
            throw new IllegalStateException("Robot is already full");
        }
        piece = machine.takePiece();
        this.setFull();
    }

    public void takePiece() {
        if (isFull) {
            throw new IllegalStateException("Robot is already full");
        }
        piece = new Piece();
        this.setFull();
    }

    public void dropPiecepiece(Machine machine) {
        if (!isFull) {
            throw new IllegalStateException("Robot is empty");
        }
        machine.dropPiece(piece);
        piece = null;
        this.setEmpty();
    }

    public void dropPiece(Stock stock) {
        if (!isFull) {
            throw new IllegalStateException("Robot is empty");
        }
        stock.dropPiece();
        piece = null;
        this.setEmpty();
    }
}
