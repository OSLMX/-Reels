# Bloqueur Shorts

Petite appli Android qui vous **fait sortir automatiquement** des **Shorts YouTube** et des **Reels Instagram**.
Dès que le lecteur de Shorts ou de Reels s'ouvre, l'appli appuie sur « Retour » à votre place.
Le reste de YouTube et d'Instagram fonctionne normalement.

- Aucune donnée n'est lue, gardée ni envoyée : l'appli vérifie seulement si l'écran affiché est un Short ou un Reel.
- Aucune connexion Internet n'est utilisée.

## Installer sur le téléphone

1. Sur le téléphone, ouvrez la page **Releases** de ce dépôt (à droite sur la page GitHub, ou `…/releases/latest`).
2. Téléchargez **BloqueurShorts.apk**.
3. Ouvrez le fichier. Android demande d'autoriser l'installation depuis le navigateur : acceptez.
4. Si Play Protect affiche un avertissement, touchez « Plus de détails » puis « Installer quand même ».

## Activer le blocage

1. Ouvrez l'appli **Bloqueur Shorts** et touchez « Activer dans les réglages d'accessibilité ».
2. Sur Samsung : **Applications installées** → **Bloqueur Shorts** → activez l'interrupteur.
3. **Si l'interrupteur est grisé** (« Paramètre restreint ») :
   - revenez dans l'appli et touchez « Ouvrir les infos de l'appli » ;
   - touchez **⋮** en haut à droite → **Autoriser les paramètres restreints** ;
   - retournez dans l'accessibilité et activez l'interrupteur.
4. De retour dans l'appli, l'état indique **✅ Blocage actif**.

Vous pouvez désactiver YouTube ou Instagram séparément depuis l'écran de l'appli.

> Conseil Samsung : pour qu'Android ne coupe pas le service, allez dans
> Paramètres → Applications → Bloqueur Shorts → Batterie → **Non restreinte**.

## Mettre à jour

Chaque modification envoyée sur la branche `main` compile automatiquement une nouvelle version (onglet **Actions**),
publiée dans **Releases**. Installez la nouvelle APK par-dessus l'ancienne : les réglages sont conservés.

## Si un jour ça ne bloque plus

YouTube et Instagram changent parfois les noms internes de leurs écrans.
Les noms reconnus sont listés en haut de
[`ShortsBlockerService.java`](app/src/main/java/fr/bloqueurshorts/ShortsBlockerService.java) (`IDS_YOUTUBE` et `IDS_INSTAGRAM`) :
il suffit d'y ajouter les nouveaux noms.

## Note sur la signature

Le fichier `signature/bloqueur.p12` sert à signer l'appli pour que les mises à jour s'installent par-dessus l'ancienne version.
Il est volontairement public, car l'appli n'est installée que depuis ce dépôt. N'installez donc une APK « Bloqueur Shorts » que depuis la page Releases de ce dépôt.
