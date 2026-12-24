#include <iostream>
#include <cmath>
#include "Planche.h"

Planche::Planche(int n) : n(n){
    terminal = new Compteur();
    compteurs = new Compteur*[n];
    for(int i = 0; i < n; i++)
        compteurs[i] = new Compteur(terminal);

    Obstacle** rang = new Obstacle*[n];
    for(int i = 0; i < n; i++)
        rang[i] = compteurs[i];
    int nb = n;
    for(int k = 1; k < n; k++){
        Obstacle** nouveau = new Obstacle*[nb-1];
        for(int i = 0; i < nb-1; i++)
            nouveau[i] = new Clou(rang[i], rang[i+1]);
        delete[] rang;
        rang = nouveau;
        nb--;
    }
    lanceur = new Lanceur(rang[0]);
    delete[] rang;
}

Planche::~Planche(){
    delete lanceur;
    delete[] compteurs;
}

void Planche::simuler(int nbPalets){
    for(int i = 0; i < n; i++)
        compteurs[i]->raz();
    terminal->raz();
    for(int i = 0; i < nbPalets; i++)
        lanceur->lancer();
    double c0 = compteurs[0]->getValeur();
    for(int i = 0; i < n; i++)
        std::cout << std::round(compteurs[i]->getValeur()/c0) << " ";
    std::cout << std::endl;
}
