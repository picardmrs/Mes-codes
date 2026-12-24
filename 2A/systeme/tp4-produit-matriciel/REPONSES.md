# TP - Produit de matrices avec des threads : réponses

Répondez sous chaque question traitée, en quelques lignes, au fil de la séance,
en vous appuyant sur ce que vous avez observé (temps mesurés, nombre de coeurs, ligne Speedup).
Ce fichier est rendu avec votre code (`make deliver`).

## Q1

<!-- Pourquoi aucun mutex n'est-il nécessaire ? -->

Chaque thread écrit seulement dans ses lignes de result et a et b sont juste lues donc aucune case n est modifiée par deux threads en même temps


## Q2

<!-- Prévoir puis vérifier : tous les threads sur la même bande ? -->

On s attend a ce que plusieurs threads calculent la même bande
On obtient Same result: NO a chaque fois
pthread_create reçoit juste l adresse de la structure donc tous les threads lisent la même structure qui a deja été modifiée par la boucle

## Q3

<!-- Pourquoi le temps CPU dépasse-t-il le temps réel ? -->

Le temps CPU additionne le temps de tous les threads sur tous les coeurs donc il dépasse le temps réel.
Pour le gain il faut comparer le temps réel

## Q4

<!-- Plus de threads que de coeurs : comment évolue le temps ? -->

Le temps baisse jusqu a 4 threads (4 coeurs) puis ne baisse plus voire remonte un peu
Tous les coeurs sont deja occupés donc les threads en plus attendent leur tour

## Q5

<!-- Matrice 50 et 8 threads : valeur de Speedup, explication -->

Speedup inférieur a 1 (entre 0.3 et 0.8)
La matrice est trop petite donc créer et attendre les threads prend plus de temps que le calcul
