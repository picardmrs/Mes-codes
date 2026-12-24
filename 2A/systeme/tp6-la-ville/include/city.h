/*
 * Unix System Programming Practical Work / TP de programmation système Unix
 * Copyright (C) 1995-2026 Alain Lebret (alain.lebret@ensicaen.fr)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * @file city.h
 * @brief The city: a 7 x 7 grid in a POSIX shared memory, with one named
 * counting semaphore per cell (its capacity). Given functions.
 */

#ifndef CITY_H
#define CITY_H

#include <sys/types.h> /* pid_t */

#define CITY_SHM        "/city"          /* shared memory of the city */
#define CITY_MUTEX      "/city-mutex"    /* mutex for the counters (parts A, C) */
#define CITY_START      "/city-start"    /* gates of the city (part B) */
#define CITY_READY      "/city-ready"    /* "I am ready" from each citizen (part B) */

#define CITY_SIZE  7                     /* the grid has CITY_SIZE x CITY_SIZE cells */
#define KIOSK_SIZE 5                     /* places in the newsroom buffer (part E) */
#define NAME_SIZE  32                    /* size of a semaphore name */

#define PLACES       5                   /* kinds of place */
#define KINDS        4                   /* kinds of citizen */
#define MAX_CITIZENS 64                  /* places in the registry */

/** Kind of place, as in the epidemic project, plus the city hall. */
typedef enum { HOUSE, BARRACKS, HOSPITAL, WASTELAND, CITY_HALL } place_t;

/** The city hall: the citizens enter the city through it. */
#define HALL_ROW 3
#define HALL_COL 3

/** Kind of citizen: each kind may enter only some kinds of place. */
typedef enum { ORDINARY, DOCTOR, FIREFIGHTER, JOURNALIST } kind_t;

/** One entry of the registry of the citizens (pid 0: free entry). */
typedef struct {
    pid_t pid;
    kind_t kind;
    int row;          /* current cell (-1 while waiting at the gates) */
    int col;
} citizen_t;

/** One cell of the grid. */
typedef struct {
    place_t type;
    int capacity;     /* maximum number of citizens */
    int occupancy;    /* citizens in the cell now (protected by CITY_MUTEX) */
} cell_t;

/** The whole city, in the shared memory CITY_SHM. */
typedef struct {
    pid_t mayor;                          /* PID of the "city" program */
    int gates_open;                       /* 1 when the mayor opened the gates */
    int waiting;                          /* citizens waiting at the gates (part B) */
    long population;                      /* census counter (part A) */
    long census_expected;                 /* value expected by the census */
    cell_t cells[CITY_SIZE][CITY_SIZE];
    int access[KINDS][PLACES];            /* 1 if a kind may enter a place
                                             (written by the mayor, read-only) */
    citizen_t registry[MAX_CITIZENS];     /* protected by CITY_MUTEX */
    int kiosk[KIOSK_SIZE];                /* copy of the newsroom buffer (part E) */
    int kiosk_count;                      /* number of dispatches in the buffer */
    int dispatches_written;
    int dispatches_printed;
} city_t;

/**
 * @brief Prints an error message with the system error, then exits.
 *
 * @param msg The error message.
 */
void manage_error_and_exit(const char *msg);

/**
 * @brief Opens the shared memory of the city and maps it.
 *
 * @return The city, or NULL if the "city" program is not running.
 */
city_t *open_city(void);

/**
 * @brief Unmaps the city (it does not destroy it).
 *
 * @param city The mapped city.
 */
void close_city(city_t *city);

/**
 * @brief Writes the name of the semaphore of a cell ("/city-cell-34").
 *
 * @param row Row of the cell.
 * @param col Column of the cell.
 * @param name Where to write the name (NAME_SIZE bytes).
 */
void cell_semaphore_name(int row, int col, char name[]);

/**
 * @brief Name of a kind of place ("house", "barracks", "city hall"...).
 *
 * @param type The kind of place.
 * @return Its name.
 */
const char *place_name(place_t type);

/**
 * @brief Name of a kind of citizen ("ordinary", "doctor"...).
 *
 * @param kind The kind of citizen.
 * @return Its name.
 */
const char *kind_name(kind_t kind);

/**
 * @brief Letter of a kind of citizen: O, D, F or J.
 *
 * @param kind The kind of citizen.
 * @return Its letter.
 */
char kind_letter(kind_t kind);

/**
 * @brief Chooses at random one of the neighbour cells (8 around, inside the
 * grid).
 *
 * @param row Row of the current cell.
 * @param col Column of the current cell.
 * @param next_row Where to store the row of the neighbour.
 * @param next_col Where to store the column of the neighbour.
 */
void random_neighbour(int row, int col, int *next_row, int *next_col);

/**
 * @brief Waits a number of milliseconds.
 *
 * @param ms Number of milliseconds.
 */
void sleep_ms(int ms);

#endif /* CITY_H */
