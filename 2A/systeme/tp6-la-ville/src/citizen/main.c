/**
 * @file main.c
 * @brief "citizen" (parts B, C, D): registers in the city, waits for the
 * gates, then walks, one step every 300 ms, only in the places its kind may
 * enter, without ever exceeding the capacity of a cell.
 * Part B (registry, gates) is given: read it, then write part C.
 *
 * Usage: citizen [-t o|d|f|j] [-u] [-d] [-f]
 *   -t  kind: ordinary (default), doctor, firefighter, journalist
 *   -u  unsynchronized: no cell semaphore (part C, to see the overflows)
 *   -d  deadlock-prone: keep the current cell while waiting for the next one
 *       (part D, with "city -c 1")
 *   -f  fast: one step every 20 ms
 */

#include <stdio.h>     /* printf(), fprintf() */
#include <stdlib.h>    /* exit(), srand(), rand() */
#include <string.h>    /* memset() */
#include <errno.h>     /* errno, EINTR */
#include <signal.h>    /* sigaction() */
#include <fcntl.h>     /* O_CREAT */
#include <unistd.h>    /* getpid(), getopt() */
#include <semaphore.h> /* sem_open(), sem_wait(), sem_trywait(), sem_post() */

#include "logger.h"
#include "city.h"

/* Set by SIGINT, SIGTERM or SIGHUP: the citizen leaves the city */
static volatile sig_atomic_t leaving = 0;

static void handle_leave(int signum) {
    (void)signum;
    leaving = 1;
}

/* Options */
static kind_t kind = ORDINARY;
static int unsynchronized = 0;
static int deadlock_prone = 0;
static int step_ms = 300;

/* Named semaphore: the mutex of the city (part A) */
static sem_t *mutex;

/**
 * @brief Opens a named semaphore that must exist (created by "city").
 */
static sem_t *open_existing(const char *name) {
    sem_t *sem = sem_open(name, 0);

    if (sem == SEM_FAILED) {
        fprintf(stderr, "%s: cannot open (is ./bin/city running?)\n", name);
        exit(EXIT_FAILURE);
    }
    return sem;
}

/**
 * @brief Takes the mutex. Ctrl-C interrupts sem_wait() (EINTR, no SA_RESTART):
 * try again, so that we never enter the critical section without the mutex.
 */
static void lock(void) {
    while (sem_wait(mutex) == -1 && errno == EINTR) {
        /* interrupted by a signal: wait again */
    }
}

static void unlock(void) {
    sem_post(mutex);
}

/**
 * @brief Part B (given): takes a free entry of the registry, under the mutex.
 *
 * @return Index of the entry.
 */
static int register_citizen(city_t *city) {
    int i;

    lock();
    for (i = 0; i < MAX_CITIZENS && city->registry[i].pid != 0; i++) {
    }
    if (i < MAX_CITIZENS) {
        city->registry[i].pid = getpid();
        city->registry[i].kind = kind;
        city->registry[i].row = -1;           /* at the gates */
        city->registry[i].col = -1;
    }
    unlock();
    if (i == MAX_CITIZENS) {
        fprintf(stderr, "The registry is full (%d citizens)\n", MAX_CITIZENS);
        exit(EXIT_FAILURE);
    }
    return i;
}

/**
 * @brief Part B (given): frees the entry of the registry, under the mutex.
 */
static void unregister_citizen(city_t *city, int entry) {
    lock();
    city->registry[entry].pid = 0;
    unlock();
}

/**
 * @brief Part B (given): waits until the mayor opens the gates.
 *
 * The gate semaphore may hold old posts: drain it first, then say "ready",
 * then wait. Ctrl-C while waiting: the citizen leaves the registry.
 */
static void wait_for_gates(city_t *city, int entry) {
    sem_t *start = open_existing(CITY_START);
    sem_t *ready = open_existing(CITY_READY);

    while (sem_trywait(start) == 0) {
        /* drain: remove the old posts */
    }
    sem_post(ready);
    lock();
    city->waiting++;                 /* shown by the viewer */
    unlock();
    printf("Citizen %ld: ready, waiting for the gates\n", (long)getpid());
    while (sem_wait(start) == -1) {
        if (errno != EINTR || leaving) {
            lock();
            city->waiting--;
            unlock();
            unregister_citizen(city, entry);   /* no ghost at the gates */
            exit(EXIT_SUCCESS);      /* Ctrl-C before the gates opened */
        }
    }
    lock();
    city->waiting--;
    unlock();
    sem_close(start);
    sem_close(ready);
}

/* TO COMPLETE: part C (and D) */
/* Les sémaphores des cases (un par case) */
static sem_t *cells[CITY_SIZE][CITY_SIZE];

static void open_cells(void) {
    char name[NAME_SIZE];

    for (int r = 0; r < CITY_SIZE; r++) {
        for (int c = 0; c < CITY_SIZE; c++) {
            cell_semaphore_name(r, c, name);
            cells[r][c] = open_existing(name);
        }
    }
}

/* Entrer par la mairie. Renvoie 1 si on est entré, 0 si Ctrl-C avant. */
static int enter_city(city_t *city, int entry) {
    if (!unsynchronized) {
        while (sem_trywait(cells[HALL_ROW][HALL_COL]) == -1) {
            if (leaving) {
                return 0;
            }
            sleep_ms(50);              /* mairie pleine : on réessaie */
        }
    }
    lock();
    city->cells[HALL_ROW][HALL_COL].occupancy++;
    city->registry[entry].row = HALL_ROW;
    city->registry[entry].col = HALL_COL;
    unlock();
    return 1;
}

/* Se déplacer jusqu'au Ctrl-C */
static void walk(city_t *city, int entry) {
    while (!leaving) {
        int row = city->registry[entry].row;
        int col = city->registry[entry].col;
        int next_row, next_col;

        sleep_ms(step_ms);
        random_neighbour(row, col, &next_row, &next_col);

        /* 1. Ai-je le droit d'y aller ? */
        if (!city->access[kind][city->cells[next_row][next_col].type]) {
            continue;
        }
        /* 2. Y a-t-il une place libre ? */
        if (!unsynchronized) {
            if (deadlock_prone) {
                /* Partie D : on attend la place EN GARDANT l'ancienne
                   (détention et attente) -> interblocage possible */
                if (sem_wait(cells[next_row][next_col]) == -1) {
                    continue;          /* EINTR (Ctrl-C) : la boucle teste leaving */
                }
            } else if (sem_trywait(cells[next_row][next_col]) == -1) {
                continue;              /* EAGAIN : case pleine, on reste */
            }
        }
        /* 3. Je déménage */
        lock();
        city->cells[row][col].occupancy--;
        city->cells[next_row][next_col].occupancy++;
        city->registry[entry].row = next_row;
        city->registry[entry].col = next_col;
        unlock();
        if (!unsynchronized) {
            sem_post(cells[row][col]);   /* je libère mon ancienne place */
        }
    }
}

/* Quitter la ville */
static void leave_city(city_t *city, int entry) {
    int row = city->registry[entry].row;
    int col = city->registry[entry].col;

    lock();
    city->cells[row][col].occupancy--;
    city->registry[entry].pid = 0;
    unlock();
    if (!unsynchronized) {
        sem_post(cells[row][col]);
    }
}

static void read_options(int argc, char *argv[]) {
    int option;

    while ((option = getopt(argc, argv, "t:udf")) != -1) {
        switch (option) {
            case 't':
                kind = optarg[0] == 'd' ? DOCTOR : optarg[0] == 'f' ? FIREFIGHTER
                     : optarg[0] == 'j' ? JOURNALIST : ORDINARY;
                break;
            case 'u': unsynchronized = 1; break;
            case 'd': deadlock_prone = 1; break;
            case 'f': step_ms = 20; break;
            default:
                fprintf(stderr, "Usage: %s [-t o|d|f|j] [-u] [-d] [-f]\n", argv[0]);
                exit(EXIT_FAILURE);
        }
    }
}

int main(int argc, char *argv[]) {
    struct sigaction action;
    city_t *city;
    int entry;

    load_config("logger.conf");
    read_options(argc, argv);
    srand((unsigned)getpid());

    memset(&action, 0, sizeof(action));
    action.sa_handler = handle_leave;
    sigemptyset(&action.sa_mask);
    action.sa_flags = 0;            /* no SA_RESTART: sem_wait() is interrupted */
    sigaction(SIGINT, &action, NULL);
    sigaction(SIGTERM, &action, NULL);
    sigaction(SIGHUP, &action, NULL);     /* terminal closed */

    city = open_city();
    if (city == NULL) {
        fprintf(stderr, "The city is not running: start ./bin/city first\n");
        return EXIT_FAILURE;
    }

    mutex = sem_open(CITY_MUTEX, O_CREAT, 0600, 1);
    if (mutex == SEM_FAILED) {
        manage_error_and_exit("sem_open");
    }

    /* Part B (given): registry, then the gates */
    entry = register_citizen(city);
    wait_for_gates(city, entry);

    /* TO COMPLETE: part C (and D): enter through the city hall, walk until
       Ctrl-C, then leave the city */

           /* Part C */
    open_cells();
    if (enter_city(city, entry)) {
        walk(city, entry);
        leave_city(city, entry);
    } else {
        unregister_citizen(city, entry);
    }

    close_city(city);
    return EXIT_SUCCESS;
}
