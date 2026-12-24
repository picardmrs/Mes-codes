#ifndef __LANCEUR__
#define __LANCEUR__

#include "Obstacle.h"

class Lanceur{
private:
    Obstacle* cible;
    bool responsable;
public:
    Lanceur(Obstacle* cible);
    Lanceur(const Lanceur&) = delete;
    Lanceur(Lanceur&&) = delete;
    Lanceur& operator=(const Lanceur&) = delete;
    Lanceur& operator=(Lanceur&&) = delete;
    ~Lanceur();
    void lancer();
};

#endif
