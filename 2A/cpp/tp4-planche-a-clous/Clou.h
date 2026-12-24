#ifndef __CLOU__
#define __CLOU__

#include "Obstacle.h"

class Clou : public Obstacle{
private:
    Obstacle* gauche;
    Obstacle* droite;
    bool respGauche;
    bool respDroite;
public:
    Clou(Obstacle* gauche, Obstacle* droite);
    virtual ~Clou();
    virtual void recoitPalet();
};

#endif
