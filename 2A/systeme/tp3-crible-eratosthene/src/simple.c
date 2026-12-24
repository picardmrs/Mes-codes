/*
 * Unix System Programming Practical Work / TP de programmation système Unix
 * Copyright (C) 1995-2026 Alain Lebret (alain.lebret@ensicaen.fr)
 */

/**
 * @file simple.c
 * @brief "simple": a parent sends numbers to its child through a pipe. The
 * child reads them until the end of file (EOF).
 */

#include <stdio.h>     /* printf(), perror() */
#include <stdlib.h>    /* exit(), EXIT_SUCCESS, EXIT_FAILURE */
#include <sys/types.h> /* pid_t */
#include <sys/wait.h>  /* wait() */
#include <unistd.h>    /* pipe(), fork(), read(), write(), close(), sleep() */

#include "logger.h"

#define READ_END 0  /* fd[0]: we read from the pipe */
#define WRITE_END 1 /* fd[1]: we write into the pipe */

/**
 * @brief Prints an error message with the system error, then exits.
 *
 * @param msg The error message.
 */
static void manage_error_and_exit(const char *msg) {
    perror(msg);
    log_error("%s", msg);
    exit(EXIT_FAILURE);
}

/**
 * @brief Code of the child: prints the numbers read from the pipe.
 *
 * read() returns 0 (EOF) when all the write ends are closed and the pipe is
 * empty: this ends the loop.
 *
 * @param fd The two ends of the pipe.
 */
static void manage_child(int fd[]) {
    int number;
    ssize_t n;

    close(fd[WRITE_END]); /* the child only reads */

    while ((n = read(fd[READ_END], &number, sizeof(number))) > 0) {
        printf("Child: I have received %d\n", number);
    }
    if (n == -1) {
        manage_error_and_exit("read");
    }

    printf("Child: end of file, I stop\n");
    close(fd[READ_END]);
    exit(EXIT_SUCCESS);
}

/**
 * @brief Code of the parent: sends 0 to 9, one number each second.
 *
 * @param fd The two ends of the pipe.
 */
static void manage_parent(int fd[]) {
    int number;

    close(fd[READ_END]); /* the parent only writes */

    for (number = 0; number < 10; number++) {
        if (write(fd[WRITE_END], &number, sizeof(number)) == -1) {
            manage_error_and_exit("write");
        }
        sleep(1);
    }

    close(fd[WRITE_END]); /* the child will get EOF */
    wait(NULL);
}

int main(void) {
    int fd[2];
    pid_t pid;

    if (load_config("logger.conf") != 0) {
        fprintf(stderr, "Cannot load the logger configuration\n");
        return EXIT_FAILURE;
    }
    log_info("Starting \"simple\"");

    if (pipe(fd) == -1) {
        manage_error_and_exit("pipe");
    }

    pid = fork();
    if (pid == -1) {
        manage_error_and_exit("fork");
    }
    if (pid == 0) {
        manage_child(fd);
    }
    manage_parent(fd);

    log_info("Exiting \"simple\"");
    return EXIT_SUCCESS;
}
