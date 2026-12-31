# Mise à jour MASI — invitations aux réunions

Cette archive contient **la version complète du projet MASI_advanced**, avec
le workflow de réponse aux réunions intégré. Il ne s'agit plus d'un correctif
différentiel.

Le ZIP précédent avait été extrait sans remplacer les 14 fichiers existants.
Cette version inclut donc les sources mises à jour et le bundle React compilé.

## 1. Installation (Windows / PowerShell)

Option recommandée : conserver le dossier `MASI_advanced` existant et son fichier
`.env` local. Depuis son dossier parent (et non depuis `MASI_advanced` lui-même),
utiliser **-Force** pour remplacer les anciens fichiers :

```powershell
# Se placer dans le dossier parent de MASI_advanced
Expand-Archive -LiteralPath "$HOME\Downloads\MASI_advanced_FINAL.zip" -DestinationPath . -Force
cd MASI_advanced
docker compose up -d --build --force-recreate backend
```

Adapter le chemin du ZIP si nécessaire. L'archive contient déjà le dossier
`MASI_advanced/`. Si elle est extraite dans un dossier neuf, récupérer le fichier
`.env` existant depuis l'ancien projet (ou copier `.env.example` vers `.env`
et renseigner les paramètres PostgreSQL). Ne pas écraser ce fichier si votre base
existe déjà. La même configuration et le même nom de projet Compose permettent
de conserver le volume PostgreSQL associé.

Le ZIP n'inclut volontairement pas `.env`, `.git`, `node_modules` ou `target`.
Docker installe les dépendances et compile le frontend/backend.

Ouvrir http://localhost:8089. Se connecter avec le compte étudiant puis
appuyer sur **Ctrl+Home** et **Ctrl+F5**. La section « Invitations aux réunions »
se trouve au-dessus de « Déclarer un avancement ».

Ne pas utiliser `docker compose down -v` : le volume PostgreSQL existant doit
être conservé.

Hibernate (`ddl-auto=update`, configuration existante) ajoute les deux colonnes
de la table `reunions` au démarrage. Les anciennes réunions dont la réponse
est absente sont affichées « En attente de réponse ». Les données existantes
ne sont pas effacées.

Sans Docker, le bundle React est déjà intégré dans `src/main/resources/static/js/react-app.js`.
Avec Java 21 et PostgreSQL configurés comme avant, redémarrer Spring Boot.
Pour recompiler les sources React si besoin :
```powershell
cd frontend
npm ci
npm run build:local
cd ..
.\mvnw.cmd spring-boot:run
```

## 2. Recette fonctionnelle

1. Se connecter comme enseignant encadrant : `/enseignant/reunions`.
2. Sélectionner un stage associé à un étudiant, renseigner la date/heure et
   éventuellement le compte-rendu, puis cliquer **Confirmer et inviter**.
3. Vérifier que le statut est **En attente de réponse**.
4. Se connecter comme l'étudiant de ce stage (autre navigateur ou session) :
   `/etudiant`. Le bloc **Invitations aux réunions** affiche les invitations
   de tous ses stages. Cliquer **Actualiser les invitations** si nécessaire.
5. Cliquer **Accepter** ou **Refuser**. Le statut s'affiche et les boutons
   disparaissent. Créer une deuxième invitation pour tester l'autre réponse.
6. Retourner sur la page enseignant et cliquer **Actualiser les réponses** :
   la réponse et sa date apparaissent dans le tableau.
7. Redémarrer l'application et vérifier que les réponses sont conservées.

Il n'y a pas d'envoi d'e-mail : l'invitation et le résultat sont visibles dans
l'application. Une réponse est définitive pour le créneau. Une modification
de la date ou du stage via l'API réinitialise la réponse à EN_ATTENTE.
Le compte-rendu seul peut être modifié sans effacer la réponse.

## 3. API REST

`PATCH /api/reunions/{id}/reponse`

Exemple, avec session de l'étudiant concerné et jeton CSRF (comme les autres
mutations de l'application) :

```json
{
  "reponse": "ACCEPTEE",
  "dateHeure": "2027-03-10T10:30:00"
}
```

Autre valeur autorisée : `REFUSEE`. La date doit correspondre au créneau
renvoyé par le GET, afin de refuser une réponse à un ancien créneau.
Le serveur dérive l'identité de la session, jamais du corps de la requête.
Un autre étudiant, un enseignant ou un administrateur ne peut répondre à
la place de l'étudiant. Une décision identique réessayée reste idempotente ;
une modification de décision ou un créneau obsolète produit HTTP 409.

La réponse et les GET existants renvoient, en plus des champs antérieurs :
`sujetStage`, `reponseEtudiant` (EN_ATTENTE, ACCEPTEE, REFUSEE) et
`dateReponseEtudiant` (null avant la réponse).

## 4. Vérifications

```powershell
.\mvnw.cmd test
cd frontend
npm ci
npm test
```

Les tests React utilisent le vrai bundle ReactDOM avec une API simulée.
Les tests Java couvrent le contrat REST, les permissions, le changement
de créneau et la persistance JPA en H2. Un test d'intégration supplémentaire
vérifie le parcours enseignant–étudiant à travers les filtres de sécurité,
les contrôleurs réels et la base de test, ainsi que le bundle réellement servi. La recette Docker/PostgreSQL sur
votre base existante reste à effectuer.

**Résultat de validation : 173 tests Java réussis (dont le test d’intégration complet), 18 tests frontend réussis.**
La validation Java a été exécutée en Java 21 (source/cible 21) avec l'agent
Mockito chargé au lancement des tests pour l'environnement de vérification.
Les fichiers de configuration Maven et Docker du projet restent inchangés.
