#include "Lanceur.h"

Lanceur::Lanceur(Obstacle* cible) : cible(cible), responsable(false){
    if(cible && cible->estOrphelin()){
        responsable = true;
        cible->adopter();
    }
}

Lanceur::~Lanceur(){
    if(responsable)
        delete cible;
}

void Lanceur::lancer(){
    if(cible)
        cible->recoitPalet();
}
