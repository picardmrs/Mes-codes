/**
 * @file main.c
 * @brief "census" (part A): two census takers (child processes) each add 1 to
 * the population of the city 1 000 000 times.
 *
 * Usage: census [-m]   (-m: protect the counter with the named semaphore
 *                       CITY_MUTEX)
 */

#include <stdio.h>     /* printf(), fprintf() */
#include <stdlib.h>    /* exit(), EXIT_SUCCESS */
#include <fcntl.h>     /* O_CREAT */
#include <unistd.h>    /* fork(), getopt() */
#include <semaphore.h> /* sem_open(), sem_wait(), sem_post() */
#include <sys/types.h> /* pid_t */
#include <sys/wait.h>  /* wait() */

#include "logger.h"
#include "city.h"

#define TAKERS 2
#define COUNT  1000000

int main(int argc, char *argv[]) {
    city_t *city;

    load_config("logger.conf");
    city = open_city();
    if (city == NULL) {
        fprintf(stderr, "The city is not running: start ./bin/city first\n");
        return EXIT_FAILURE;
    }



    int use_mutex = 0;
    int option;
    sem_t *mutex = NULL;

    while ((option = getopt(argc, argv, "m")) != -1) {
        if (option == 'm') {
            use_mutex = 1;
        } 
        else {
            fprintf(stderr, "Usage: %s [-m]\n", argv[0]);
            return EXIT_FAILURE;
        }
    }

    if (use_mutex == 1) {
        mutex = sem_open(CITY_MUTEX, O_CREAT, 0600, 1);
        if (mutex == SEM_FAILED) {
            perror("sem_open");
            return EXIT_FAILURE;
        }
    }

    city->population = 0;
    city->census_expected = 2000000; 

    pid_t enfant1 = fork();

    if (enfant1 == -1) {
        perror("fork");
        return EXIT_FAILURE;
    }

    if (enfant1 == 0) {
        for (int i = 0; i < 1000000; i++){
            if (use_mutex == 1) {
                sem_wait(mutex);
            }
            city->population++;
            if (use_mutex == 1) {
                sem_post(mutex);
            }
        }
        exit(EXIT_SUCCESS);
    }

    pid_t enfant2 = fork();

    if (enfant2 == -1) {
        perror("fork");
        return EXIT_FAILURE;
    }

    if (enfant2 == 0) {
        for (int i = 0; i < 1000000; i++){
            if (use_mutex == 1) {
                sem_wait(mutex);
            }
            city->population++;
            if (use_mutex == 1) {
                sem_post(mutex);
            }
        }
        exit(EXIT_SUCCESS);
    }

    wait(NULL);
    wait(NULL);

    printf("Population: %ld (expected %ld)%s\n", city->population,
           city->census_expected, use_mutex ? " [with mutex]" : " [no protection]");

    close_city(city);
    if (use_mutex == 1) {
        sem_close(mutex);
    }           

    return EXIT_SUCCESS;
}
