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
 * @file logger.c
 * @brief Provides logging functionality with different log levels.
 *
 * Each message is written out at once (fflush), so no log line stays in a
 * stdio buffer when the process calls fork() or exec().
 */

#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include <stdarg.h>
#include <time.h>
#include <errno.h>
#include "logger.h"

/* ANSI terminal color codes */
#define RED "\033[31m"
#define CYN "\033[36m"
#define YEL "\033[33m"
#define RESET "\033[0m"

/* Global flags for log levels */
static int log_error_enabled = 1;    /* Default to enabled */
static int log_info_enabled = 0;
static int log_warning_enabled = 1;  /* Default to enabled */
static int log_debug_enabled = 0;
static FILE *log_fp = NULL;

/**
 * @brief Formats and outputs a log message.
 *
 * @param output Stream used for the console (stdout or stderr).
 * @param color ANSI color code, or "" for none.
 * @param tag Log level tag (Error, Info, Warning, Debug).
 * @param message Format string for the message.
 * @param args Variable argument list.
 */
static void log_format(FILE *output, const char *color, const char *tag,
                       const char *message, va_list args) {
    time_t now;
    struct tm timeinfo;
    char time_buffer[26];
    va_list args_copy;

    now = time(NULL);
    if (now == (time_t)-1 || localtime_r(&now, &timeinfo) == NULL
        || strftime(time_buffer, sizeof(time_buffer), "%Y-%m-%d %H:%M:%S",
                    &timeinfo) == 0) {
        strcpy(time_buffer, "(unknown time)");
    }

    /* We can read a va_list only once, so we keep a copy for the log file */
    va_copy(args_copy, args);

    /* Output to console */
    fprintf(output, "%s%s [%s] ", color, time_buffer, tag);
    vfprintf(output, message, args);
    fprintf(output, "%s\n", color[0] != '\0' ? RESET : "");
    fflush(output);

    /* Output to log file if initialized */
    if (log_fp != NULL) {
        fprintf(log_fp, "%s [%s] ", time_buffer, tag);
        vfprintf(log_fp, message, args_copy);
        fprintf(log_fp, "\n");
        if (fflush(log_fp) != 0) {
            fprintf(stderr, "Failed to flush log file: %s\n", strerror(errno));
        }
    }
    va_end(args_copy);
}

int load_config(const char *filename) {
    FILE *file;
    char line[256];

    if (filename == NULL) {
        fprintf(stderr, "Invalid configuration filename\n");
        return -1;
    }

    file = fopen(filename, "r");
    if (file == NULL) {
        fprintf(stderr, "Failed to open the config file %s: %s\n",
                filename, strerror(errno));
        return -1;
    }

    while (fgets(line, sizeof(line), file) != NULL) {
        if (strstr(line, "ERROR = ON")) {
            log_error_enabled = 1;
        } else if (strstr(line, "ERROR = OFF")) {
            log_error_enabled = 0;
        } else if (strstr(line, "INFO = ON")) {
            log_info_enabled = 1;
        } else if (strstr(line, "INFO = OFF")) {
            log_info_enabled = 0;
        } else if (strstr(line, "WARNING = ON")) {
            log_warning_enabled = 1;
        } else if (strstr(line, "WARNING = OFF")) {
            log_warning_enabled = 0;
        } else if (strstr(line, "DEBUG = ON")) {
            log_debug_enabled = 1;
        } else if (strstr(line, "DEBUG = OFF")) {
            log_debug_enabled = 0;
        }
    }

    if (fclose(file) != 0) {
        fprintf(stderr, "Failed to close the config file: %s\n", strerror(errno));
    }

    return 0;
}

void log_init(const char *log_file) {
    if (log_file == NULL) {
        fprintf(stderr, "Invalid log file path\n");
        return;
    }

    log_fp = fopen(log_file, "a");
    if (log_fp == NULL) {
        fprintf(stderr, "Failed to open the log file: %s\n", strerror(errno));
    }
}

void log_close(void) {
    if (log_fp != NULL) {
        if (fclose(log_fp) != 0) {
            fprintf(stderr, "Failed to close log file: %s\n", strerror(errno));
        }
        log_fp = NULL;
    }
}

void log_error(const char *message, ...) {
    va_list args;

    if (log_error_enabled && message != NULL) {
        va_start(args, message);
        log_format(stderr, RED, "Error", message, args);
        va_end(args);
    }
}

void log_info(const char *message, ...) {
    va_list args;

    if (log_info_enabled && message != NULL) {
        va_start(args, message);
        log_format(stdout, "", "Info", message, args);
        va_end(args);
    }
}

void log_warning(const char *message, ...) {
    va_list args;

    if (log_warning_enabled && message != NULL) {
        va_start(args, message);
        log_format(stdout, YEL, "Warning", message, args);
        va_end(args);
    }
}

void log_debug(const char *message, ...) {
    va_list args;

    if (log_debug_enabled && message != NULL) {
        va_start(args, message);
        log_format(stdout, CYN, "Debug", message, args);
        va_end(args);
    }
}

void log_system_error(const char *message) {
    int saved_errno = errno;   /* fprintf() may modify errno */

    if (message != NULL) {
        log_error("%s: %s", message, strerror(saved_errno));
    }
}
