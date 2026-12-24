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
 * @file matrix.c
 * @brief Given functions: matrices, one value of the product, time.
 */

#include <stdio.h>     /* printf(), perror() */
#include <stdlib.h>    /* malloc(), calloc(), free(), rand() */
#include <time.h>      /* clock_gettime(), clock() */

#include "logger.h"
#include "matrix.h"

void manage_error_and_exit(const char *msg) {
    perror(msg);
    log_error("%s", msg);
    exit(EXIT_FAILURE);
}

matrix_t *create_matrix(unsigned int rows, unsigned int columns, int random) {
    matrix_t *m;
    unsigned int i;
    unsigned int j;

    m = malloc(sizeof(matrix_t));
    if (m == NULL) {
        manage_error_and_exit("malloc");
    }
    m->rows = rows;
    m->columns = columns;

    /* One block for all the values, and one pointer for each row */
    m->data = malloc(rows * sizeof(double *));
    if (m->data == NULL) {
        manage_error_and_exit("malloc");
    }
    m->data[0] = calloc((size_t)rows * columns, sizeof(double));
    if (m->data[0] == NULL) {
        manage_error_and_exit("calloc");
    }
    for (i = 1; i < rows; i++) {
        m->data[i] = m->data[i - 1] + columns;
    }

    if (random) {
        for (i = 0; i < rows; i++) {
            for (j = 0; j < columns; j++) {
                m->data[i][j] = (double)(rand() % 10);
            }
        }
    }
    return m;
}

void free_matrix(matrix_t *m) {
    if (m != NULL) {
        free(m->data[0]);
        free(m->data);
        free(m);
    }
}

void print_matrix(const matrix_t *m) {
    unsigned int i;
    unsigned int j;

    for (i = 0; i < m->rows; i++) {
        for (j = 0; j < m->columns; j++) {
            printf("%6.0f ", m->data[i][j]);
        }
        printf("\n");
    }
}

int compare_matrices(const matrix_t *m1, const matrix_t *m2) {
    unsigned int i;
    unsigned int j;

    if (m1->rows != m2->rows || m1->columns != m2->columns) {
        return 0;
    }
    for (i = 0; i < m1->rows; i++) {
        for (j = 0; j < m1->columns; j++) {
            /* Same operations in the same order: the values are identical */
            if (m1->data[i][j] != m2->data[i][j]) {
                return 0;
            }
        }
    }
    return 1;
}

double product_value(const matrix_t *a, const matrix_t *b,
                     unsigned int r, unsigned int c) {
    double sum = 0.0;
    unsigned int k;

    for (k = 0; k < a->columns; k++) {
        sum += a->data[r][k] * b->data[k][c];
    }
    return sum;
}

double elapsed_seconds(void) {
    struct timespec now;

    clock_gettime(CLOCK_MONOTONIC, &now);
    return (double)now.tv_sec + (double)now.tv_nsec / 1e9;
}

double cpu_seconds(void) {
    return (double)clock() / CLOCKS_PER_SEC;
}
