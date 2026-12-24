#include <cstdlib>
#include <ctime>
#include "Planche.h"

int main()
{
    srand(time(nullptr));
    for(int n = 1; n <= 6; n++){
        Planche p(n);
        p.simuler(1000000);
    }
}
