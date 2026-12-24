# TP - La ville : synchronisation : réponses

Répondez sous chaque question traitée, en quelques lignes, au fil de la séance,
en vous appuyant sur ce que vous avez observé (compteurs du viewer, comportements observés).
Ce fichier est rendu avec votre code (`make deliver`).

## Q1

<!-- Recensement : pourquoi le total est-il faux et variable ? -->

Le total peut être faux car les deux enfants s'exécutent en même temps et modifient le même compteur, donc des mises à jour sont perdues.
city->population++ n'est pas atomique : c'est lire la valeur, ajouter 1, écrire. Si les deux enfants lisent la même valeur (ex. 500) avant que l'un n'écrive, les deux écrivent 501 : une incrémentation est perdue. Le nombre de pertes dépend de l'ordonnancement, donc le total varie (observé : ~1 015 000 à 1 034 000 au lieu de 2 000 000).

## Q2

<!-- Valeur initiale de /city-mutex, pourquoi -->

Il faut créer /city-mutex avec la valeur 1. Il n'y a ainsi qu'un seul jeton : un seul processus à la fois peut modifier le compteur, et l'autre attend que le jeton soit rendu. Avec 0, les deux processus resteraient bloqués ; avec 2, ils passeraient en même temps et le compteur ne serait plus protégé.

## Q3

<!-- Pourquoi vider /city-start avant d'attendre ? -->
On le vide pour que les citoyens attendent l ouverture  des portes. sinon le premier citoyen prendrait ce jeton avec sem wait() et passerait immédiatement sans attendre que la maire appuie sur entrée.

## Q4

<!-- Sémaphore de case : valeur initiale, pourquoi pas un mutex, entrée au compte-gouttes -->

Le maire crée le sémaphore d'une case avec la valeur = capacité de la case (6 pour une maison, 10 pour la mairie...). Un jeton = une place libre : entrer prend un jeton (sem_trywait), sortir le rend (sem_post).
Un mutex ne vaut que 0 ou 1 : il ne laisserait entrer qu'un seul citoyen par case, alors qu'il faut en laisser entrer jusqu'à N. Il faut un sémaphore à compteur.
À l'ouverture, les 30 citoyens passent tous par la mairie (capacité 10, ou 2 avec -c 2). Quand elle est pleine, sem_trywait échoue (EAGAIN) et ils réessaient toutes les 50 ms : un nouveau n'entre que lorsqu'un citoyen quitte la mairie et rend sa place. D'où l'entrée au compte-gouttes (observé : 13, puis 19, puis 20 citoyens dans la ville).

## Q5

<!-- Pourquoi occupation et registre sous le même mutex ? -->

Un déplacement modifie trois choses qui doivent rester cohérentes : occupation de l'ancienne case (-1), occupation de la nouvelle (+1), position du citoyen dans le registre. Avec le même mutex, ces trois modifications forment une seule section critique : personne ne peut voir (ou modifier) un état intermédiaire où le citoyen est compté dans deux cases, ou dans une case différente de celle du registre. Avec deux mutex séparés, un autre processus pourrait se glisser entre les deux mises à jour.

## Q6

<!-- Interblocage : origine, condition de Coffman supprimée -->

Avec city -c 1 et -d, chaque citoyen garde sa case (son jeton) pendant qu'il attend avec sem_wait() la case voisine, elle-même occupée par un citoyen qui attend une autre case... Si l'attente forme un cycle (A attend la case de B, B attend celle de A), personne ne relâche : interblocage (observé : positions figées, FROZEN).
Les 4 conditions de Coffman sont réunies : exclusion mutuelle (1 place par case), détention et attente (je garde ma case en attendant l'autre), pas de réquisition (on ne peut pas retirer sa case à un citoyen), attente circulaire.
sem_trywait() supprime la condition « détention et attente » : si la case voisine est pleine, le citoyen n'attend pas, il reste sur place et réessaie plus tard. (Il garde sa case mais ne bloque plus en attendant.)

## Q7

<!-- Pourquoi while autour de pthread_cond_wait() ? -->

Au réveil, la condition n'est plus forcément vraie : un autre thread a pu prendre la place ou la dépêche entre le signal et le moment où le thread réveillé reprend le mutex ; il existe aussi des réveils intempestifs (spurious wakeups). La boucle while reteste la condition après chaque réveil et se rendort si besoin. Avec un if, on pourrait retirer d'un tampon vide ou écrire dans un tampon plein.

## Q8

<!-- Fin du travail des imprimeurs -->

Un compteur journalists_left (protégé par le mutex) est décrémenté par chaque journaliste qui a fini. Un imprimeur s'arrête quand le tampon est vide ET journalists_left == 0.
Le dernier journaliste fait pthread_cond_broadcast(&not_empty) : les deux imprimeurs peuvent dormir dans pthread_cond_wait() sur un tampon vide. Un simple signal n'en réveillerait qu'un ; l'autre dormirait pour toujours et pthread_join() bloquerait main(). broadcast les réveille tous, ils retestent la condition et sortent.
