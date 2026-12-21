# PetAlert

PetAlert est une application Android développée en Kotlin avec Jetpack Compose. Elle permet de consulter des signalements d'animaux perdus ou trouvés et d'en publier de nouveaux.

## Fonctionnalités

- Consultation des signalements récupérés depuis le serveur.
- Affichage du détail d'un signalement.
- Recherche par type d'animal, localisation ou description.
- Filtrage entre les animaux perdus et trouvés.
- Création d'un signalement avec type, statut, description, localisation et contact.
- Prise de photo avec la caméra du téléphone.
- Récupération de la position GPS et, lorsque disponible, de l'adresse correspondante.
- Envoi de la photo vers le stockage distant et publication du signalement.

## Technologies utilisées

- **Kotlin** : langage de développement.
- **Jetpack Compose et Material 3** : interface utilisateur.
- **ViewModel, StateFlow et Coroutines** : gestion de l'état et des opérations asynchrones.
- **Navigation Compose** : navigation entre les écrans.
- **Retrofit** : appels HTTP vers l'API REST.
- **Kotlin Serialization** : sérialisation des données échangées avec l'API.
- **Supabase** : backend distant.
    - **Supabase REST API (PostgREST)** : lecture et création des signalements dans la table `reports`.
    - **Supabase Storage** : stockage des photos dans le bucket `report-photos`.
    - Les données des signalements sont stockées côté Supabase dans une base PostgreSQL.
- **CameraX** : aperçu et capture de photos avec la caméra arrière.
- **Google Play Services Location** : récupération de la position actuelle, de la dernière position connue ou demande active de localisation.
- **Android Geocoder** : conversion des coordonnées en adresse lorsque le service est disponible.
- **Coil** : chargement des images dans l'interface.
- **JUnit 4, MockK et kotlinx-coroutines-test** : tests unitaires.
- **JaCoCo** : mesure de la couverture du code.
- **Git** : gestion des versions du projet.

## Architecture

Le projet est organisé en couches et utilise le modèle MVVM.

- `presentation` : écrans Compose, ViewModels et états d'interface (`UiState`).
- `domain` : modèles métier, interfaces des repositories et UseCases.
- `data` : communication avec les services distants, DTO et implémentations des repositories.
- `sensors` : gestion de la caméra et de la géolocalisation.

Les ViewModels exposent les états des écrans avec `StateFlow`. Les UseCases centralisent les opérations métier et les repositories assurent l'accès aux données.

## API et stockage

L'application communique avec Supabase au moyen de requêtes HTTP définies avec Retrofit.

Les opérations implémentées comprennent :
- la récupération de la liste des signalements ;
- la récupération d'un signalement par son identifiant ;
- la création d'un signalement ;
- l'envoi d'une photo dans le bucket Supabase Storage.

Les paramètres `SUPABASE_URL` et `SUPABASE_ANON_KEY` sont lus depuis le fichier local `local.properties`, 
puis exposés à l'application via `BuildConfig`. Ces valeurs sont des valeurs locales dans le local.properties.

## Tests et couverture

Les tests unitaires utilisent JUnit, MockK et `kotlinx-coroutines-test`. Ils portent notamment sur les ViewModels et les UseCases : chargement des signalements, états vide et erreur, recherche, filtres, validation du formulaire et publication.


Pour lancer les tests :

```bash
./gradlew testDebugUnitTest
```


**Résultats détaillés :** 
![tests.png](../../Pictures/Screenshots/tests.png)

## Installation et lancement

### Prérequis

- Android Studio.
- Un JDK compatible avec la configuration Gradle du projet.
- Un téléphone Android ou un émulateur.
- Un projet Supabase configuré.

### Récupérer le projet

```bash
git clone https://github.com/kenzahatem/petalert-app-mobiledev
```

Ouvrir ensuite le projet dans Android Studio et effectuer la synchronisation Gradle.

### Configurer Supabase

Créer ou compléter le fichier `local.properties` à la racine du projet avec les deux propriétés suivantes :

```properties
SUPABASE_URL=https://tyvhnwitsacldvbpmhyj.supabase.co/
SUPABASE_ANON_KEY=sb_publishable_FD2dilm-BRFH-dxulpt4og_2nTMZJEW
```


Le projet Supabase doit également être configuré avec la table `reports` et le bucket Storage `report-photos`, conformément aux requêtes utilisées par l'application.


## Démonstration

- **Vidéo de démonstration sur téléphone :** à ajouter.
- **Captures d'écran :** à ajouter (accueil, détail d'un signalement et formulaire de création).



## Difficultés et limites

Les fonctionnalités de caméra et de localisation dépendent des permissions Android et des capacités de l'appareil. La récupération d'une adresse dépend également de la disponibilité du service de géocodage. La couverture JaCoCo actuelle ne représente pas une validation complète de toutes les interactions de l'application ; des tests UI et d'intégration complémentaires pourraient être ajoutés.
