## Membres du groupe
- Abir Oudhour
- Moretti Paul
- OUSSOU Fémi
- MAMA Abdel

# ArtConnect Pro

ArtConnect Pro est une application JavaFX de gestion pour les communautés artistiques locales. Elle permet de gérer :
- artistes
- œuvres
- expositions
- galeries
- ateliers
- membres de la communauté

## Fonctionnalités
- Interface JavaFX moderne avec onglets et tables.
- Backend JDBC MySQL pour persistance des données.
- Gestion des relations : `User` → `Artist`, `Artist` → `Artwork`, `Artwork` → `Exhibition`.
- Validation métier côté UI et base de données.
- Filtres et recherche pour naviguer rapidement dans les artistes et œuvres.

## Structure du projet
- `src/main/java/com/project/artconnect/MainApp.java` : point d'entrée.
- `src/main/java/com/project/artconnect/model` : entités métier.
- `src/main/java/com/project/artconnect/dao` : interfaces DAO.
- `src/main/java/com/project/artconnect/persistence` : implémentations JDBC.
- `src/main/java/com/project/artconnect/service` : services métier.
- `src/main/java/com/project/artconnect/ui` : contrôleurs JavaFX et dialogues.
- `src/main/java/com/project/artconnect/util` : utilitaires et configuration.
- `src/main/resources/com/project/artconnect/ui` : vues FXML et CSS.
- `sql` : scripts de création et d'insertion de données.

## Installation
### Prérequis
- Java 17 ou supérieur
- Maven
- MySQL (pour utiliser le backend JDBC)

### Exécution rapide
```bash
mvn clean javafx:run
```

## Configuration MySQL
1. Créez la base de données :
   - `sql/creationDB.sql`
2. Chargez les données initiales :
   - `sql/insertion.sql`
3. Assurez-vous que votre configuration de connexion est correcte dans `database.properties`.

## Corrections importantes
- Les insertions d'artistes exigent désormais un `User` existant avec le rôle `ARTIST`.
- La création d'œuvre vérifie maintenant qu'un artiste est sélectionné avant l'enregistrement.
- Les erreurs SQL et métiers sont affichées dans l'interface JavaFX, pas seulement dans la console.
- Le fichier CSS affiche les erreurs en rouge et les succès en vert.

## Conseils d'utilisation
- Utilisez des emails valides (`@`) pour les artistes et les communautés.
- Créez d'abord un `User` de rôle `ARTIST` avant d'ajouter un artiste lié.
- Pour ajouter une œuvre, sélectionnez toujours un artiste existant dans la liste.

## Notes
- Le projet est conçu pour être extensible : la couche DAO est séparée de la couche service et de la couche UI.
- Pour basculer entre le mode JDBC et InMemory, éditez `ServiceProvider.java`.

