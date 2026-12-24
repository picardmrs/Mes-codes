#ifndef __PLANCHE__
#define __PLANCHE__

#include "Compteur.h"
#include "Clou.h"
#include "Lanceur.h"

class Planche{
private:
    int n;
    Compteur** compteurs;
    Compteur* terminal;
    Lanceur* lanceur;
public:
    Planche(int n);
    Planche(const Planche&) = delete;
    Planche(Planche&&) = delete;
    Planche& operator=(const Planche&) = delete;
    Planche& operator=(Planche&&) = delete;
    ~Planche();
    void simuler(int nbPalets);
};

#endif
