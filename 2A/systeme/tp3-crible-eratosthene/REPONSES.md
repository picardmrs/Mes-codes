# TP - Crible d'Ératosthène : réponses

Répondez sous chaque question traitée, en quelques lignes, au fil de la séance,
en vous appuyant sur ce que vous avez observé (messages affichés, arbre de `proctree`, fichier produit).
Ce fichier est rendu avec votre code (`make deliver`).

## Q1

Sans le close(fd[WRITE_END]) du parent le programme ne se termine pas : l'enfant affiche les nombres de 0 à 9 puis reste bloqué dans read() et le parent reste bloqué dans wait()

## Q2

Il y a un filtre par nombre premier en dessous de 100 donc 25 filtres et le parent. 
Dès que le parent a envoyé 100 aucun  n'a encore reçu la condition d'arrêt donc il en reste 26. 

(parent) -> filtre 2 -> filtre 3 -> filtre 5 -> filtre 7 -> ... -> filtre 89 -> filtre 97


## Q3

Un nouveau filtre est créé dès que le précedant rencontr un nouveau nouvau nombre premier. Dès que un nouveau filtre est créé il écrit le nombre premier que il vient de recevoir avant de tranmettre quoi que c soit. Donc comme les nombre arrivent dans l ordre croissant, ils sont écrit dans l ordre corissant. 

## Q4

L'EOF est géré par le noyau donc la fin du flux se propage même en cas d'interruption.
