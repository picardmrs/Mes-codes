# TP - Produit matriciel multithreadé

```bash
make                                # compile bin/matrix_product ; copie bin/speedup
./bin/matrix_product 8 4            # petites matrices : résultat affiché
./bin/matrix_product 2000 4         # taille 2000, 4 threads (à observer dans htop)
getconf _NPROCESSORS_ONLN           # nombre de coeurs de la machine
make clean                          # supprime obj/, bin/ et times.txt
make deliver      # fin de séance : <identifiant>_matrix_product.tar.gz, à rendre sur Moodle
```

Répondez aux questions dans `REPONSES.md` : ce fichier est rendu avec votre code.

Temps en fonction du nombre de threads, suivi en direct :

```bash
./bin/speedup times.txt             # second terminal (q : quitter ; --demo : démonstration)
for t in 1 2 4 8 16 32; do ./bin/matrix_product 1200 $t | grep RESULT; done > times.txt
gnuplot resources/speedup.gp        # tracé final, facultatif
```

Sous macOS, si le système refuse de lancer un programme fourni :
`xattr -d com.apple.quarantine programs/macos/*`.

Le traceur `speedup` (interface en mode texte) a été co-écrit par Alain Lebret et
Claude (Anthropic) en 2026 ; `./bin/speedup --help` affiche son mode d'emploi.
