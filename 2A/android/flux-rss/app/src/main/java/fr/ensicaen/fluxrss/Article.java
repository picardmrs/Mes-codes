package fr.ensicaen.fluxrss;

import android.graphics.Bitmap;

/** Un item du flux RSS gardé en mémoire. */
public class Article {

    private final String title;
    private final String date;
    private final String description;
    private final String imageUrl;
    private Bitmap image;

    public Article(String title, String date, String description, String imageUrl) {
        this.title = title;
        this.date = date;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public Bitmap getImage() { return image; }
    public void setImage(Bitmap image) { this.image = image; }
}
