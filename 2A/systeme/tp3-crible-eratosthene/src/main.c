/**
 * @file main.c
 * @brief "fsieve": prime numbers up to max_number, with the sieve of
 * Eratosthenes as a chain of processes (M. D. McIlroy, C. A. R. Hoare).
 *
 * Usage: fsieve [-s] [max_number]   (-s: slow, 100 ms between two numbers)
 */

#include <stdio.h>     /* fopen(), fprintf() */
#include <stdlib.h>    /* atoi(), EXIT_SUCCESS, EXIT_FAILURE */
#include <sys/types.h> /* pid_t */
#include <sys/wait.h>  /* wait() */
#include <unistd.h>    /* getopt() */

#include "fsieve.h"
#include "logger.h"

/**
 * @brief Reads the options and the maximum number (given).
 *
 * @param argc Number of arguments.
 * @param argv Arguments.
 * @param max_number Where to store the maximum number.
 * @param slow Where to store 1 if the option -s is given.
 */
static void read_arguments(int argc, char *argv[], int *max_number, int *slow) {
    int option;

  *slow = 0;
    while ((option = getopt(argc, argv, "s")) != -1) {
        if (option == 's') {
      *slow = 1;
        } else {
            fprintf(stderr, "Usage: %s [-s] [max_number]\n", argv[0]);
            exit(EXIT_FAILURE);
        }
    }
  *max_number = (optind < argc) ? atoi(argv[optind]) : DEFAULT_MAX;
    if (*max_number < 2) {
        fprintf(stderr, "max_number must be 2 or more\n");
        exit(EXIT_FAILURE);
    }
}

/**
 * @brief Empties the result file (given).
 */
static void clear_result_file(void) {
    FILE *file = fopen(RESULT_FILE, "w");

    if (file == NULL || fclose(file) != 0) {
        manage_error_and_exit(RESULT_FILE);
    }
}

int main(int argc, char *argv[]) {
    int max_number;
    int slow;

    if (load_config("logger.conf") != 0) {
        fprintf(stderr, "Cannot load the logger configuration\n");
        return EXIT_FAILURE;
    }
    read_arguments(argc, argv, &max_number, &slow);
    clear_result_file();
    log_info("Starting \"fsieve\" up to %d", max_number);

    int first_fd = create_filter();

    for (int i = 2; i <= max_number; i++) {
        write_number(first_fd, i);
        if (slow)
            slow_down();
    }

    close(first_fd);
    wait(NULL);

    log_info("Exiting \"fsieve\"");
    printf("Prime numbers up to %d are in %s\n", max_number, RESULT_FILE);
    return EXIT_SUCCESS;
}
