#ifndef __COMPTEUR__
#define __COMPTEUR__

#include "Obstacle.h"

class Compteur : public Obstacle{
private:
    Obstacle* suivant;
    bool responsable;
    int valeur;
public:
    Compteur(Obstacle* suivant = nullptr);
    virtual ~Compteur();
    virtual void recoitPalet();
    int getValeur() const { return valeur; }
    void raz() { valeur = 0; }
};

#endif
