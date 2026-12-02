# SB Animations (Fabric 26.2)

Mod client-side **autonome** (aucune dépendance à Odin) pour personnaliser la position, la taille, la rotation et l'animation de frappe (*swing*) de l'item tenu en première personne sur Minecraft `26.2`.

## Prérequis
- **Minecraft :** `26.2`
- **Fabric Loader :** `>= 0.19.3`
- **Fabric API**
- **Fabric Language Kotlin**
- *(Optionnel)* **Mod Menu** pour ouvrir la config directement depuis la liste des mods.

> **Note :** Ne pas installer en même temps qu'`OdinAnimations` pour éviter d'appliquer les transformations deux fois.

## Installation & Mises à jour automatiques
1. Télécharge `sb-animations-<version>.jar` depuis les [Releases GitHub](https://github.com/TomVernierFetu/sb-animations/releases).
2. Place le `.jar` dans le dossier `mods/` de ton instance Fabric `26.2`.
3. **Auto-updater intégré :** au démarrage du jeu, le mod vérifie en arrière-plan la dernière Release GitHub, télécharge les éventuelles mises à jour dans `mods/`, nettoie l'ancien `.jar` et affiche un message en jeu au lancement suivant.

## Commandes en jeu

| Commande | Effet |
| :--- | :--- |
| `/anim` | Ouvre l'interface graphique complète des réglages (`SB Animations`). |
| `/anim toggle` | Active ou désactive le mod instantanément. |
| `/anim size <valeur>` | Change la taille de l'item tenu (`0.1` à `3.0`). |
| `/anim speed <valeur>` | Change la vitesse du swing (`0` à `32`, actif avec *Ignore Effects*). |
| `/anim reset` | Remet tous les réglages aux valeurs Vanilla (`Size 1.0`, offsets à `0`, toggles désactivés). |
| `/anim update` | Vérifie immédiatement s'il y a une mise à jour sur GitHub Releases. |

## Options disponibles (`config/sb-animations.json`)
Modifiables via `/anim`, **Mod Menu** ou directement dans `config/sb-animations.json` :

- **Enabled** : active/désactive toutes les modifications du mod.
- **Size** (`0.1` – `3.0`) : échelle de l'item tenu en main *(les cartes tenues en main ne sont pas déformées)*.
- **X / Y / Z** : décalage de position de l'item en première personne.
- **Yaw / Pitch / Roll** (`-180` – `180`) : rotation de l'item sur les 3 axes.
- **Ignore Effects** + **Speed** (`0` – `32`) : ignore Haste / Mining Fatigue et force la durée du swing.
- **No Swing** : empêche l'animation de coup vers l'avant.
- **Disable Re-Swing** : empêche de relancer l'animation si une frappe est déjà en cours.
- **No Equip Reset** : supprime l'animation de descente/remontée lors du changement d'item.

## Compilation manuelle
```bash
./gradlew build
```
Le `.jar` compilé est généré dans `build/libs/`.
