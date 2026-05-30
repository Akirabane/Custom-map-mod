# Viking Map Mod

Une carte d'exploration immersive pour serveurs RP Minecraft, pensée pour s'intégrer à un univers viking/médiéval. Chaque carte est un **objet physique unique** avec son propre brouillard de guerre — pas de minimap globale partagée, pas de triche.

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.4.x-1E2D4F)
![Java](https://img.shields.io/badge/Java-17-orange)
![License](https://img.shields.io/badge/License-CC%20BY--NC--ND%204.0-lightgrey)

---

## ✨ Fonctionnalités

- **Carte tenue en main** — comme la carte vanilla : tiens-la et baisse la tête pour la voir s'incliner dans tes mains (rendu deux-mains avec les bras, ou une-main en main secondaire).
- **Brouillard de guerre par carte** — chaque carte a un UUID unique stocké en NBT. Une carte neuve repart de zéro ; donner sa carte transmet aussi les zones explorées.
- **Révélation 5×5** — le brouillard se dissipe sur les 25 chunks autour du joueur au fur et à mesure de l'exploration.
- **Rendu bloc par bloc** — précision façon JourneyMap (1 pixel = 1 bloc), avec :
  - palette de couleurs intuitive par bloc (herbe verte, eau bleue, pierre grise, sable, neige…),
  - ombrage du relief (pentes claires/sombres),
  - profondeur de l'eau (océans et lacs en dégradé),
  - couleurs assombries pour coller au resource pack **Conquest**.
- **Carte plein écran** — clic droit dans le vide pour ouvrir la grande carte : zoom à la molette, déplacement au glisser (clic gauche).
- **Marqueurs éphémères** — clic droit sur la grande carte pour poser/retirer un marqueur. Ils sont perdus dès que la carte quitte la main.
- **Boussole figée Nord** — la carte est toujours orientée Nord en haut ; un curseur en flèche indique ta direction de regard.
- **Cadre corde** — bordure de corde tressée dessinée autour de la carte.
- **Performances** — cache de tuiles par chunk (LRU) et assemblage par colonnes : aucun recalcul de bloc par frame, fluide même en vol créatif.

---

## 📦 Installation

1. Installe **Minecraft Forge 1.20.1** (build `47.4.x`).
2. Place `vikingmap-x.x.x.jar` dans le dossier `mods/`.
3. Lance le jeu.

Aucune dépendance obligatoire en dehors de Forge.

---

## 🎮 Utilisation

| Action | Effet |
|---|---|
| Tenir la carte (main principale/secondaire) | Affiche la carte dans les mains |
| Se déplacer en tenant la carte | Révèle le brouillard (5×5 chunks) |
| Clic droit en l'air | Ouvre la grande carte |
| Molette (grande carte) | Zoom avant / arrière |
| Glisser clic gauche (grande carte) | Déplacer la vue |
| Clic droit (grande carte) | Poser / retirer un marqueur |

Obtenir l'objet : `/give @p vikingmap:viking_map`

---

## 🔨 Compilation

```bash
# Windows (PowerShell)
$env:JAVA_HOME = "C:\Chemin\Vers\jdk-17"
.\gradlew.bat build
```

Le JAR final est généré dans `build/libs/`.

---

## 🗂️ Architecture

```
com.vikingmap
├── VikingMapMod              — point d'entrée @Mod
├── items/VikingMapItem       — l'objet carte (ouvre la grande carte au clic droit)
├── registration/ModItems     — enregistrement de l'objet
├── map/
│   ├── MapDataHelper         — UUID + chunks explorés (NBT, brouillard de guerre)
│   └── BlockColorPalette     — palette de couleurs par bloc (+ fallback MapColor)
├── events/MapEventHandler    — détection des chunks traversés (serveur)
└── client/
    ├── ClientSetup           — enregistrement des handlers client
    ├── VikingMapClientData   — état client (texture, marqueurs)
    ├── ChunkColorCache       — cache de tuiles couleur par chunk (LRU)
    ├── MinimapRenderer       — construction de la texture de carte
    ├── MapScreen             — grande carte (zoom / pan / marqueurs)
    └── HandMapRenderer       — rendu de la carte dans les mains
```

---

## 📝 Changelog

### 1.0.2
- **Correction crash serveur dédié** : l'item référençait une classe client (`Screen`) à l'enregistrement, ce qui empêchait le serveur de démarrer. Le code client est désormais isolé et chargé uniquement côté client.
- Durcissement du rendu en main : plus de crash si connecté à un serveur sans le mod.

### 1.0.0
- Version initiale : carte en main, fog of war par carte, grande carte zoom/pan, marqueurs.

## 📜 Licence

**CC BY-NC-ND 4.0** — Attribution, pas d'utilisation commerciale, pas de modification.

## 👤 Auteur

**Akirabane**
