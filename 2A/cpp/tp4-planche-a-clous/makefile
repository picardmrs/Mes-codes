CXX      = g++
CXXFLAGS = -W -Wall -std=c++20 -O2

EXEC = main
SRC  = Compteur.cpp Clou.cpp Lanceur.cpp Planche.cpp main.cpp
OBJ  = $(SRC:.cpp=.o)

all: $(EXEC)

$(EXEC): $(OBJ)
	$(CXX) -o $@ $^

%.o: %.cpp *.h
	$(CXX) $(CXXFLAGS) -c -o $@ $<

clean:
	rm -f *.o *.bak *~

mrproper: clean
	rm -f $(EXEC)

.PHONY: all clean mrproper
