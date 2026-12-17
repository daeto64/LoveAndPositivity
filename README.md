# Love & Positivity (Messages du Cœur)

Application Android native (Kotlin + Jetpack Compose + Material 3) pour **programmer des messages positifs ou affectueux** vers un contact (SMS ou WhatsApp) et afficher des **messages inspirants dans un widget** d'écran d'accueil. Tout fonctionne **hors ligne**, en local, sans compte, sans publicité, sans suivi.

> ## État réel de la livraison (à lire en premier)
> Ce projet a été **écrit et relu statiquement**, mais **n'a PAS été compilé, ni exécuté, ni testé** : l'environnement de génération ne disposait ni du SDK Android ni d'un accès à Maven Google.
> Seules vérifications effectivement faites : les 10 fichiers XML sont bien formés, les accolades/parenthèses des fichiers Kotlin sont équilibrées, la bibliothèque contient bien 156 messages uniques (13 × 12 catégories).
> **Aucun APK n'est fourni** : il doit être généré chez vous (voir ci-dessous). Une première compilation peut révéler de petites erreurs à corriger ; je ne peux pas affirmer le contraire.

## Compiler et installer

Prérequis : Android Studio (Koala 2024.1 ou plus récent) avec JDK 17+, SDK Android 34.

1. Ouvrir le dossier `LoveAndPositivity` dans Android Studio (File → Open), attendre la synchronisation Gradle.
2. Générer l'APK de débogage :
   ```
   ./gradlew assembleDebug
   ```
   (Windows : `gradlew.bat assembleDebug`). Résultat : `app/build/outputs/apk/debug/app-debug.apk`.
3. Installer sur un téléphone :
   - Par câble : activer « Options pour les développeurs » → « Débogage USB », puis `adb install -r app/build/outputs/apk/debug/app-debug.apk` ; ou bouton ▶ d'Android Studio.
   - Par fichier : copier l'APK sur le téléphone, l'ouvrir, autoriser « Installer des applications inconnues » pour l'application utilisée, puis installer.
4. Ajouter le widget : appui long sur l'écran d'accueil → Widgets → *Love & Positivity*.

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
  navigation/     AppNav (barre de navigation inférieure)
  ui/             MainViewModel, theme/, components/, screens/ (Accueil, Messages, Programmer, Historique, Réglages)
```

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
