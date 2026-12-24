package fr.ensicaen.genielogiciel.project.model;

public class Stock {
    private int stock;

    public Stock() {
        this.stock = 0;
    }

    public Stock(int stock) {
        this.stock = stock;
    }

    public int getStock() {
        return stock;
    }

    public void dropPiece() {
        this.stock++;
    }
}
