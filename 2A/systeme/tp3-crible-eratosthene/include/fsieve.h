/**
 * @file fsieve.h
 * @brief Sieve of Eratosthenes with a chain of processes linked by pipes:
 * one filter process for each prime number.
 */

#ifndef FSIEVE_H
#define FSIEVE_H

#include <sys/types.h> /* pid_t */

#define READ_END 0  /* fd[0]: we read from the pipe */
#define WRITE_END 1 /* fd[1]: we write into the pipe */

#define RESULT_FILE "prime_numbers.txt"
#define DEFAULT_MAX 100

/**
 * @brief Prints an error message with the system error, then exits.
 *
 * @param msg The error message.
 */
void manage_error_and_exit(const char *msg);

/**
 * @brief Reads one number from a pipe (given).
 *
 * @param fd The read end of the pipe.
 * @param number Where to store the number.
 * @return 1 if a number was read, 0 at the end of file (EOF).
 */
int read_number(int fd, int *number);

/**
 * @brief Writes one number into a pipe (given).
 *
 * @param fd The write end of the pipe.
 * @param number The number to write.
 */
void write_number(int fd, int number);

/**
 * @brief Adds a prime number at the end of the result file (given).
 *
 * @param prime The prime number.
 */
void write_prime_number(int prime);

/**
 * @brief Waits 100 ms, to watch the chain grow (given).
 */
void slow_down(void);

/**
 * @brief Creates a pipe and a new filter process.
 *
 * @return The write end of the pipe to the new filter.
 */
int create_filter(void);

/**
 * @brief Code of a filter: reads its prime number, then forwards the numbers
 * that are not multiples of it to the next filter, created when needed.
 *
 * @param read_fd The read end of the pipe of this filter.
 */
void manage_filter(int read_fd);

#endif /* FSIEVE_H */
