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
 * @file city_lib.c
 * @brief Given functions shared by all the programs of the city.
 */

#include <stdio.h>     /* perror(), snprintf() */
#include <stdlib.h>    /* exit(), rand(), getenv() */
#include <time.h>      /* nanosleep() */
#include <fcntl.h>     /* O_RDWR */
#include <unistd.h>    /* close() */
#include <sys/mman.h>  /* shm_open(), mmap(), munmap() */

#include "logger.h"
#include "city.h"

void manage_error_and_exit(const char *msg) {
    perror(msg);
    log_error("%s", msg);
    exit(EXIT_FAILURE);
}

city_t *open_city(void) {
    city_t *city;
    int fd = shm_open(CITY_SHM, O_RDWR, 0);

    if (fd == -1) {
        return NULL;
    }
    city = mmap(NULL, sizeof(city_t), PROT_READ | PROT_WRITE, MAP_SHARED, fd, 0);
    close(fd);
    if (city == MAP_FAILED) {
        manage_error_and_exit("mmap");
    }
    return city;
}

void close_city(city_t *city) {
    if (munmap(city, sizeof(city_t)) == -1) {
        manage_error_and_exit("munmap");
    }
}

void cell_semaphore_name(int row, int col, char name[]) {
    snprintf(name, NAME_SIZE, "/city-cell-%d%d", row, col);
}

const char *place_name(place_t type) {
    switch (type) {
        case HOUSE:    return "house";
        case BARRACKS: return "barracks";
        case HOSPITAL: return "hospital";
        case CITY_HALL: return "city hall";
        default:       return "waste land";
    }
}

const char *kind_name(kind_t kind) {
    switch (kind) {
        case ORDINARY:    return "ordinary";
        case DOCTOR:      return "doctor";
        case FIREFIGHTER: return "firefighter";
        default:          return "journalist";
    }
}

char kind_letter(kind_t kind) {
    return "ODFJ"[kind];
}

void random_neighbour(int row, int col, int *next_row, int *next_col) {
    int r;
    int c;

    do {
        r = row + rand() % 3 - 1;    /* -1, 0 or +1 */
        c = col + rand() % 3 - 1;
    } while ((r == row && c == col) || r < 0 || r >= CITY_SIZE
             || c < 0 || c >= CITY_SIZE);
    *next_row = r;
    *next_col = c;
}

void sleep_ms(int ms) {
    struct timespec delay;

    delay.tv_sec = ms / 1000;
    delay.tv_nsec = (long)(ms % 1000) * 1000000L;
    nanosleep(&delay, NULL);
}
