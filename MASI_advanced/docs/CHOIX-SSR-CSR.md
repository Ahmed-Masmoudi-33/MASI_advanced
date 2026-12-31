# Choix du mode de rendu par page — architecture hybride

Le projet utilise Spring MVC + Thymeleaf pour les pages SSR et React + Fetch API pour les pages CSR. Il conserve une interface unique, une session Spring Security et un backend REST commun. Le mode est déclaré explicitement lors de l'appel au layout Thymeleaf : SSR, CSR ou HYBRID.

**Règle de conception** : le serveur produit le contenu des pages de consultation, particulièrement les données déjà agrégées ou associées à l'utilisateur connecté. Les pages dont les actions et les données changent fréquemment délèguent le rendu des données à React. Le mode hybride est retenu lorsque les deux besoins coexistent sur une même page.

| Route | Mode | Contenu et justification |
|---|---|---|
| /login | SSR | Formulaire de connexion HTML, CSRF et authentification Spring Security ; aucun état d'interface complexe ni dépendance React. |
| /admin | SSR | Vue initiale des indicateurs calculés par le service de statistiques ; les valeurs sont présentes dans la réponse HTML, sans second aller-retour REST. |
| /admin/statistiques | SSR | Statistiques agrégées et tableau de synthèse principalement consultatifs ; la page affiche un instantané cohérent lors de son ouverture. |
| /enseignant | SSR | Consultation des stages affectés, filtrés par l'identité de l'enseignant côté serveur ; pas de mutation dans cet écran. |
| /admin/etudiants | CSR React | Liste et formulaire de création/modification/suppression, mises à jour fréquentes ; React actualise les lignes après chaque mutation. |
| /admin/enseignants | CSR React | Même cycle CRUD, sans rechargement complet du document. |
| /admin/entreprises | CSR React | Gestion interactive des entreprises et retours de validation de l'API. |
| /admin/stages | CSR React | CRUD, références et affectations interdépendantes ; React synchronise sélecteurs, formulaires et tableau. |
| /enseignant/reunions | CSR React | Création et suppression de réunions ; le tableau est actualisé après chaque requête REST réussie. |
| /enseignant/observations | CSR React | Ajout de recommandations, affichage immédiat des données actualisées. |
| /enseignant/avancements | CSR React | Validation des avancements et livrables, changement de statut et retrait dynamique des boutons après validation. |
| /etudiant (avec stage) | HYBRID | Identité et résumé du stage choisi et autorisé rendus par Thymeleaf ; déclarations, dépôts et listes interactives rendus par React, filtrés par stage. |
| /etudiant (sans stage) | SSR | Message de consultation : aucun stage à suivre, donc aucun point de montage React et aucun chargement du bundle. |

## Pourquoi cette séparation ?

- Les pages SSR contiennent le contenu métier dans la réponse HTML et ne chargent pas le bundle React. Cela évite son transfert et son exécution lorsque l'interactivité de rendu n'est pas nécessaire.
- Les pages CSR reçoivent une coquille HTML et un point de montage. React récupère les DTO JSON, gère l'état des formulaires et met à jour le tableau sans navigation complète.
- L'espace étudiant nécessite à la fois une information de contexte fiable préparée par le serveur et des actions répétées : il justifie un mode hybride.
- Le rendu CSR ne remplace pas les contrôles de sécurité côté serveur. Les contrôleurs REST appliquent les mêmes droits, la session et le CSRF sont communs à l'application.
- L'application étant privée, le référencement n'est pas un objectif du choix SSR. La justification principale est l'adéquation entre le besoin de chaque page et la complexité du rendu.

## Vérification concrète

L'attribut technique data-render-mode du body (visible dans DevTools, sans changer le design) indique le mode effectivement choisi.

1. Se connecter et ouvrir /admin/statistiques : dans Network > Document, les valeurs calculées figurent déjà dans le HTML. Aucune requête au bundle /js/react-app.js n'est déclenchée par la page.
2. Ouvrir /admin/etudiants : le document contient data-render-mode="CSR" et data-react-page="etudiants". Le bundle React est chargé, puis GET /api/etudiants retourne du JSON. Les lignes sont ensuite présentes dans l'inspecteur du DOM.
3. Ajouter/modifier un étudiant : POST/PUT puis GET de relecture ; aucun nouveau document HTML. Le tableau est mis à jour.
4. Ouvrir /etudiant avec un stage : le document contient data-render-mode="HYBRID", l'identité et le résumé SSR, ainsi qu'un montage React. Sans stage, il contient data-render-mode="SSR" et ne demande pas React.
5. Vérifier que la même feuille CSS app.css et les mêmes routes sont utilisées dans tous les cas.

## Impact de la modification

Uniquement la sélection explicite du mode dans les vues Thymeleaf et le chargement conditionnel du bundle ; aucune nouvelle fonctionnalité métier, aucun changement d'API, de schéma de base, de service Java, de CSS ou de conteneurs.
