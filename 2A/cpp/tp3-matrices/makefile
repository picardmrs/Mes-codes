CXX      = g++
CXXFLAGS = -W -Wall -std=c++20 -O2

EXEC = main
SRC  = Matrix.cpp main.cpp
OBJ  = $(SRC:.cpp=.o)

all: $(EXEC) moveTest

$(EXEC): $(OBJ)
	$(CXX) -o $@ $^

moveTest: moveTest.cpp Matrix.cpp Matrix.h
	$(CXX) -W -Wall -std=c++20 -fno-elide-constructors -o $@ moveTest.cpp Matrix.cpp

%.o: %.cpp Matrix.h
	$(CXX) $(CXXFLAGS) -c -o $@ $<

clean:
	rm -f *.o *.bak *~

mrproper: clean
	rm -f $(EXEC) moveTest

.PHONY: all clean mrproper