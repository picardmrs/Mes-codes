TP4 - Héritage & planche à clous
ENSICAEN - 2e année Informatique - Année 2025-2026

Auteurs :
- Marius Picard
- Rayan Ramdani

Compilation : make. Les améliorations bonus ne sont pas faites.

1. Nom du sous-graphe :
Un arbre couvrant.

2. Propriété du destructeur d'Obstacle :
Il doit être virtuel, sinon delete sur un Obstacle* n'appelle pas le destructeur de Clou ou Compteur.

3. Résultat :
1
1 1
1 2 1
1 3 3 1
1 4 6 4 1
1 5 10 10 5 1
Ça correspond au triangle de Pascal.

4. Valgrind :
valgrind --leak-check=full ./main
total heap usage: 97 allocs, 97 frees, 80,800 bytes allocated
All heap blocks were freed -- no leaks are possible
ERROR SUMMARY: 0 errors from 0 contexts
