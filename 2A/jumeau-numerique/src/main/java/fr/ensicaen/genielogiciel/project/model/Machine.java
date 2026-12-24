package fr.ensicaen.genielogiciel.project.model;

public abstract class Machine implements IMachine {
    private MachineState state = MachineState.IDLE;
    private MachineState stateBeforePause;
    private MachineState stateBeforeFailure;

    private boolean hasWaitingPiece;
    private int finishedPieces;

    private double remainingTime;
    private double brokenRemainingTime;

    private Piece piece;

    protected abstract double getProcessingTime();
    protected abstract double getFailureRate();
    protected abstract double getRepairTime();

    @Override
    public boolean isFailing() {
        return state == MachineState.BROKEN;
    }

    @Override
    public void setFailingStatus(boolean failing) {
        if (failing && state != MachineState.BROKEN) {
            stateBeforeFailure = state;
            brokenRemainingTime = Math.max(0, getRepairTime());
            state = MachineState.BROKEN;
        } else if (!failing && state == MachineState.BROKEN) {
            restoreAfterFailure();
        }
    }

    @Override
    public boolean isEmpty() {
        return state == MachineState.IDLE;
    }

    @Override
    public boolean isWorking() {
        return state == MachineState.WORKING;
    }

    public void dropPiece(Piece piece) {
        if (hasWaitingPiece) {
            throw new IllegalStateException("La place d'attente est déjà occupée.");
        }
        if (piece == null) {
            throw new IllegalArgumentException("La pièce ne peut pas être nulle.");
        }
        hasWaitingPiece = true;
        this.piece = piece;
        if (state == MachineState.IDLE) {
            startProcessing();
        }
    }

    public void updatePiece() {
        if (state != MachineState.WORKING || piece == null) {
            throw new IllegalStateException("Aucune pièce n'est en production.");
        }
        piece.setState(piece.getState() + 1);
        piece.setStatus(true);
        finishedPieces++;
        remainingTime = 0;
        state = MachineState.WAITING;
    }

    public Piece takePiece() {
        if (state != MachineState.WAITING || piece == null) {
            throw new IllegalStateException("Aucune pièce terminée n'est disponible.");
        }
        Piece takenPiece = this.piece;
        this.piece = null;
        hasWaitingPiece = false;
        remainingTime = 0;
        state = MachineState.IDLE;
        return takenPiece;
    }

    @Override
    public void receivePile() {
        dropPiece(new Piece());
    }

    @Override
    public void takeStack() {
        if (state == MachineState.IDLE && hasWaitingPiece) {
            startProcessing();
        }
    }

    @Override
    public void putStack() {
        updatePiece();
    }

    @Override
    public void pause() {
        if (state == MachineState.PAUSED) {
            return;
        }
        stateBeforePause = state;
        state = MachineState.PAUSED;
    }

    @Override
    public void unpause() {
        if (state != MachineState.PAUSED) {
            return;
        }
        state = stateBeforePause;
    }

    public int getFinishedPieces() {
        return finishedPieces;
    }

    @Override
    public int getFinishedPiles() {
        return finishedPieces;
    }

    @Override
    public boolean needsRobot() {
        return !hasWaitingPiece;
    }

    public MachineState getState() {
        return state;
    }

    @Override
    public void update(double minutes) {
        if (minutes < 0 || Double.isNaN(minutes) || Double.isInfinite(minutes)) {
            throw new IllegalArgumentException("La durée doit être un nombre positif fini.");
        }

        if (state == MachineState.WORKING) {
            remainingTime -= minutes;
            if (remainingTime <= 0) {
                updatePiece();
            }
        } else if (state == MachineState.BROKEN) {
            brokenRemainingTime -= minutes;
            if (brokenRemainingTime <= 0) {
                restoreAfterFailure();
            }
        } else if (state == MachineState.IDLE && hasWaitingPiece) {
            startProcessing();
        }
    }

    private void startProcessing() {
        remainingTime = getProcessingTime();
        state = MachineState.WORKING;
        if (remainingTime <= 0) {
            updatePiece();
        }
    }

    private void restoreAfterFailure() {
        state = stateBeforeFailure == null ? MachineState.IDLE : stateBeforeFailure;
        brokenRemainingTime = 0;
        stateBeforeFailure = null;
        if (state == MachineState.IDLE && hasWaitingPiece) {
            startProcessing();
        }
    }
}