/**
 * @file matrix_product.c
 * @brief Product of two matrices with one thread (given), then with several
 * threads: one band of rows of the result for each thread.
 */

#include <stdio.h>     /* fprintf() */
#include <stdlib.h>    /* malloc(), free(), exit() */
#include <string.h>    /* strerror() */
#include <pthread.h>   /* pthread_create(), pthread_join() */

#include "logger.h"
#include "matrix.h"

/* Given: the product with one thread, as a model */
void mono_thread_product(const matrix_t *a, const matrix_t *b,
                         matrix_t *result) {
    unsigned int i;
    unsigned int j;

    for (i = 0; i < result->rows; i++) {
        for (j = 0; j < result->columns; j++) {
            result->data[i][j] = product_value(a, b, i, j);
        }
    }
}

typedef struct {
    const matrix_t *a;
    const matrix_t *b;
    matrix_t *result;
    unsigned int first_row;
    unsigned int last_row;
} band_t;

static void *compute_band(void *arg) {
    band_t *band = (band_t *)arg;
    unsigned int i;
    unsigned int j;

    for (i = band->first_row; i < band->last_row; i++) {
        for (j = 0; j < band->result->columns; j++) {
            band->result->data[i][j] = product_value(band->a, band->b, i, j);
        }
    }
    return NULL;
}

void multi_thread_product(const matrix_t *a, const matrix_t *b,
                          matrix_t *result, int thread_count) {
    pthread_t *threads;
    band_t *bands;
    unsigned int n = (unsigned int)thread_count;
    unsigned int size = result->rows / n;
    unsigned int extra = result->rows % n;
    unsigned int row = 0;
    unsigned int t;
    int err;

    threads = malloc(n * sizeof(pthread_t));
    bands = malloc(n * sizeof(band_t));
    if (threads == NULL || bands == NULL) {
        manage_error_and_exit("malloc");
    }

    for (t = 0; t < n; t++) {
        bands[t].a = a;
        bands[t].b = b;
        bands[t].result = result;
        bands[t].first_row = row;
        row += size + (t < extra ? 1 : 0);
        bands[t].last_row = row;

        err = pthread_create(&threads[t], NULL, compute_band, &bands[t]);
        if (err != 0) {
            log_error("pthread_create: %s", strerror(err));
            exit(EXIT_FAILURE);
        }
    }

    for (t = 0; t < n; t++) {
        err = pthread_join(threads[t], NULL);
        if (err != 0) {
            log_error("pthread_join: %s", strerror(err));
            exit(EXIT_FAILURE);
        }
    }

    free(bands);
    free(threads);
}
