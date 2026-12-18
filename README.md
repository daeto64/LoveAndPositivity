# Love & Positivity (Messages du Cœur)

**Love & Positivity** est une application Android native développée avec Kotlin, Jetpack Compose et Material 3. Elle permet de programmer des messages positifs, affectueux ou inspirants à destination d'un contact par SMS ou WhatsApp, et d'afficher des messages inspirants directement sur l'écran d'accueil grâce à un widget dédié.

L'application fonctionne localement, sans compte utilisateur, sans publicité et sans suivi. Elle est conçue pour privilégier la simplicité, la confidentialité et une utilisation quotidienne.

## État réel de la livraison

> **Version 1.0.0 – Compilation Release réussie**

Le projet a été compilé avec succès dans un environnement Android configuré avec le SDK et Gradle.

Les vérifications suivantes ont été effectuées :

- Compilation de la version Release : réussie.
- Génération du fichier APK : réussie.
- Signature numérique de l'APK : vérifiée avec succès.
- Signature APK v2 : valide.
- Certificat de signature : correspond à la clé personnelle de développement.
- Algorithme de signature : RSA 2048 bits.
- Identifiant de signature SHA-256 : vérifié et conforme au rapport Gradle.

Le fichier APK de production est disponible à l'emplacement suivant :

`app/build/outputs/apk/release/app-release.apk`

L'application est donc prête pour une installation directe sur un appareil Android compatible et pour sa distribution.

**Important :** la validation de la compilation et de la signature ne signifie pas que toutes les fonctionnalités ont été intégralement testées sur une gamme d'appareils Android. Les tests fonctionnels et de compatibilité doivent être réalisés sur les appareils ciblés.

## Compiler et installer

### Prérequis techniques

- Android Studio ou environnement Android compatible.
- JDK 17 ou supérieur.
- Android SDK 34.
- Gradle Wrapper fourni avec le projet.

### Générer l'APK Debug

```bash
./gradlew assembleDebug
```

Sous Windows :

```bash
gradlew.bat assembleDebug
```

Fichier généré :

`app/build/outputs/apk/debug/app-debug.apk`

### Générer l'APK Release signé

```bash
./gradlew assembleRelease
```

Fichier généré :

`app/build/outputs/apk/release/app-release.apk`

La version Release utilise une clé de signature personnelle conservée dans un fichier de configuration local. Ce fichier et le keystore ne doivent jamais être publiés dans le dépôt GitHub.

### Installer sur un téléphone Android

Deux méthodes sont possibles :

**Par câble USB :**

1. Activer les options pour les développeurs.
2. Activer le débogage USB.
3. Connecter le téléphone à l'ordinateur.
4. Exécuter :

```bash
adb install app/build/outputs/apk/release/app-release.apk
```

**Par transfert de fichier :**

1. Copier l'APK sur le téléphone.
2. Ouvrir le fichier.
3. Autoriser l'installation depuis cette source si Android le demande.
4. Appuyer sur Installer.

Pour ajouter le widget : effectuer un appui long sur l'écran d'accueil, ouvrir la section Widgets et sélectionner *Love & Positivity*.

## Tests et vérifications

La compilation Release a été effectuée avec succès.

Les commandes suivantes permettent de lancer les tests complémentaires :

```bash
./gradlew testDebugUnitTest
```

Tests JVM : validation, widget, bibliothèque de messages et états.

```bash
./gradlew connectedDebugAndroidTest
```

Tests sur téléphone ou émulateur : base de données Room et navigation.

Ces tests doivent être exécutés pour confirmer les comportements fonctionnels sur les environnements ciblés.

## Choix techniques

| Technologie | Justification |
|---|---|
| Kotlin + Jetpack Compose + Material 3 | Interface moderne, code concis et thèmes clair/sombre natifs. |
| Room | Stockage local des messages, favoris et programmations. |
| AlarmManager (`setExactAndAllowWhileIdle`) | Programmation des actions à l'heure choisie. |
| WorkManager | Gestion périodique de la rotation du widget. |
| Widget `RemoteViews` | Compatibilité et légèreté sur les appareils Android. |
| Sélecteur de contacts système | Sélection d'un contact sans accès global au répertoire. |
| minSdk 26, targetSdk 34, compileSdk 34 | Compatibilité avec Android 8.0 et les fonctionnalités Android ciblées. |

## Structure du projet

```text
app/src/main/java/com/example/loveandpositivity/
  App.kt
  MainActivity.kt

  data/
    modèles Room
    DAO
    Prefs
    Validators
    WidgetLogic
    MessageLibrary

  scheduling/
    MessageScheduler
    SendReceiver
    BootReceiver

  messaging/
    MessageDispatcher
    SmsResultReceiver
    Intents

  widget/
    MessageWidgetProvider
    WidgetUpdater
    WidgetScheduler
    WidgetWorker

  notifications/
    Notifier

  navigation/
    AppNav

  ui/
    MainViewModel
    theme/
    components/
    screens/
      Accueil
      Messages
      Programmer
      Historique
      Réglages
```

La bibliothèque intégrée contient 156 messages répartis dans 12 catégories, soit 13 messages par catégorie.

## Permissions Android

| Permission | Utilité |
|---|---|
| `SEND_SMS` | Envoi automatique d'un SMS programmé lorsque l'autorisation est accordée. |
| `POST_NOTIFICATIONS` | Affichage des notifications nécessaires au fonctionnement de l'application sur Android 13 et versions ultérieures. |
| `SCHEDULE_EXACT_ALARM` | Autorisation de programmer certaines actions à l'heure choisie sur Android 12 et versions ultérieures. |
| `RECEIVE_BOOT_COMPLETED` | Réorganisation des alarmes après le redémarrage du téléphone. |

L'application ne demande aucune permission Internet ni aucune permission générale de lecture des contacts. Elle utilise le sélecteur de contacts Android pour la sélection d'une fiche.

La configuration du projet indique également `allowBackup=false`.

## Limites réelles de l'envoi des messages

### SMS

- L'envoi direct est possible si l'autorisation `SEND_SMS` est accordée et si le téléphone dispose d'une fonctionnalité SMS.
- Sans cette autorisation, l'application affiche une notification permettant d'ouvrir l'application SMS avec le message prérempli. L'utilisateur doit alors appuyer lui-même sur Envoyer.
- Le statut « Envoyé (confirmé par Android) » signifie que le système a confirmé la remise du SMS au réseau. Il ne garantit pas sa réception ou sa lecture.
- Si le téléphone est éteint à l'heure prévue, le message n'est pas automatiquement envoyé en retard. Il passe en état « Action requise » au redémarrage.
- Certaines optimisations de batterie peuvent retarder ou bloquer les alarmes.
- Les SMS longs ou contenant des emojis peuvent être divisés en plusieurs segments et facturés selon les tarifs de l'opérateur.
- La permission `SEND_SMS` est soumise aux restrictions de Google Play. Une publication sur cette plateforme nécessite de respecter les règles applicables à cette permission.

### WhatsApp

- L'application ne réalise aucun envoi silencieux ou automatique par WhatsApp.
- À l'heure programmée, une notification permet d'ouvrir la conversation WhatsApp avec le message prérempli.
- L'utilisateur doit confirmer manuellement l'envoi.
- Le statut reste « Action requise » jusqu'à ce que l'utilisateur confirme l'action avec « J'ai envoyé ce message ».
- L'application ne peut pas vérifier indépendamment si le message a réellement été envoyé ou reçu.
- Le numéro du destinataire doit inclure l'indicatif international du pays, par exemple `+237`.

### Widget

- Android impose une limite minimale de 15 minutes pour les actualisations périodiques automatiques classiques.
- Les économies d'énergie peuvent retarder les actualisations.
- Le widget propose un changement périodique des messages selon les intervalles disponibles : 15 minutes, 30 minutes ou 1 heure.
- Il est également possible de passer manuellement au message suivant en touchant le widget.
- Un mode manuel est disponible.
- La taille du texte s'adapte aux dimensions du widget afin de préserver la lisibilité.

## Décisions techniques et écarts avec le cahier des charges

- Les catégories de programmation sont basées sur les catégories de la bibliothèque, avec une catégorie supplémentaire « Personnalisé ».
- Un seul widget redimensionnable est utilisé à la place de trois widgets distincts.
- Les messages personnels peuvent être ajoutés depuis l'onglet Messages à l'aide du bouton +.
- Les messages personnels sont intégrés au contenu proposé par le widget.
- La première version de l'application est disponible en français uniquement.
- Les textes sont principalement intégrés dans le code Compose ; l'ajout d'autres langues nécessitera une extraction et une organisation des ressources linguistiques.
- Les mécanismes de reprise des programmations après redémarrage sont prévus, mais doivent faire l'objet de tests complémentaires sur des appareils physiques.

## Informations de version

| Élément | Valeur |
|---|---|
| Nom | Love & Positivity |
| Sous-titre | Messages du Cœur |
| Version | 1.0.0 |
| Version Code | 1 |
| Plateforme | Android |
| Langage | Kotlin |
| Interface | Jetpack Compose + Material 3 |
| Base de données | Room |
| Compilation Release | Réussie |
| Signature APK | Vérifiée |
| Format de distribution | APK |
| Identifiant d'application | `com.example.loveandpositivity` |

**Love & Positivity – Messages du Cœur**

*Un message positif peut illuminer une journée. Un message envoyé au bon moment peut toucher un cœur.*
