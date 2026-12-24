#include "Compteur.h"

Compteur::Compteur(Obstacle* suivant) : suivant(suivant), responsable(false), valeur(0){
    if(suivant && suivant->estOrphelin()){
        responsable = true;
        suivant->adopter();
    }
}

Compteur::~Compteur(){
    if(responsable)
        delete suivant;
}

void Compteur::recoitPalet(){
    valeur++;
    if(suivant)
        suivant->recoitPalet();
}
