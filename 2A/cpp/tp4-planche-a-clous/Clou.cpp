#include <cstdlib>
#include "Clou.h"

Clou::Clou(Obstacle* gauche, Obstacle* droite) : gauche(gauche), droite(droite), respGauche(false), respDroite(false){
    if(gauche->estOrphelin()){
        respGauche = true;
        gauche->adopter();
    }
    if(droite->estOrphelin()){
        respDroite = true;
        droite->adopter();
    }
}

Clou::~Clou(){
    if(respGauche)
        delete gauche;
    if(respDroite)
        delete droite;
}

void Clou::recoitPalet(){
    if(rand()%2 == 0)
        gauche->recoitPalet();
    else
        droite->recoitPalet();
}
