package com.example.tp2calculatrice;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;


public class MainActivity extends AppCompatActivity {

    private TextView expression;
    private TextView result;
    private double memoire = 0;
    private int position;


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

        expression = findViewById(R.id.Expression);
        result = findViewById(R.id.Result);

        Button bouton0 = findViewById(R.id.bouton0);
        Button bouton1 = findViewById(R.id.bouton1);
        Button bouton2 = findViewById(R.id.bouton2);
        Button bouton3 = findViewById(R.id.bouton3);
        Button bouton4 = findViewById(R.id.bouton4);
        Button bouton5 = findViewById(R.id.bouton5);
        Button bouton6 = findViewById(R.id.bouton6);
        Button bouton7 = findViewById(R.id.bouton7);
        Button bouton8 = findViewById(R.id.bouton8);
        Button bouton9= findViewById(R.id.bouton9);
        Button boutonPlus= findViewById(R.id.boutonPlus);
        Button boutonMoins= findViewById(R.id.boutonMoins);
        Button boutonMultiplier= findViewById(R.id.boutonMultiplier);
        Button boutonDiviser= findViewById(R.id.boutonDiviser);
        Button boutonParOuvrante= findViewById(R.id.boutonParOuvrante);
        Button boutonParFermante= findViewById(R.id.boutonParFermante);
        Button boutonVirgule= findViewById(R.id.boutonVirgule);


        bouton0.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("0");
            }
        });

        bouton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("1");
            }
        });

        bouton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("2");
            }
        });

        bouton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("3");
            }
        });

        bouton4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("4");
            }
        });

        bouton5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("5");
            }
        });

        bouton6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("6");
            }
        });

        bouton7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("7");
            }
        });

        bouton8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("8");
            }
        });

        bouton9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("9");
            }
        });

        boutonPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("+");
            }
        });

        boutonMoins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("-");
            }
        });

        boutonMultiplier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("*");
            }
        });

        boutonDiviser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("/");
            }
        });

        boutonParOuvrante.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte("(");
            }
        });

        boutonParFermante.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte(")");
            }
        });

        boutonVirgule.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTexte(",");
            }
        });

        Button boutonEgal= findViewById(R.id.boutonEgal);
        Button boutonClear = findViewById(R.id.boutonClear);
        Button boutonRetour = findViewById(R.id.boutonRetour);
        Button boutonMR= findViewById(R.id.boutonMR);
        Button boutonMC = findViewById(R.id.boutonMC);
        Button boutonMPlus = findViewById(R.id.boutonMPlus);
        Button boutonMMoins = findViewById(R.id.boutonMMoins);


        boutonEgal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                position = 0;
                String texteExpr = expression.getText().toString();
                double res = lireExpression(texteExpr);
                result.setText(String.valueOf(res));
            }
        });

        boutonClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expression.setText("");
                result.setText("");
            }
        });

        boutonRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String txt = expression.getText().toString();
                if (txt.length() > 0) {
                    String nouveauTexte = txt.substring(0, txt.length() - 1);
                    expression.setText(nouveauTexte);
                }
            }
        });

        boutonEgal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                position = 0;
                String texteExpr = expression.getText().toString();
                double res = lireExpression(texteExpr);
                result.setText(String.valueOf(res));
            }
        });


        boutonMR.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expression.setText(String.valueOf(memoire));
            }
        });
        boutonMC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                memoire = 0;
            }
        });
        boutonMPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String txt= result.getText().toString();
                memoire += Double.parseDouble(txt);
            }
        });
        boutonMMoins.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String txt= result.getText().toString();
                memoire -= Double.parseDouble(txt);
            }
        });




    }

    private void ajouterTexte(String texte) {
        String texteActuel = expression.getText().toString();
        expression.setText(texteActuel + texte);
    }

    private double lireExpression(String expr){
        ArrayList<Double> nombres = new ArrayList<>();
        ArrayList<Character> symboles = new ArrayList<>();
        String nbActuel = "";

        while (position < expr.length()) {
            char c = expr.charAt(position);

            if (c == '(') {
                position++;
                double result = lireExpression(expr);
                nombres.add(result);
            } else if(c == ')') {
                if (!nbActuel.equals("")) {
                    ajouterNombre(nombres, nbActuel);
                    nbActuel = "";
                }
                position++;
                return calculer(nombres, symboles);
            }
            else if (c=='+' || c=='-' || c=='*' || c=='/') {
                ajouterNombre(nombres, nbActuel);
                nbActuel = "";
                symboles.add(c);
                position++;
            }
            else{
                nbActuel += c;
                position++;
            }
        }

        if (!nbActuel.equals("")){
            ajouterNombre(nombres, nbActuel);
        }
        return calculer(nombres, symboles);
    }


    private double calculer(ArrayList<Double> nombres, ArrayList<Character> symboles){

        int i = 0;
        while (i < symboles.size()){
            char s = symboles.get(i);
            if (s == '*' || s=='/') {
                double a = nombres.get(i);
                double b = nombres.get(i+1);
                double res;
                if (s == '*') {
                    res = a*b;
                } else {
                    res = a / b;
                }
                nombres.set(i, res);
                nombres.remove(i+1);
                symboles.remove(i);
            } else {
                i++;
            }
        }

        double resultat = nombres.get(0);
        for (int j=0; j < symboles.size(); j++){
            char s = symboles.get(j);
            double val = nombres.get(j+1);
            if (s == '+') {
                resultat += val;
            }
            else {
                resultat -= val;
            }
        }

        return resultat;
    }

    private void ajouterNombre(ArrayList<Double> nombres, String nbActuel) {
        String nb = nbActuel.replace(',', '.');
        nombres.add(Double.parseDouble(nb));
    }


}