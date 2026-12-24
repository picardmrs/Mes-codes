package fr.ensicaen.fluxrss;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String URL_UNE = "https://www.lemonde.fr/rss/une.xml";
    private static final String URL_ECONOMIE = "https://www.lemonde.fr/economie/rss_full.xml";
    private static final String URL_SPORT = "https://www.lemonde.fr/sport/rss_full.xml";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private ArticleDbHelper db;

    private List<Article> articles = new ArrayList<>(); // tous les items, en mémoire
    private int itemCourant = 0;
    private String rubriqueCourante = URL_UNE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = new ArticleDbHelper(this);
        loadFeed(URL_UNE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_une) {
            loadFeed(URL_UNE);
        } else if (id == R.id.menu_economie) {
            loadFeed(URL_ECONOMIE);
        } else if (id == R.id.menu_sport) {
            loadFeed(URL_SPORT);
        } else if (id == R.id.menu_refresh) {
            loadFeed(rubriqueCourante);
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    // Charge le flux dans un autre thread (ExecutorService).
    // Sans connexion, on utilise les données de la base de données.
    private void loadFeed(String feedUrl) {
        rubriqueCourante = feedUrl;
        executor.execute(() -> {
            MyRSSsaxHandler handler = new MyRSSsaxHandler();
            handler.setUrl(feedUrl);
            handler.processFeed();

            final List<Article> loaded;
            if (!handler.getArticles().isEmpty()) {
                loaded = new ArrayList<>(handler.getArticles());
                db.saveArticles(feedUrl, loaded);
            } else {
                loaded = db.loadArticles(feedUrl);
            }

            runOnUiThread(() -> {
                articles = loaded;
                itemCourant = 0;
                showCurrent();
            });
        });
    }

    private void showCurrent() {
        if (articles.isEmpty()) {
            return;
        }
        Article a = articles.get(itemCourant);
        resetDisplay(a.getTitle(), a.getDate(), a.getImage(), a.getDescription());
        if (a.getImage() == null && a.getImageUrl() != null) {
            executor.execute(() -> {
                Bitmap bitmap = new MyRSSsaxHandler().getBitmap(a.getImageUrl());
                if (bitmap == null) {
                    return;
                }
                a.setImage(bitmap);
                runOnUiThread(() -> {
                    if (itemCourant < articles.size() && articles.get(itemCourant) == a) {
                        ((ImageView) findViewById(R.id.imageDisplay)).setImageBitmap(bitmap);
                    }
                });
            });
        }
    }

    public void resetDisplay(String title, String date, Bitmap image, String description) {
        ((TextView) findViewById(R.id.imageTitle)).setText(title);
        ((TextView) findViewById(R.id.imageDate)).setText(date);
        ((TextView) findViewById(R.id.imageDescription)).setText(description);
        ((ImageView) findViewById(R.id.imageDisplay)).setImageBitmap(image);
    }

    public void previousItem(View v) {
        if (itemCourant > 0) {
            itemCourant--;
            showCurrent();
        }
    }

    public void nextItem(View v) {
        if (itemCourant < articles.size() - 1) {
            itemCourant++;
            showCurrent();
        }
    }
}
