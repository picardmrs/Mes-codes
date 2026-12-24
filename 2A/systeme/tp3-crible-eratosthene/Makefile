# Compiler
CC = gcc

# Compiler and linker flags
CPPFLAGS = -Iinclude
CFLAGS   = -Wall -Wextra -pedantic -std=c11 -g
# POSIX interfaces only (as in the lectures)
CPPFLAGS += -D_POSIX_C_SOURCE=200809L

# Directories
SRC_DIR = src
BIN_DIR = bin
OBJ_DIR = obj

# Targets
TARGETS = simple fsieve

SIMPLE_OBJ = $(OBJ_DIR)/simple.o $(OBJ_DIR)/logger.o
FSIEVE_OBJ = $(OBJ_DIR)/main.o $(OBJ_DIR)/fsieve.o $(OBJ_DIR)/logger.o

.PHONY: all clean given deliver

all: given $(TARGETS)

simple: $(SIMPLE_OBJ)
	@test -d "$(BIN_DIR)" || mkdir -p "$(BIN_DIR)"
	$(CC) -o $(BIN_DIR)/$@ $^

fsieve: $(FSIEVE_OBJ)
	@test -d "$(BIN_DIR)" || mkdir -p "$(BIN_DIR)"
	$(CC) -o $(BIN_DIR)/$@ $^

# Each object is rebuilt when one of its headers changes
$(OBJ_DIR)/main.o $(OBJ_DIR)/fsieve.o: include/fsieve.h include/logger.h
$(OBJ_DIR)/simple.o $(OBJ_DIR)/logger.o: include/logger.h

$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c
	@test -d "$(dir $@)" || mkdir -p "$(dir $@)"
	$(CC) $(CPPFLAGS) $(CFLAGS) -c $< -o $@

# Process viewer "proctree" (given, a binary for your system): "make" copies
# it into bin/; then, in a second terminal, "./bin/proctree NAME"
ifeq ($(shell uname -s), Darwin)
    GIVEN_DIR = programs/macos
else ifneq ($(filter aarch64 arm64,$(shell uname -m)),)
    GIVEN_DIR = programs/linux-aarch64
else
    GIVEN_DIR = programs/linux-x86_64
endif

given:
	@test -d "$(BIN_DIR)" || mkdir -p "$(BIN_DIR)"
	@# Copied only if missing or different: the program may be running
	@cmp -s $(GIVEN_DIR)/proctree $(BIN_DIR)/proctree || { rm -f $(BIN_DIR)/proctree; cp $(GIVEN_DIR)/proctree $(BIN_DIR)/proctree; }

# End of the session: <login>_pipeline_sieve.tar.gz, to upload on Moodle
ARCHIVE = $(shell id -un)_pipeline_sieve.tar.gz

deliver:
	COPYFILE_DISABLE=1 tar czf $(ARCHIVE) Makefile src include REPONSES.md
	@echo "Archive à téléverser sur Moodle : $(ARCHIVE)"

clean:
	rm -f prime_numbers.txt
	rm -rf $(OBJ_DIR)
	rm -rf $(BIN_DIR)
