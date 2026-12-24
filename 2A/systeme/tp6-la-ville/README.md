# TP - La ville : synchronisation

```bash
make                  # compile vos programmes ; copie dans bin/ le maire
                      # et l'afficheur fournis pour votre système
./bin/viewer          # terminal 1 (agrandi : au moins 116 x 31)
./bin/city            # terminal 2 : le maire (Entrée : ouvrir les portes)
./spawn.sh 30         # terminal 3 : 30 citoyens (Ctrl-C : ils partent)
./bin/viewer --demo   # ce qui est attendu (80 s, ville simulée ; partie E : TP FISE)
make clean
make deliver      # fin de séance : <identifiant>_city_master.tar.gz, à rendre sur Moodle
```

Répondez aux questions dans `REPONSES.md` : ce fichier est rendu avec votre code.

Les programmes fournis (dossier `programs/`) sont compilés pour Linux x86-64,
Linux ARM64 et macOS (tous les Mac). Sous macOS, si le système refuse de les
lancer : `xattr -d com.apple.quarantine programs/macos/*`.

Options utiles : `./bin/city -c 2` (petites capacités), `./spawn.sh 30 -u`
(sans sémaphores de case), `./bin/city -c 1` et `./spawn.sh 30 -d -f`
(interblocage). Les niveaux du journal se règlent dans `logger.conf`.

L'afficheur `viewer` (interface en mode texte) a été co-écrit par Alain Lebret
et Claude (Anthropic) en 2026 ; `./bin/viewer --help` affiche son mode d'emploi.
