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
 * @file main.c
 * @brief "matrix_product": product of two random square matrices, first
 * with one thread, then with several threads; compares times and results.
 *
 * Usage: matrix_product [size] [thread_count]   (default: 1000 4)
 * The last line ("RESULT size threads real_1 real_n") is easy to plot.
 */

#include <stdio.h>     /* printf(), fprintf() */
#include <stdlib.h>    /* atoi(), EXIT_SUCCESS, EXIT_FAILURE */

#include "logger.h"
#include "matrix.h"

#define DEFAULT_SIZE 1000
#define DEFAULT_THREADS 4

/**
 * @brief Reads the size and the number of threads (given).
 *
 * @param argc Number of arguments.
 * @param argv Arguments.
 * @param size Where to store the size of the matrices.
 * @param thread_count Where to store the number of threads.
 */
static void read_arguments(int argc, char *argv[], int *size,
                           int *thread_count) {
    *size = (argc > 1) ? atoi(argv[1]) : DEFAULT_SIZE;
    *thread_count = (argc > 2) ? atoi(argv[2]) : DEFAULT_THREADS;

    if (*size < 1 || *size > MAX_SIZE || *thread_count < 1) {
        fprintf(stderr, "Usage: %s [size (1-%d)] [thread_count (1 or more)]\n",
                argv[0], MAX_SIZE);
        exit(EXIT_FAILURE);
    }
}

int main(int argc, char *argv[]) {
    int size;
    int thread_count;
    matrix_t *a;
    matrix_t *b;
    matrix_t *result_1;
    matrix_t *result_n;
    double real_start, cpu_start;
    double real_1, cpu_1;
    double real_n, cpu_n;

    if (load_config("logger.conf") != 0) {
        fprintf(stderr, "Cannot load the logger configuration\n");
        return EXIT_FAILURE;
    }
    read_arguments(argc, argv, &size, &thread_count);
    log_info("Starting \"matrix_product\"");

    a = create_matrix(size, size, 1);
    b = create_matrix(size, size, 1);
    result_1 = create_matrix(size, size, 0);
    result_n = create_matrix(size, size, 0);
    printf("Size %d x %d, %d threads\n", size, size, thread_count);

    /* One thread */
    real_start = elapsed_seconds();
    cpu_start = cpu_seconds();
    mono_thread_product(a, b, result_1);
    real_1 = elapsed_seconds() - real_start;
    cpu_1 = cpu_seconds() - cpu_start;
    printf("1 thread:    real %8.3f s   CPU %8.3f s\n", real_1, cpu_1);

    /* Several threads */
    real_start = elapsed_seconds();
    cpu_start = cpu_seconds();
    multi_thread_product(a, b, result_n, thread_count);
    real_n = elapsed_seconds() - real_start;
    cpu_n = cpu_seconds() - cpu_start;
    printf("%d threads: %s real %8.3f s   CPU %8.3f s\n", thread_count,
           thread_count < 10 ? " " : "", real_n, cpu_n);

    printf("Same result: %s\n", compare_matrices(result_1, result_n) ? "yes" : "NO");
    printf("Speedup: %.2f\n", real_1 / real_n);
    if (size <= PRINT_LIMIT) {
        printf("\nResult:\n");
        print_matrix(result_n);
    }
    printf("RESULT %d %d %.4f %.4f\n", size, thread_count, real_1, real_n);

    free_matrix(a);
    free_matrix(b);
    free_matrix(result_1);
    free_matrix(result_n);
    log_info("Exiting \"matrix_product\"");
    return EXIT_SUCCESS;
}
