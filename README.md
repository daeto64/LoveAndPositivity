# Love & Positivity (Messages du Cœur)

Application Android native (Kotlin + Jetpack Compose + Material 3) pour **programmer des messages positifs ou affectueux** vers un contact (SMS ou WhatsApp) et afficher des **messages inspirants dans un widget** d'écran d'accueil. Tout fonctionne **hors ligne**, en local, sans compte, sans publicité, sans suivi.

## Refonte visuelle 1.0.3

Cette version refond l'interface sans changer la logique métier de l'application
(Room, envoi SMS/WhatsApp, alarmes exactes, widget, Studio de statuts et livres PDF
sont inchangés). Le dépôt GitHub d'origine n'a pas été modifié : le travail a été
réalisé sur une copie locale du projet.

- **Thème violet / rose harmonisé** : tous les rôles Material 3 sont renseignés en clair
  comme en sombre (y compris `tertiary`, `outline`, `error`), avec une typographie et
  des formes (coins arrondis) explicites. Les couleurs codées en dur de l'ancien écran
  d'accueil (boutons orange, cartes rose vif au texte sombre) ont disparu : tout passe
  par le thème, donc le mode sombre reste lisible partout.
- **Accueil** : message du jour en dégradé violet → rose avec animation douce au
  changement de message, action principale pleine largeur, accès rapides en grille
  (messages, favoris, programmés, widget), bouton Livres, puis cartes « Messages programmés »
  et « Autorisations » aux couleurs du thème.
- **Messages** : recherche avec icône et bouton d'effacement, chips de catégories,
  cartes bordées avec étiquette de catégorie, cœur favori animé, états vides proprement
  affichés selon le filtre (aucun favori, aucun résultat…).
- **Programmer** : parcours lisible en 4 étapes numérotées (destinataire, canal,
  message, date et heure), champs avec icônes, message sélectionné bordé et coché,
  erreurs et dialogues arrondis. La logique (sélecteur de contacts système, validations,
  autorisations demandées à la confirmation) est inchangée.
- **Historique** : en-tête avec nombre total d'envois, cartes avec icône du canal
  (SMS / WhatsApp) et puce de statut, état vide explicatif. Tous les libellés d'action
  sont conservés.
- **Réglages** : sections séparées et titrées (widget, catégories affichées, fiabilité,
  données et confidentialité), boutons espacés et cohérents.
- **Livres** : cartes avec couverture stylée violet / rose, auteur mis en avant.
- **Studio de statuts** : barre supérieure, champs et aperçu aux couleurs du thème ;
  le rendu d'image généré est strictement inchangé.
- **Navigation** : barre inférieure du thème (indicateur violet clair, icône pleine
  sur l'onglet actif), transitions douces entre écrans, barre masquée sur le Studio
  et les Livres.
- **Version** : 1.0.3 (code 9) pour permettre une mise à jour par-dessus l'installation
  précédente. Aucune permission ajoutée ; `keystore.properties` et le keystore restent
  locaux et ne sont pas distribués.

Petits plus visuels uniquement : animations d'apparition/changement de message,
cœur favori dont la couleur s'anime, états vides soignés. Aucune fonctionnalité
n'a été retirée ni ajoutée côté logique.

## Télécharger

Version actuelle : **1.0.3** (refonte visuelle harmonisée, voir ci-dessous).

[Télécharger la dernière version](https://github.com/daeto64/LoveAndPositivity/releases/latest)

Compatible avec Android 8.0 et plus. Certains téléphones ou lanceurs ne permettent pas d'ajouter des widgets.

## Compiler et installer

Prérequis : Android Studio (Koala 2024.1 ou plus récent) avec JDK 17+, SDK Android 34.

1. Ouvrir le dossier `LoveAndPositivity` dans Android Studio (File → Open), attendre la synchronisation Gradle.
2. Générer l'APK de débogage :
   ```
   ./gradlew assembleDebug
   ```
   (Windows : `gradlew.bat assembleDebug`). Résultat : `app/build/outputs/apk/debug/app-debug.apk`.
3. Pour générer la version Release :
   ```
   ./gradlew assembleRelease
   ```
   (Windows : `gradlew.bat assembleRelease`). Résultat : `app/build/outputs/apk/release/app-release.apk`. Pour obtenir un APK signé, restaure ton `keystore.properties` local et ton keystore avant cette commande.
4. Installer sur un téléphone :
   - Par câble : activer « Options pour les développeurs » → « Débogage USB », puis `adb install -r app/build/outputs/apk/debug/app-debug.apk` ; ou bouton ▶ d'Android Studio.
   - Par fichier : copier l'APK sur le téléphone, l'ouvrir, autoriser « Installer des applications inconnues » pour l'application utilisée, puis installer.
5. Ajouter le widget : appui long sur l'écran d'accueil → Widgets → *Love & Positivity*.

Tests (écrits, **non exécutés**) :
```
./gradlew testDebugUnitTest          # tests JVM : validation, widget, bibliothèque, états
./gradlew connectedDebugAndroidTest  # téléphone/émulateur : base Room, navigation
```

## Choix techniques
| Choix | Raison |
|---|---|
| Kotlin + Compose + Material 3 | Interface moderne, code concis, thème clair/sombre natif |
| Room | Messages, favoris, programmations : requêtes, persistance, évolutions de schéma |
| AlarmManager (`setExactAndAllowWhileIdle`) | Seul mécanisme adapté à un envoi **à l'heure choisie** ; WorkManager est trop approximatif pour ça |
| WorkManager (périodique) | Rotation du widget, économe en batterie, survit aux redémarrages |
| Widget en `RemoteViews` | Plus fiable et léger que Glance sur téléphones d'entrée de gamme |
| Sélecteur de contacts système | **Aucune permission « Contacts »** : l'app ne lit que la fiche choisie |
| minSdk 26 (Android 8.0), target/compile 34 | Icônes adaptatives, canaux de notification, `autoSize` du texte du widget |

## Structure
```
app/src/main/java/com/example/loveandpositivity/
  App.kt, MainActivity.kt
  data/           modèles Room, DAO, Prefs, Validators/WidgetLogic (logique pure), MessageLibrary (156 messages)
  scheduling/     MessageScheduler (alarmes), SendReceiver, BootReceiver
  messaging/      MessageDispatcher (envoi), SmsResultReceiver (confirmation réelle), Intents (SMS/WhatsApp préremplis)
  widget/         MessageWidgetProvider, WidgetUpdater, WidgetScheduler/WidgetWorker
  notifications/  Notifier
  navigation/     AppNav (barre de navigation inférieure et route du Studio de statuts)
  ui/             MainViewModel, theme/, components/, screens/ (Accueil, Messages, Programmer, Historique, Réglages, Studio de statuts)
```


## Studio de statuts en images (version 1.1.3)

Depuis l'onglet **Messages**, ouvrir le Studio de statuts.

- Saisir un texte ou sélectionner un message existant de la bibliothèque (y compris un message personnel).
- Utiliser l'icône de téléversement à côté du sélecteur de message pour choisir une photo dans le stockage du téléphone. Le sélecteur système Android est utilisé : aucune permission générale de stockage n'est nécessaire.
- L'image choisie est recadrée automatiquement au format sélectionné et affichée dans l'aperçu. Un voile sombre améliore la lisibilité du texte.
- Saisir une signature personnelle de 20 caractères maximum.
- Choisir le format **Publication** (1080 × 1350) ou **Story** (1080 × 1920). Sans photo, les six arrière-plans dégradés restent disponibles.
- Générer le PNG localement, puis ouvrir le menu de partage Android. Facebook, WhatsApp et les autres applications compatibles sont proposées par Android lorsqu'elles sont installées.
- La publication n'est jamais automatique : l'utilisateur choisit l'application et confirme lui-même la publication.

Les images temporaires sont enregistrées dans le cache privé de l'application et partagées via AndroidX FileProvider. Aucune permission de stockage ni permission Internet n'est ajoutée.

## Signature de la version Release

Le fichier `keystore.properties` et le fichier `.jks` restent locaux et ne doivent pas être distribués. Si tu possèdes déjà ta configuration de signature, replace `keystore.properties` à la racine du projet et vérifie que le chemin `storeFile` pointe vers ton keystore. Sans ce fichier, Gradle peut compiler la variante Release, mais l'APK généré ne sera pas signé. Ne remplace pas ton keystore existant : il est nécessaire pour mettre à jour l'application installée sans désinstallation.

## Permissions
| Permission | Pourquoi | Quand |
|---|---|---|
| `SEND_SMS` | Envoi automatique d'un SMS programmé | Demandée à la confirmation d'une programmation SMS |
| `POST_NOTIFICATIONS` (Android 13+) | Vous prévenir quand une action est requise, ou en cas d'échec | À la confirmation |
| `SCHEDULE_EXACT_ALARM` (Android 12+) | Envoyer à la minute choisie ; sinon l'heure peut varier de quelques minutes | Réglage système, bouton dans l'app |
| `RECEIVE_BOOT_COMPLETED` | Reprogrammer les alarmes après redémarrage | Automatique |

Aucune permission Internet. Aucune permission Contacts. `allowBackup=false`.

## Limites réelles de l'envoi
**SMS**
- Envoi **direct** seulement si `SEND_SMS` est accordée et que le téléphone a un module SMS. Sinon : notification qui ouvre l'application SMS avec le texte prérempli ; **vous devez appuyer sur Envoyer**. Statut « Action requise » ou « En attente d'autorisation ».
- « Envoyé (confirmé par Android) » n'est posé qu'après le retour du système (`sentIntent`). Cela signifie que le SMS a été remis au réseau, **pas** qu'il a été lu ni même reçu.
- Si le téléphone est éteint à l'heure prévue, **rien n'est envoyé tardivement** : le message passe en « Action requise » au redémarrage.
- Optimisation de batterie : certains fabricants (Xiaomi, Huawei, Oppo, Samsung…) bloquent les alarmes ; l'écran Réglages renvoie vers les réglages concernés.
- **Google Play** classe `SEND_SMS` comme permission restreinte (réservée aux applications SMS par défaut ou cas d'usage autorisés). Cette version convient à une installation directe (APK) ; une publication sur Play demanderait une déclaration, ou de retirer l'envoi direct pour ne garder que le mode « SMS prérempli ».
- Les SMS longs ou avec emojis sont découpés en plusieurs segments (facturation opérateur).

**WhatsApp**
- Aucun envoi silencieux (impossible officiellement pour une application ordinaire, et aucun contournement n'est utilisé ; pas de service d'accessibilité).
- À l'heure choisie : notification → ouverture de la conversation `wa.me` avec le message prérempli → vous appuyez sur Envoyer. Le statut reste « Action requise » jusqu'à ce que vous touchiez « J'ai envoyé ce message » (« Envoyé (confirmé par vous) »). L'app ne peut pas savoir si vous avez réellement envoyé.
- Le numéro doit comporter l'indicatif du pays (ex. +237…).

**Widget**
- Android impose 15 minutes minimum entre deux changements automatiques et peut les retarder en économie d'énergie. Pas de défilement continu : changement périodique (15 min / 30 min / 1 h) + toucher le widget pour passer au suivant (instantané). Choix « Manuel » disponible.
- Le widget s'adapte à sa taille par réduction automatique de la police ; fond clair avec texte sombre, donc lisible sur tout fond d'écran.

## Écarts avec le cahier des charges (décisions documentées)
- Les catégories de programmation sont celles de la bibliothèque (12 + « Personnalisé »), ce qui regroupe « Encouragement » dans « Courage ».
- Un seul widget redimensionnable plutôt que trois fichiers séparés petit/moyen/grand.
- Les messages personnels sont ajoutés via l'onglet Messages (bouton +), puis inclus dans le widget par défaut.
- Un seul fichier de langue (français) ; les textes sont dans le code Compose et non dans `strings.xml`, ce qui rend l'ajout d'autres langues à faire (extraction des textes à prévoir).
- Pas de tests de redémarrage ni de permission automatisés : la logique existe (`rescheduleAll`, repli `WAITING_PERMISSION`) mais n'est couverte que par des tests d'états purs.

## Ajouter des livres à la bibliothèque Love & Positivity (administrateur)

Les livres sont intégrés par le développeur dans le code source. L'utilisateur final ne peut ni importer ni supprimer de PDF.

1. Ouvrir `app/src/main/assets/books/` (le dossier `books` est créé dans le projet).
2. Copier le PDF dans ce dossier, par exemple `mon-livre.pdf`.
3. Ouvrir `app/src/main/java/com/example/loveandpositivity/data/BookCatalog.kt`.
4. Ajouter une entrée dans `officialBooks`, en renseignant un identifiant unique, le titre, l'auteur, une courte description et le nom exact du PDF.

Exemple :

```kotlin
val officialBooks: List<BookInfo> = listOf(
    BookInfo(
        id = "mon-livre-01",
        title = "Mon livre",
        author = "Nom de l'auteur",
        description = "Présentation courte du contenu et de ce que le lecteur peut en retirer.",
        pdfFileName = "mon-livre.pdf"
    )
)
```

Le nom `pdfFileName` doit correspondre exactement au nom du fichier placé dans `assets/books/`. Après chaque ajout ou modification, reconstruire l'APK (`gradlew.bat assembleDebug`). Les PDF intégrés augmentent la taille de l'APK. N'intégrer que des ouvrages dont tu possèdes les droits de distribution ou une autorisation de diffusion.
