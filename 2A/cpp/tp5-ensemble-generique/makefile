CXX      = g++
CXXFLAGS = -W -Wall -std=c++20 -O2

EXEC = set_test

all: $(EXEC)

$(EXEC): set_test.cpp Set.h
	$(CXX) $(CXXFLAGS) -o $@ set_test.cpp

clean:
	rm -f *.o *.bak *~

mrproper: clean
	rm -f $(EXEC)

.PHONY: all clean mrproper
