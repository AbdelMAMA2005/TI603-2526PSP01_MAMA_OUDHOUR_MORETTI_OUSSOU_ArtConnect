<<<<<<< HEAD
## Membres du groupe
- Abir Oudhour 
- Moretti Paul
- OUSSOU Fémi
- MAMA Abdel

# ArtConnect Pro - Plateforme locale pour communautés artistiques

## Vue d'ensemble
ArtConnect Pro est une application JavaFX de gestion pour les communautés artistiques locales. Elle permet de gérer :
- les artistes
- les œuvres
- les expositions
- les galeries
- les ateliers
- les membres de la communauté

Ce projet est un squelette pédagogique conçu pour pratiquer :
1. **Architecture en couches** : présentation, service, DAO et modèle.
2. **Persistance de données** : implémentation JDBC pour une base MySQL.
3. **Interface JavaFX** : utilisation de FXML, TableView et contrôleurs.


## Structure du projet
- `com.project.artconnect.MainApp` : point d'entrée de l'application.
- `com.project.artconnect.model` : entités métier (POJOs).
- `com.project.artconnect.dao` : interfaces DAO.
- `com.project.artconnect.persistence` : implémentations JDBC.
- `com.project.artconnect.service` : logique métier.
- `com.project.artconnect.ui` : contrôleurs JavaFX et vues FXML.
- `com.project.artconnect.util` : utilitaires (`ConnectionManager`, `ServiceProvider`, etc.).

## Installation et exécution
Prérequis : Java 17+ et Maven.

```bash
mvn clean javafx:run
```

L'application fonctionne immédiatement avec les services en mémoire (`InMemoryArtistService`, etc.) présents dans `com.project.artconnect.service.impl`. Cela permet de tester l'interface sans configurer la base de données.

## Passage à la persistance MySQL
Pour utiliser MySQL au lieu des services en mémoire :
1. Créez la base MySQL et les tables nécessaires.
2. Implémentez les DAO JDBC dans `com.project.artconnect.persistence`.
3. Mettez à jour `ServiceProvider` pour utiliser les DAO JDBC.

## Principes de conception
ArtConnect Pro privilégie un design orienté objet :
- **Pas d'ID explicite** dans les modèles (`Artist`, `Artwork`, etc.).
- **Références directes** entre objets au lieu d'ID numériques.
- **Liens bidirectionnels** pour certaines relations métiers.
- **Pas de tables de jointure explicites** dans le modèle Java.

## Tâches principales
1. Implémenter les DAO JDBC et reconstruire le graphe d'objets à partir des tables relationnelles.
2. Mapper les clés primaires SQL aux objets Java lors du chargement et de la sauvegarde.
3. Assurer le lien entre `Artwork` et `Artist`, `Exhibition` et `Artwork`, etc.
4. Préparer la base de données MySQL et les contraintes de clés étrangères.
5. Activer les DAO JDBC dans `ServiceProvider`.

## Test et validation
1. Lancer l'application et vérifier les 7 onglets.
2. Vérifier la recherche d'artistes par nom et le filtre par discipline.
3. Consulter l'onglet "Discover" pour les contenus dynamiques.
4. Après implémentation JDBC, vérifier la récupération des données depuis MySQL.

## À propos du dépôt GitHub
- Le code source se trouve dans `src/main/java` et les ressources JavaFX dans `src/main/resources`.
- L'utilisation de Maven facilite la compilation, l'exécution et l'intégration continue.
=======
# TI603-2526PSP01_MAMA_OUDHOUR_MORETTI_OUSSOU_ArtConnect
Dans ce projet, nous assurerons la communication entre une base de données et une application Java.
>>>>>>> d50c7ef0cbcaf300b80c3a1f0d1ad8912e25f85a
