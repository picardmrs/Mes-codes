# Compiler
CC = gcc

# No -O2: the race of part A must stay visible (the compiler would merge the
# COUNT increments into one addition)
CPPFLAGS = -Iinclude -D_POSIX_C_SOURCE=200809L
CFLAGS   = -Wall -Wextra -pedantic -std=c11 -g -pthread
LDFLAGS  = -pthread
ifeq ($(shell uname -s), Linux)
    LDLIBS = -lrt
endif

# Directories
SRC_DIR = src
BIN_DIR = bin
OBJ_DIR = obj

LIB = $(OBJ_DIR)/lib/city_lib.o $(OBJ_DIR)/lib/logger.o
PROGRAMS = census citizen newsroom

# Given programs (the mayor, the viewer): binaries
# for your system, copied into bin/. They are independent programs that
# communicate with yours through the shared memory and named semaphores.
GIVEN = city viewer
UNAME_S := $(shell uname -s)
UNAME_M := $(shell uname -m)
ifeq ($(UNAME_S), Darwin)
    GIVEN_DIR = programs/macos
else ifneq ($(filter aarch64 arm64,$(UNAME_M)),)
    GIVEN_DIR = programs/linux-aarch64
else
    GIVEN_DIR = programs/linux-x86_64
endif

.PHONY: all clean given deliver

all: given $(PROGRAMS)

given:
	@test -d "$(BIN_DIR)" || mkdir -p "$(BIN_DIR)"
	@# Copied only if missing or different: the program may be running
	@for p in $(GIVEN); do cmp -s $(GIVEN_DIR)/$$p $(BIN_DIR)/$$p || { rm -f $(BIN_DIR)/$$p; cp $(GIVEN_DIR)/$$p $(BIN_DIR)/$$p; }; done

$(PROGRAMS): %: $(OBJ_DIR)/%/main.o $(LIB)
	@test -d "$(BIN_DIR)" || mkdir -p "$(BIN_DIR)"
	$(CC) $(LDFLAGS) -o $(BIN_DIR)/$@ $^ $(LDLIBS)

$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c include/city.h
	@test -d "$(dir $@)" || mkdir -p "$(dir $@)"
	$(CC) $(CPPFLAGS) $(CFLAGS) -c $< -o $@

# End of the session: <login>_city_master.tar.gz, to upload on Moodle
ARCHIVE = $(shell id -un)_city_master.tar.gz

deliver:
	COPYFILE_DISABLE=1 tar czf $(ARCHIVE) Makefile src include REPONSES.md
	@echo "Archive à téléverser sur Moodle : $(ARCHIVE)"

clean:
	rm -rf $(OBJ_DIR)
	rm -rf $(BIN_DIR)
