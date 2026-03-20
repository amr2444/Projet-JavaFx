# Baccalaureat+ - JavaFX Desktop Game

Une application desktop JavaFX inspiree du jeu du Baccalaureat, modernisee avec validation automatique des mots, cache local SQLite, mode multijoueur distant et personnalisation complete via une interface de parametres.

Ce projet a ete realise dans le cadre du module Java Avance comme projet de fin de module.

## Apercu

`Baccalaureat+` permet de jouer en solo ou en multijoueur a distance autour d'une lettre commune et de categories dynamiques.

L'application combine:

- une interface JavaFX structuree par ecrans FXML
- une base SQLite locale pour memoriser les mots deja valides
- des appels HTTP vers des APIs configurables
- un mode multijoueur TCP avec protocole JSON
- un systeme de themes, animations et sons configurables

## Fonctionnalites Principales

### 1. Mode Solo

- generation aleatoire d'une lettre
- formulaire dynamique base sur les categories stockees en base
- timer configurable
- validation automatique des mots
- calcul du score avec detail par categorie

### 2. Mode Multijoueur Distant

- un joueur cree une partie et devient hote
- les autres joueurs rejoignent via IP, port et pseudo
- synchronisation de la lettre, des categories et du chrono
- envoi des reponses au serveur
- calcul centralise des scores
- ecran final de resultats partage par tous les joueurs
- affichage des joueurs connectes meme s'ils n'ont rien soumis

### 3. Gestion des Categories

- ajout
- modification
- suppression
- persistance en base SQLite

### 4. Validation Intelligente des Mots

Ordre de validation applique:

1. verification dans le cache local SQLite
2. sinon verification via API web
3. en cas de succes, insertion en base pour reutilisation future

Le projet supporte aussi:

- un mode `RELAX`
- un mode `STRICT`
- une langue de validation `FR` ou `EN`
- des URLs API configurables depuis l'interface

### 5. Systeme de Score

- score configurable pour un mot valide: `score.valid`
- score configurable pour un mot unique en multijoueur: `score.unique`
- gestion des mots partages entre joueurs
- detail des points par categorie

### 6. Parametres et Personnalisation

Depuis l'ecran `Parametres`, l'utilisateur peut configurer:

- mode de validation
- langue
- URLs des APIs FR / EN / Wikidata
- port et duree du multijoueur
- duree solo
- points des mots valides et uniques
- theme visuel
- animations
- sons

Un apercu instantane est disponible pour les options visuelles et sonores.

## Points Techniques Forts

- architecture en couches avec separation `controller / model / dao / services / util`
- interface JavaFX basee sur FXML + CSS
- DAO SQLite pour la persistance locale
- service de validation distinct du service de score
- multijoueur TCP avec messages JSON via Gson
- tests unitaires JUnit 5 sur les services critiques
- configuration externe ecrivable hors du dossier `resources`

## Technologies Utilisees

- `Java 17`
- `JavaFX 21`
- `JavaFX Media`
- `SQLite`
- `Gson`
- `Maven`
- `JUnit 5`

## Structure du Projet

```text
baccalaureat-javafx/
|- src/main/java/com/pfm/baccalaureat/
|  |- app/                # Point d'entree JavaFX
|  |- controller/         # Controleurs des vues
|  |- model/
|  |  |- dao/             # Acces aux donnees
|  |  |- entities/        # Entites metier
|  |  |- services/        # Validation, score, API
|  |- multiplayer/
|  |  |- client/          # Client TCP
|  |  |- server/          # Serveur, calcul des resultats
|  |  |- net/             # Utilitaires socket
|  |  |- protocol/        # DTO/messages JSON
|  |- util/               # Config, DB, UI helpers
|- src/main/resources/
|  |- css/                # Styles JavaFX
|  |- fxml/               # Ecrans FXML
|  |- sounds/             # Sons d'interface
|  |- config.properties   # Config embarquee par defaut
|- src/test/java/         # Tests unitaires
|- pom.xml
```

## Lancer le Projet

### Prerequis

- JDK 17+
- Maven 3.9+

### Execution

```bash
mvn javafx:run
```

### Build

```bash
mvn package
```

### Tests

```bash
mvn test
```

## Configuration

L'application embarque un fichier `config.properties` par defaut dans les resources, mais la configuration runtime utilise un fichier externe ecrivable.

Par defaut, la configuration utilisateur est stockee ici:

```text
~/.baccalaureat-javafx/config.properties
```

Au premier lancement:

- le fichier externe est cree automatiquement
- les valeurs par defaut sont copiees depuis les resources

Il est aussi possible de forcer un chemin de configuration avec la propriete systeme:

```text
baccalaureat.config.path
```

Exemple:

```bash
mvn javafx:run -Dbaccalaureat.config.path=C:/temp/baccalaureat-config.properties
```

## Utilisation

### Jouer en Solo

1. ouvrir `Mode Solo`
2. remplir les mots pour chaque categorie
3. valider avant la fin du chrono
4. consulter le score detaille

### Heberger une Partie Multijoueur

1. ouvrir `Mode Multijoueur`
2. choisir `Creer une partie`
3. definir port et duree
4. demarrer le serveur
5. partager l'IP et le port aux autres joueurs

### Rejoindre une Partie

1. ouvrir `Mode Multijoueur`
2. choisir `Rejoindre une partie`
3. saisir IP, port et pseudo
4. remplir le formulaire avant la fin du temps

## Etat du Projet

Le projet couvre les grands objectifs du module:

- interface JavaFX complete
- gestion d'evenements
- appels HTTP vers des APIs externes
- persistance relationnelle locale
- communication distante par sockets TCP
- organisation propre du code

Fonctionnalites notablement finalisees:

- solo jouable
- multijoueur fonctionnel
- score multijoueur avec gestion des mots uniques
- resultats multijoueur avec details
- parametres persistants
- themes, animations et sons actifs
- suite de tests verte

## Qualite et Verification

Dernieres verifications effectuees:

- `mvn test` OK
- `mvn -DskipTests package` OK

Les tests couvrent notamment:

- `ValidationService`
- `ScoreService`
- rechargement de configuration
- generation des resultats multijoueur

## Ce Que Ce Projet M'as aidé à Réalisé

Ce projet permet de demonstrer concretement:

- la maitrise de JavaFX
- la structuration d'un projet Java propre
- l'integration d'une base SQLite
- l'appel a des APIs distantes
- la communication reseau client / serveur
- la separation logique presentation / metier / persistance
- l'importance des tests et de la configuration runtime

## Auteur

Projet realise par : `EL BELLAOUI Amr`.
Date : le 15 Janvier 2026


