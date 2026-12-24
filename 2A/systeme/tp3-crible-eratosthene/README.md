# TP - Criblage par processus filtrants (tubes)

```bash
make                  # compile simple et fsieve dans bin/
./bin/simple          # un parent envoie des nombres à son enfant par un tube
./bin/fsieve 100      # nombres premiers jusqu'à 100 -> prime_numbers.txt
./bin/fsieve -s 100   # lent : 100 ms entre deux nombres (observer la chaîne)
make clean            # supprime obj/, bin/ et prime_numbers.txt
make deliver          # fin de séance : <identifiant>_pipeline_sieve.tar.gz, à rendre sur Moodle
```

Répondez aux questions dans `REPONSES.md` : ce fichier est rendu avec votre code.

Les niveaux de messages du journal se règlent dans `logger.conf`.

Afficheur de processus fourni, compilé pour chaque système (dossier
`programs/` : Linux x86-64, Linux ARM64, macOS) ; `make` le copie dans `bin/` :

```bash
./bin/proctree fsieve      # dans un second terminal : arbre des processus en direct
```

Sous macOS, si le système refuse de lancer un programme fourni :
`xattr -d com.apple.quarantine programs/macos/*`.

L'afficheur `proctree` (interface en mode texte) a été co-écrit par Alain Lebret
et Claude (Anthropic) en 2026 ; `./bin/proctree --help` affiche son mode d'emploi.
