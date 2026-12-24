# Mes codes

Projets et travaux pratiques réalisés pendant mon cursus d'ingénieur en informatique à l'ENSICAEN, classés par année.

## À voir en premier

| Projet | Année | Technologies | En bref |
|---|---|---|---|
| [Jumeau numérique](2A/jumeau-numerique) | 2A | Java, JavaFX, Gradle, JUnit | Simulation d'un atelier de production, architecture MVP (projet de groupe) |
| [Pilote autonome 150cc](1A/challenge-programmation) | 1A | C | Pilote de course : Dijkstra inversé et A* (projet de groupe) |
| [Quantification d'images](1A/tpe-histogramme) | 1A | C | Réduction du nombre de couleurs d'une image PPM (en binôme) |
| [La ville](2A/systeme/tp6-la-ville) | 2A | C, POSIX | Processus, sémaphores et threads producteurs/consommateurs |

## 2A

| Dossier | Contenu |
|---|---|
| [jumeau-numerique](2A/jumeau-numerique) | Simulation de production avec interface JavaFX |
| [systeme/tp3-crible-eratosthene](2A/systeme/tp3-crible-eratosthene) | Nombres premiers par une chaîne de processus reliés par des tubes |
| [systeme/tp4-produit-matriciel](2A/systeme/tp4-produit-matriciel) | Produit de matrices multithreadé |
| [systeme/tp6-la-ville](2A/systeme/tp6-la-ville) | Synchronisation de processus et de threads |
| [ia/lab1-sokoban](2A/ia/lab1-sokoban) | Recherche dans un espace d'états : BFS, GBFS, A*, IDS (IDA* non réalisé) |
| [ia/lab2-sudoku](2A/ia/lab2-sudoku) | Satisfaction de contraintes : forward checking, AC-3, MAC |
| [android/flux-rss](2A/android/flux-rss) | Lecteur de flux RSS avec sauvegarde locale des articles |
| [android/calculatrice](2A/android/calculatrice) | Calculatrice Android |
| [calculatrice-lex-yacc](2A/calculatrice-lex-yacc) | Calculatrice sur les nombres complexes, avec variables |
| [cpp](2A/cpp) | Matrices, planche à clous et ensemble générique (en binôme avec Rayan Ramdani) |
| [pagerank](2A/pagerank) | Notebook sur l'algorithme PageRank |

## 1A

| Dossier | Contenu |
|---|---|
| [challenge-programmation](1A/challenge-programmation) | Pilote autonome, rapport et diaporama |
| [tpe-histogramme](1A/tpe-histogramme) | Histogramme et quantification d'images |
| [algorithmique](1A/algorithmique) | Listes, tas, tables de hachage, arbres, graphes et tests unitaires |
| [langage-c](1A/langage-c) | Annuaire, file et traitement d'images PPM |
| [java](1A/java) | TP de programmation orientée objet |
| [site-web](1A/site-web) | Pages HTML et CSS |

## Compilation

La plupart des projets en C et C++ se compilent avec `make` dans leur dossier. Cas particuliers :

- **TP système** : les programmes fournis par l'enseignant ne sont pas inclus, il faut donc nommer les cibles : `make simple fsieve` (TP3), `make matrix_product` (TP4), `make census citizen newsroom` (TP6). Au TP6, `census` et `citizen` ont besoin du programme fourni `city` pour fonctionner.
- **Calculatrice Lex/Yacc** : `flex calcul.l && bison -d calcul.y && g++ -std=c++17 calcul.tab.c -o calcul`
- **Jumeau numérique** : `./gradlew run` (Java 17)
- **Android** : ouvrir le dossier dans Android Studio

Certains TP s'appuient sur du code de départ fourni par les enseignants de l'ENSICAEN ; leurs mentions d'auteur et de licence sont conservées dans les fichiers.
