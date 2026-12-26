# MASI_advanced

## Lancement avec Docker Compose

Copier le fichier d'exemple puis remplacer son mot de passe fictif par un mot de passe local :

```powershell
Copy-Item .env.example .env
```

Démarrer les services et suivre leur état :

```powershell
docker compose up --build -d
docker compose ps
docker compose logs -f backend
```

L'application est disponible sur `http://localhost:8089`. PostgreSQL reste uniquement sur le réseau Docker et n'est pas publié sur l'hôte. La base utilise un volume nommé persistant.

Arrêter les conteneurs sans supprimer le volume :

```powershell
docker compose down
```

Ne pas ajouter `-v` à cette commande si les données PostgreSQL doivent être conservées.

## Lancement local

Par défaut, l'application utilise `jdbc:postgresql://localhost:5432/gestion_stages` et l'utilisateur `postgres`. Définir `DB_PASSWORD` dans l'environnement avant de lancer l'application. Les variables `DB_URL` et `DB_USERNAME` permettent de remplacer ces valeurs.