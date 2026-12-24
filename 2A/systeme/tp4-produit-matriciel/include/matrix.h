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
 * @file matrix.h
 * @brief Square matrices, product with one thread or with several threads.
 */

#ifndef MATRIX_H
#define MATRIX_H

#define MAX_SIZE 4000      /* larger matrices need too much time */
#define PRINT_LIMIT 8      /* matrices up to this size are printed */

/**
 * @brief A matrix of doubles. The values are stored in one block, row after
 * row; data[i] points to the first value of row i.
 */
typedef struct matrix {
    unsigned int rows;
    unsigned int columns;
    double **data;
} matrix_t;

/* ---- Given: matrix.c ---- */

/**
 * @brief Prints an error message with the system error, then exits.
 *
 * @param msg The error message.
 */
void manage_error_and_exit(const char *msg);

/**
 * @brief Creates a matrix filled with zeros, or with random values.
 *
 * @param rows Number of rows.
 * @param columns Number of columns.
 * @param random 1 to fill the matrix with random values, 0 for zeros.
 * @return The new matrix (the program exits if memory is missing).
 */
matrix_t *create_matrix(unsigned int rows, unsigned int columns, int random);

/**
 * @brief Frees a matrix.
 *
 * @param m The matrix.
 */
void free_matrix(matrix_t *m);

/**
 * @brief Prints a matrix.
 *
 * @param m The matrix.
 */
void print_matrix(const matrix_t *m);

/**
 * @brief Tells if two matrices have the same values.
 *
 * @param m1 First matrix.
 * @param m2 Second matrix.
 * @return 1 if they are equal, 0 otherwise.
 */
int compare_matrices(const matrix_t *m1, const matrix_t *m2);

/**
 * @brief Computes one value of the product: row r of a times column c of b.
 *
 * @param a First matrix.
 * @param b Second matrix.
 * @param r Row in a.
 * @param c Column in b.
 * @return The value result[r][c].
 */
double product_value(const matrix_t *a, const matrix_t *b,
                     unsigned int r, unsigned int c);

/**
 * @brief Real time (wall-clock time), in seconds, from a fixed moment.
 *
 * Uses clock_gettime(CLOCK_MONOTONIC): the difference of two calls gives
 * the time that really passed, whatever the number of threads.
 *
 * @return A time in seconds.
 */
double elapsed_seconds(void);

/**
 * @brief Processor time used by the process (all its threads), in seconds.
 *
 * @return A time in seconds, given by clock().
 */
double cpu_seconds(void);

/* ---- matrix_product.c ---- */

/**
 * @brief Computes result = a x b with one thread (the main thread) (given).
 *
 * @param a First matrix.
 * @param b Second matrix.
 * @param result The product (same size, already created).
 */
void mono_thread_product(const matrix_t *a, const matrix_t *b,
                         matrix_t *result);


/**
 * @brief Computes result = a x b with several threads: each thread computes
 * a band of rows of the result.
 *
 * @param a First matrix.
 * @param b Second matrix.
 * @param result The product (same size, already created).
 * @param thread_count Number of threads.
 */
void multi_thread_product(const matrix_t *a, const matrix_t *b,
                          matrix_t *result, int thread_count);

#endif /* MATRIX_H */
