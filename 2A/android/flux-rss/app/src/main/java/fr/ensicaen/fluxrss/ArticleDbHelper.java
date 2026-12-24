package fr.ensicaen.fluxrss;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Base de données locale, utilisée quand la connexion internet est coupée. */
public class ArticleDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "fluxrss.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "articles";

    public ArticleDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "feed TEXT NOT NULL, "
                + "position INTEGER NOT NULL, "
                + "title TEXT, "
                + "date TEXT, "
                + "description TEXT, "
                + "image_url TEXT, "
                + "PRIMARY KEY (feed, position))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void saveArticles(String feed, List<Article> articles) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, "feed = ?", new String[]{feed});
        for (int i = 0; i < articles.size(); i++) {
            Article a = articles.get(i);
            ContentValues values = new ContentValues();
            values.put("feed", feed);
            values.put("position", i);
            values.put("title", a.getTitle());
            values.put("date", a.getDate());
            values.put("description", a.getDescription());
            values.put("image_url", a.getImageUrl());
            db.insert(TABLE, null, values);
        }
    }

    public List<Article> loadArticles(String feed) {
        List<Article> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, new String[]{"title", "date", "description", "image_url"},
                "feed = ?", new String[]{feed}, null, null, "position ASC");
        while (c.moveToNext()) {
            result.add(new Article(c.getString(0), c.getString(1), c.getString(2), c.getString(3)));
        }
        c.close();
        return result;
    }
}
