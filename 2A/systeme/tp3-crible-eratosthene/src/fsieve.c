/**
 * @file fsieve.c
 * @brief Filters of the sieve, and the parent that feeds them.
 */

#include <stdio.h>     /* fopen(), fprintf(), perror() */
#include <stdlib.h>    /* exit() */
#include <sys/types.h> /* pid_t */
#include <sys/wait.h>  /* waitpid() */
#include <time.h>      /* nanosleep() */
#include <unistd.h>    /* pipe(), fork(), read(), write(), close() */

#include "fsieve.h"
#include "logger.h"

void manage_error_and_exit(const char *msg) {
    perror(msg);
    log_error("%s", msg);
    exit(EXIT_FAILURE);
}

int read_number(int fd, int *number) {
    ssize_t n = read(fd, number, sizeof(*number));

    if (n == -1) {
        manage_error_and_exit("read");
    }
    /* An int (4 bytes <= PIPE_BUF) is written in one piece: n is 0 or 4 */
    return n > 0;
}

void write_number(int fd, int number) {
    if (write(fd, &number, sizeof(number)) == -1) {
        manage_error_and_exit("write");
    }
}

void write_prime_number(int prime) {
    FILE *file = fopen(RESULT_FILE, "a");

    if (file == NULL) {
        manage_error_and_exit("fopen");
    }
    fprintf(file, "%d\n", prime);
    if (fclose(file) != 0) {
        manage_error_and_exit("fclose");
    }
}

void slow_down(void) {
    struct timespec delay = {0, 100000000L}; /* 100 ms */

    nanosleep(&delay, NULL);
}

int create_filter(void) {
    int fd[2];
    pid_t pid;

    if (pipe(fd) == -1) {
        manage_error_and_exit("pipe");
    }

    pid = fork();
    if (pid == -1) {
        manage_error_and_exit("fork");
    }

    if (pid == 0) {
        close(fd[WRITE_END]);
        manage_filter(fd[READ_END]);
        exit(EXIT_SUCCESS);
    }

    close(fd[READ_END]);
    return fd[WRITE_END];
}

void manage_filter(int read_fd) {
    int prime;
    int number;
    int next_fd = -1;

    if (!read_number(read_fd, &prime)) {
        close(read_fd);
        return;
    }

    write_prime_number(prime);

    while (read_number(read_fd, &number)) {
        if (number % prime != 0) {
            if (next_fd == -1) {
                next_fd = create_filter();
            }
            write_number(next_fd, number);
        }
    }

    close(read_fd);
    if (next_fd != -1) {
        close(next_fd);
        wait(NULL);
    }
}
