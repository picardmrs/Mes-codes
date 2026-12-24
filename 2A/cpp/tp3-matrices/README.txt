TP3 - Calcul matriciel
ENSICAEN - 2e année Informatique - Année 2025-2026

Auteurs :
- Marius Picard
- Rayan Ramdani

Compilation : make (construit main et moveTest). La partie 2.2 (facultative) n'est pas faite.

1. Règle transgressée par l'opérateur [] :
L'encapsulation, on rend un pointeur sur le tableau interne de la classe.

2. Alternative :
L'opérateur (), a(i,j), qui vérifie les indices.

3. Méthodes, fonctions ou amies :
Méthodes pour =, [], (), - unaire, isSquare, transpose. Fonctions simples pour +, - et * et identity. Amies pour << et >> car le premier argument est le flux.

4. Valgrind :
valgrind --leak-check=full ./main
total heap usage: 25 allocs, 25 frees, 79,284 bytes allocated
All heap blocks were freed -- no leaks are possible
ERROR SUMMARY: 0 errors from 0 contexts

valgrind --leak-check=full ./moveTest
total heap usage: 2 allocs, 2 frees, 77,824 bytes allocated
All heap blocks were freed -- no leaks are possible
ERROR SUMMARY: 0 errors from 0 contexts

5. Trace de moveTest (-fno-elide-constructors) :
Matrix(Matrix&&) ...d60 <- ...ce0
Matrix(Matrix&&) ...d70 <- ...ce0
operator=(Matrix&&) ...d50 <- ...d70
Matrix(Matrix&&) ...d70 <- ...ce0

Ligne 1 : Matrix d = a*b, le return de operator* déplace la matrice locale r (...ce0) dans d.
Ligne 2 : c = a*b, le return déplace r dans un temporaire.
Ligne 3 : le temporaire est déplacé dans c (affectation par déplacement).
Ligne 4 : foo(c*c), le return déplace r dans le paramètre de foo.
