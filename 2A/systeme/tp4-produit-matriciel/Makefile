# Compiler
CC = gcc

# Compiler and linker flags (-O2: we measure performance)
CPPFLAGS = -Iinclude
CFLAGS   = -Wall -Wextra -pedantic -std=c11 -O2 -pthread
# POSIX interfaces only (as in the lectures)
CPPFLAGS += -D_POSIX_C_SOURCE=200809L
LDFLAGS  = -pthread

# Directories
SRC_DIR = src
BIN_DIR = bin
OBJ_DIR = obj

OBJ = $(OBJ_DIR)/main.o $(OBJ_DIR)/matrix.o $(OBJ_DIR)/matrix_product.o \
      $(OBJ_DIR)/logger.o

.PHONY: all clean given deliver

all: given matrix_product

matrix_product: $(OBJ)
	@test -d "$(BIN_DIR)" || mkdir -p "$(BIN_DIR)"
	$(CC) $(LDFLAGS) -o $(BIN_DIR)/$@ $^

$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c include/matrix.h include/logger.h
	@test -d "$(dir $@)" || mkdir -p "$(dir $@)"
	$(CC) $(CPPFLAGS) $(CFLAGS) -c $< -o $@

# Live plot of the measures (given, a binary for your system): "make" copies
# it into bin/; then "./bin/speedup times.txt" in a second terminal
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
	@cmp -s $(GIVEN_DIR)/speedup $(BIN_DIR)/speedup || { rm -f $(BIN_DIR)/speedup; cp $(GIVEN_DIR)/speedup $(BIN_DIR)/speedup; }

# End of the session: <login>_matrix_product.tar.gz, to upload on Moodle
ARCHIVE = $(shell id -un)_matrix_product.tar.gz

deliver:
	COPYFILE_DISABLE=1 tar czf $(ARCHIVE) Makefile src include REPONSES.md
	@echo "Archive à téléverser sur Moodle : $(ARCHIVE)"

clean:
	rm -f times.txt
	rm -rf $(OBJ_DIR)
	rm -rf $(BIN_DIR)
