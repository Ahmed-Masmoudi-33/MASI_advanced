# Vérifications effectuées

Node.js : v24.24.0

Tests DOM + API simulés (9 cas). Résultat :

~~~text
✔ CSR etudiants : CRUD sans reload (20.858958ms)
✔ CSR enseignants : CRUD sans reload (18.61244ms)
✔ CSR entreprises : CRUD + erreur API (4.517685ms)
✔ CSR stages : listes de références, CRUD et affectation (15.689287ms)
✔ CSR réunions : créer et supprimer (13.1003ms)
✔ CSR observations : ajout et échappement par textContent (7.398443ms)
✔ CSR validations enseignant : PATCH + rendu des statuts (9.633986ms)
✔ CSR étudiant : deux dépôts et observations, filtre stageId (12.762208ms)
✔ Rendu : liens non HTTP refusés et liste vide (2.863823ms)
ℹ tests 9
ℹ suites 0
ℹ pass 9
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 453.474555
~~~

Tous les fichiers JavaScript applicatifs et de tests ont été vérifiés avec node --check.

La suite Playwright est fournie mais n’a pas pu être lancée dans cet environnement (exécutable Chromium indisponible). Maven et Docker ne sont pas installés dans cet environnement ; le build Java et la recette réelle restent à exécuter localement.
