---
name: seance-de-mise-a-jour
description: Séance de mise à jour de la suite Officine (Tâches, Saison, socle). À utiliser dès que François dit « séance de mise à jour », « séance du week-end », « on fait la mise à jour », ou envoie une liste de points à faire dans un ou plusieurs outils. Commence toujours en mode plan (sauf « séance sans plan »).
---

# Séance de mise à jour

Suivre la procédure du socle : `docs/seance-de-mise-a-jour.md` du dépôt `officious-labs/socle` (dans une séance qui a plusieurs dépôts : `../socle/docs/seance-de-mise-a-jour.md` ; s'il manque, l'ajouter avec `add_repo`, puis le cloner à côté des outils).

## D’abord le plan (décision de François, 04/12/2026)

Chaque séance commence en **mode plan** : `EnterPlanMode` dès la compétence chargée, lecture et tri de la liste, puis le plan soumis par `ExitPlanMode`. François le valide ou le corrige ; ensuite tout s’exécute **sans autre question** jusqu’au bilan (une surprise en cours de route devient une hypothèse, notée au journal et au bilan).

Le plan, court (lisible en deux minutes) :
- la réponse à chaque question de la liste (oui ou non, et pourquoi) ;
- un lot par outil (ou par socle) : points, fichiers, test, numéro de version ;
- les hypothèses en clair, avec « dis-le si… » ;
- ce qui ne sera pas codé et pourquoi (point ambigu → maquettes à choisir ; décision coûteuse → question) ;
- les **agents** prévus, seulement si nécessaire : deux lots dans des dépôts différents, assez gros pour gagner du temps ; modèle selon la difficulté (Haiku mécanique, Sonnet clair et local, Opus ce qui engage la suite) ; consigne « ne livre pas : rends le diff et les captures » ; les livraisons restent à l’orchestrateur, une par une ;
- l’ordre et la vérification.

Exception : François dit « séance sans plan » (il lance et s’en va) → pas de mode plan, coder sans attendre, hypothèses au journal et au bilan.

## L’essentiel, si le fichier du socle est introuvable

1. Dépôts : les outils concernés, `officious-labs/socle`, `officious-labs/officious-labs.github.io` (publication). `pip install playwright==1.63.0` si besoin. `git fetch` et regarder les autres branches : une autre séance a pu publier entre-temps.
2. Lire toute la liste, la trier (clair, question, bogue, format de fichier, socle, Compagnon, coûteux et ambigu), puis le plan ci-dessus.
3. Par outil : une version, un test neuf `tests/test_<version>.py`, des captures à 1 080 px (PC en portrait), 1 280 px et 390 px, `NOUVEAUTES`, journal, feuille de route, `livrer.sh` (tests complets, jamais `SANS_TESTS`, jamais `--force`), puis `git push origin HEAD:main` (outil et `officious-labs.github.io`).
4. Maquettes (quand François ne sait pas encore ce qu’il veut) : une page dans `docs/maquettes/`, l’état actuel en capture, plusieurs propositions au PC et au téléphone, chacune reliée à la charte, des questions numérotées en bas ; publiée comme page privée claude.ai, lien dans le bilan.
5. Finir par un bilan point par point, les hypothèses, quoi essayer. **Le prompt d’une séance suivante seulement quand changer de séance devient pertinent** (contexte trop long, liste qui ne tient pas, autres dépôts à ajouter) ; sinon, pas de prompt : la séance continue dans la même conversation (décision de François, 04/12/2026).
