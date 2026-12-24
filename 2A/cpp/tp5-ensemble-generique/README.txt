TP5 - Modèles de classes et de fonctions
ENSICAEN - 2e année Informatique - Année 2025-2026

Auteurs :
- Marius Picard
- Rayan Ramdani

Compilation : make. Le modèle Set est entièrement dans Set.h.

1. Pourquoi singleton(string("void")) et pas singleton("void") :
"void" est un const char*, donc T serait déduit en const char* et on aurait un Set<const char*>. On ne peut pas le soustraire à dictionary qui est un Set<string>.
