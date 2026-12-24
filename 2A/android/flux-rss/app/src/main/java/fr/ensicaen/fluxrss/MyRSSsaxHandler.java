package fr.ensicaen.fluxrss;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.ext.DefaultHandler2;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

public class MyRSSsaxHandler extends DefaultHandler2 {

    private String url = null; // l'URL du flux RSS à parser
    // Ensemble de drapeau permettant de savoir où en est le parseur dans le flux XML
    private boolean inTitle = false;
    private boolean inDescription = false;
    private boolean inItem = false;
    private boolean inDate = false;
    // L'image référencée par le tag <media:content>
    private String imageURL = null;
    // Le titre, la description et la date extraits du flux RSS
    private StringBuffer title = new StringBuffer();
    private StringBuffer description = new StringBuffer();
    private StringBuffer date = new StringBuffer();
    private int numItem = 0; // Le nombre d'items lus dans le flux RSS
    private int numItemMax = -1; // Le nombre total d'items dans le flux RSS
    // Question 4 : tous les items sont gardés en mémoire
    private final List<Article> articles = new ArrayList<>();

    public void setUrl(String url) {
        this.url = url;
    }

    public List<Article> getArticles() {
        return articles;
    }

    public void processFeed() {
        try {
            numItem = 0;
            articles.clear();
            SAXParserFactory factory = SAXParserFactory.newInstance();
            SAXParser parser = factory.newSAXParser();
            XMLReader reader = parser.getXMLReader();
            reader.setContentHandler(this);
            InputStream inputStream = new URL(url).openStream();
            reader.parse(new InputSource(inputStream));
            numItemMax = numItem;
        } catch (Exception e) {
            Log.e("smb116rssview", "processFeed Exception" + e.getMessage());
        }
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        if (qName.equals("item")) {
            inItem = true;
            title.setLength(0);
            description.setLength(0);
            date.setLength(0);
            imageURL = null;
        }
        if (inItem && qName.equals("title")) {
            inTitle = true;
        }
        if (inItem && qName.equals("description")) {
            inDescription = true;
        }
        if (inItem && qName.equals("pubDate")) {
            inDate = true;
        }
        if (inItem && qName.equals("media:content")) {
            String url = attributes.getValue("url");
            if (url != null) {
                imageURL = url;
            }
        }
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if (qName.equals("title")) {
            inTitle = false;
        }
        if (qName.equals("description")) {
            inDescription = false;
        }
        if (qName.equals("pubDate")) {
            inDate = false;
        }
        if (qName.equals("item")) {
            Log.d("RSS", "titre = " + title);
            Log.d("RSS", "date = " + date);
            Log.d("RSS", "description = " + description);
            Log.d("RSS", "image = " + imageURL);
            articles.add(new Article(title.toString().trim(), date.toString().trim(),
                    description.toString().trim(), imageURL));
            inItem = false;
            numItem++;
        }
    }

    @Override
    public void characters(char ch[], int start, int length) {
        String chars = new String(ch).substring(start, start + length);
        if (inItem) {
            if (inTitle) {
                title.append(chars);
            }
            if (inDescription) {
                description.append(chars);
            }
            if (inDate) {
                date.append(chars);
            }
        }
    }

    public Bitmap getBitmap(String imageURL) {
        if (imageURL == null) {
            return null;
        }
        try {
            URL url = new URL(imageURL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            input.close();
            return bitmap;
        } catch (Exception e) {
            Log.e("smb116rssview", "getBitmap Exception " + e.getMessage());
            return null;
        }
    }
}
