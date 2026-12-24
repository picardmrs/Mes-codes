/**
 * @file main.c
 * @brief "newsroom" (part E): 3 journalist threads (producers) and 2 printer
 * threads (consumers) share a circular buffer of KIOSK_SIZE dispatches,
 * protected by a mutex, with two condition variables.
 *
 * Usage: newsroom   (works with or without ./bin/city running)
 */

#include <stdio.h>     /* printf() */
#include <stdlib.h>    /* exit() */
#include <pthread.h>   /* pthread_*() */

#include "logger.h"
#include "city.h"

#define JOURNALISTS 3
#define PRINTERS    2

/* Le tampon circulaire, partagé par les 5 threads du processus */
static int buffer[KIOSK_SIZE];
static int head = 0;           /* prochaine case à lire */
static int tail = 0;           /* prochaine case à écrire */
static int count = 0;          /* nombre de dépêches dans le tampon */
static int journalists_left = JOURNALISTS;   /* pour la fin du travail */

static pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;
static pthread_cond_t not_full = PTHREAD_COND_INITIALIZER;   /* une place libre */
static pthread_cond_t not_empty = PTHREAD_COND_INITIALIZER;  /* une dépêche dispo */

static city_t *city = NULL;    /* NULL si le maire n'est pas lancé */

/* Argument d'un journaliste : ses numéros de dépêches */
typedef struct {
    int id;
    int first;                 /* premier numéro */
    int how_many;              /* nombre de dépêches */
} journalist_arg_t;

/* Copie le tampon dans la ville pour le viewer (appelée sous le mutex) */
static void update_kiosk(void) {
    if (city == NULL) {
        return;
    }
    for (int i = 0; i < count; i++) {
        city->kiosk[i] = buffer[(head + i) % KIOSK_SIZE];
    }
    city->kiosk_count = count;
}

static void *journalist(void *arg) {
    journalist_arg_t *a = (journalist_arg_t *)arg;

    for (int n = a->first; n < a->first + a->how_many; n++) {
        sleep_ms(150);                         /* rédiger la dépêche */

        pthread_mutex_lock(&mutex);
        while (count == KIOSK_SIZE) {          /* while, pas if (Q7) */
            pthread_cond_wait(&not_full, &mutex);
        }
        buffer[tail] = n;                      /* déposer */
        tail = (tail + 1) % KIOSK_SIZE;
        count++;
        if (city != NULL) {
            city->dispatches_written++;
        }
        update_kiosk();
        pthread_cond_signal(&not_empty);       /* réveiller un imprimeur */
        pthread_mutex_unlock(&mutex);
        printf("Journalist %d: wrote dispatch %d\n", a->id, n);
    }

    /* Fin du travail : le dernier journaliste réveille TOUS les imprimeurs */
    pthread_mutex_lock(&mutex);
    journalists_left--;
    if (journalists_left == 0) {
        pthread_cond_broadcast(&not_empty);
    }
    pthread_mutex_unlock(&mutex);
    return NULL;
}

static void *printer(void *arg) {
    int id = *(int *)arg;

    for (;;) {
        pthread_mutex_lock(&mutex);
        while (count == 0 && journalists_left > 0) {
            pthread_cond_wait(&not_empty, &mutex);
        }
        if (count == 0) {                      /* vide ET plus de journaliste */
            pthread_mutex_unlock(&mutex);
            break;
        }
        int n = buffer[head];                  /* retirer */
        head = (head + 1) % KIOSK_SIZE;
        count--;
        if (city != NULL) {
            city->dispatches_printed++;
        }
        update_kiosk();
        pthread_cond_signal(&not_full);        /* réveiller un journaliste */
        pthread_mutex_unlock(&mutex);

        printf("Printer %d: printed dispatch %d\n", id, n);   /* traiter */
    }
    printf("Printer %d: done\n", id);
    return NULL;
}

int main(void) {
    pthread_t journalists[JOURNALISTS], printers[PRINTERS];
    journalist_arg_t jargs[JOURNALISTS] = {{1, 1, 6}, {2, 7, 6}, {3, 13, 8}};
    int pids[PRINTERS] = {1, 2};
    int err;

    load_config("logger.conf");
    city = open_city();                        /* facultatif : affichage */
    if (city != NULL) {
        city->kiosk_count = 0;
        city->dispatches_written = 0;
        city->dispatches_printed = 0;
    }

    /* D'abord les imprimeurs, puis les journalistes */
    for (int i = 0; i < PRINTERS; i++) {
        err = pthread_create(&printers[i], NULL, printer, &pids[i]);
        if (err != 0) {
            fprintf(stderr, "pthread_create: error %d\n", err);
            exit(EXIT_FAILURE);
        }
    }
    for (int i = 0; i < JOURNALISTS; i++) {
        err = pthread_create(&journalists[i], NULL, journalist, &jargs[i]);
        if (err != 0) {
            fprintf(stderr, "pthread_create: error %d\n", err);
            exit(EXIT_FAILURE);
        }
    }

    for (int i = 0; i < JOURNALISTS; i++) {
        pthread_join(journalists[i], NULL);
    }
    for (int i = 0; i < PRINTERS; i++) {
        pthread_join(printers[i], NULL);
    }
    printf("All the threads are done.\n");

    if (city != NULL) {
        close_city(city);
    }
    return EXIT_SUCCESS;
}
