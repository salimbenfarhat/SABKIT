<div align="center">

<img src="docs/design-assets/brand/LOGO_SABLAB_GOLD_ON_TRANSPARENT.png" alt="SABLAB" width="220" />

# SABKIT

**Second cerveau personnel, souverain et open source.**

Un écosystème d'applications Android modulaires qui forment un assistant personnel complet et privé.
Pas de dépendance à un seul fournisseur. Vos données restent chez vous, et vous validez toujours.

<p>
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%2010%2B-000000?style=flat-square&logo=android&logoColor=D4AF37" />
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2-000000?style=flat-square&logo=kotlin&logoColor=D4AF37" />
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-000000?style=flat-square&logo=jetpackcompose&logoColor=D4AF37" />
  <img alt="Modules" src="https://img.shields.io/badge/modules-7-000000?style=flat-square&labelColor=000000&color=D4AF37" />
  <img alt="License" src="https://img.shields.io/badge/license-MIT-000000?style=flat-square&labelColor=000000&color=D4AF37" />
</p>

[Vision](#-vision) · [Applications](#-applications) · [Fonctionnalités](#-fonctionnalités) · [Design System](#-design-system) · [Démarrage](#-démarrage-rapide) · [Architecture](#-architecture) · [Roadmap](#-roadmap)

</div>

---

## 🧭 Vision

SABKIT repose sur trois principes :

| Principe | Ce que cela signifie |
|---|---|
| 🔒 **Souveraineté** | Les données sont stockées sur l'appareil ou sur votre propre serveur. Aucune donnée n'est confiée à une plateforme imposée. |
| 🧩 **Modularité** | Chaque application est autonome. Elle partage ses données avec les autres via des `ContentProvider` Android sécurisés. |
| 🙋 **Contrôle humain** | L'IA propose et l'utilisateur décide. Aucune action n'est exécutée sans validation. |

SABBOX est l'orchestrateur conversationnel. Les applications satellites (notes, budget, partage de frais…) lui exposent leurs données. SABBRAIN fournit la mémoire longue.

```mermaid
flowchart LR
    U([👤 Utilisateur]) --> BOX[SABBOX<br/>Chat & orchestrateur]
    BOX -->|Gemini / Groq| LLM[(Fournisseurs IA)]
    BOX <-->|ContentProvider| BRAIN[SABBRAIN<br/>Mémoire Markdown]
    BOX <-->|ContentProvider| NOTES[SABNOTES]
    BOX <-->|ContentProvider| BUDGET[SABBUDGET]
    BOX <-->|ContentProvider| SHARE[SABSHARE]
    HOME[SABHOME<br/>Launcher] -.lance.-> BOX
    PROMPT[SABPROMPTER<br/>Téléprompteur]
    BOX -.->|à venir| FORGE[(SABFORGE<br/>Serveur personnel)]
```

---

## 📱 Applications

| | Module | Rôle | État |
|---|---|---|---|
| <img src="sabbox/mockups/ic_ne_sabbox/screen.svg" width="40" /> | **SABBOX** · [`/sabbox`](sabbox) | Chatbox centrale, orchestrateur conversationnel, profils et modèles IA | 🟢 Actif |
| <img src="sabbrain/mockups/ic_ne_sabbrain/screen.svg" width="40" /> | **SABBRAIN** · [`/sabbrain`](sabbrain) | Base documentaire Markdown, mémoire longue (`racine`, `savoir`, `milieu`) | 🟢 Actif |
| <img src="sabbudget/mockups/ic_ne_sabbudget/screen.svg" width="40" /> | **SABBUDGET** · [`/sabbudget`](sabbudget) | Charges fixes, abonnements, dépenses quotidiennes et historique | 🟢 Actif |
| <img src="sabshare/mockups/ic_ne_sabshare/screen.svg" width="40" /> | **SABSHARE** · [`/sabshare`](sabshare) | Frais partagés, prêts et dépannages, répartition par personne, relances | 🟢 Actif |
| <img src="sabnotes/mockups/ic_ne_sabnotes/screen.svg" width="40" /> | **SABNOTES** · [`/sabnotes`](sabnotes) | Capture rapide et notes vocales, exposées à SABBOX | 🟢 Actif |
| <img src="sabprompter/mockups/ic_ne_sabprompter/screen.svg" width="40" /> | **SABPROMPTER** · [`/sabprompter`](sabprompter) | Téléprompteur avec enregistrement vidéo (CameraX), scripts et historique | 🟢 Actif |
| <img src="sabhome/mockups/ic_ne_sabhome/screen.svg" width="40" /> | **SABHOME** · [`/sabhome`](sabhome) | Launcher Android sur mesure, fonds d'écran OLED animés | 🔵 En cours |
| 🖥️ | **SABFORGE** | Serveur personnel (VPS) : LLM, RAG, dépôt Git, atelier de dev | ⚪ Planifié |
| 🗓️ | **SABPLANNING** | Agenda, réveils, organisation (pont MCP) | ⚪ Planifié |
| 📈 | **SABFLUX** | Finances et suivi d'investissements (pont MCP) | ⚪ Planifié |
| 🔑 | **SABKEYS** | Coffre-fort de mots de passe (pont MCP) | ⚪ Planifié |
| ✉️ | **SABMAIL** | Messagerie multi-comptes souveraine (pont MCP) | ⚪ Planifié |

> 💡 Chaque application a un dossier `mockups/` qui contient ses maquettes UI/UX (HTML et SVG). Ouvrez un fichier `code.html` dans un navigateur pour prévisualiser un écran.

---

## ✨ Fonctionnalités

### SABBOX · Orchestrateur

- ⚡ **Plusieurs fournisseurs IA** : Gemini (`gemini-2.5-flash`) et Groq (`llama-3.3-70b-versatile`), au choix à chaque conversation
- 👤 **Profils et personas** : un system prompt dédié par rôle (Développeur, Rédacteur, PM…)
- 📜 **Historique multi-sessions** : tiroir latéral, recherche, titrage automatique et persistance
- 🕵️ **Mode incognito** : conversation éphémère, sans aucune trace sur le disque
- 💾 **Sauvegarde et restauration** : export local `.sabbox` / JSON, synchronisation Google Drive, OneDrive, pCloud et Dropbox
- 🔌 **Pont MCP et mémoire** : lecture du contexte de SABBRAIN et des applications satellites

### Applications satellites

- 🧠 **SABBRAIN** : chargement, catégorisation et rendu des documents Markdown
- 💰 **SABBUDGET** et 🤝 **SABSHARE** : cartes de synthèse, graphiques en anneau animés (Canvas) et répartition par personne
- 🎙️ **SABNOTES** : capture audio rapide et inbox de notes
- 🎬 **SABPROMPTER** : défilement du texte pendant l'enregistrement caméra, gestion des scripts et partage des vidéos
- 🏠 **SABHOME** : launcher minimaliste OLED aux couleurs de SABLAB

---

## 🎨 Design System

Toutes les applications partagent le thème **`SabkitTheme`** et l'identité visuelle **SABLAB** :

| Élément | Valeur |
|---|---|
| Fond | Noir pur `#000000` (optimisé OLED) |
| Accent | Or SABLAB `#D4AF37` |
| Style | Plat, arrondi, aéré, contours fins |

<p align="center">
  <img src="docs/design-assets/examples/03-ecran-mobile-sabbox.png" alt="Écran mobile SABBOX" width="32%" />
  <img src="docs/design-assets/examples/01-fondations.png" alt="Fondations du design system" width="32%" />
  <img src="docs/design-assets/examples/02-composants-et-etats.png" alt="Composants et états" width="32%" />
</p>

📘 Spécification complète : [`docs/design-system.md`](docs/design-system.md) · Planches et logos : [`docs/design-assets/`](docs/design-assets/README.md)

---

## 🚀 Démarrage rapide

### Prérequis

| Outil | Version |
|---|---|
| Android Studio | Ladybug (2024.2) ou plus récent |
| JDK | 17 ou 21 |
| Appareil Android | Android 10+ (API 29), débogage USB, Wi-Fi ADB ou Tailscale |

### Installation

```bash
git clone https://github.com/salimbenfarhat/SABKIT.git
cd SABKIT
```

Ouvrez le dossier racine `SABKIT` dans Android Studio. Les 7 modules sont chargés dans une seule fenêtre.

### Compilation

```bash
# Compiler toutes les applications
./gradlew assembleDebug

# Compiler une seule application
./gradlew :sabbox:assembleDebug

# Installer sur l'appareil connecté
./gradlew :sabbox:installDebug
```

### Clés API (SABBOX)

SABBOX demande une clé **Gemini** et/ou **Groq**. Ajoutez-les dans le fichier `local.properties` à la racine du projet. Ce fichier n'est jamais versionné.

```properties
GEMINI_API_KEY=votre_cle_gemini
GROQ_API_KEY=votre_cle_groq
```

> 🔑 Vous pouvez aussi saisir les clés dans l'écran **Paramètres** de l'application. Elles remplacent alors celles du build.

---

## 🏗️ Architecture

```text
SABKIT/
├── sabbox/          # :sabbox       Chatbox & orchestrateur IA
├── sabbrain/        # :sabbrain     Mémoire documentaire Markdown
├── sabbudget/       # :sabbudget    Budget personnel
├── sabshare/        # :sabshare     Frais partagés & prêts
├── sabnotes/        # :sabnotes     Notes rapides & vocales
├── sabprompter/     # :sabprompter  Téléprompteur vidéo
├── sabhome/         # :sabhome      Launcher Android
│   ├── app/         #   Code source du module Gradle
│   └── mockups/     #   Maquettes UI/UX (HTML / SVG)
├── docs/            # Design system, planches et logos SABLAB
├── gradle/          # Version catalog (libs.versions.toml) & wrapper
├── build.gradle.kts
└── settings.gradle.kts
```

**Stack technique :** Kotlin 2.2 · Jetpack Compose (Material 3) · AGP 9 · CameraX · Google Generative AI SDK · `ContentProvider` inter-applications · namespace `dev.sabkit.*`

---

## 🗺️ Roadmap

- [x] SABBOX : chat multi-fournisseurs, profils, historique, incognito, sauvegarde cloud
- [x] SABBRAIN : mémoire Markdown partagée
- [x] SABBUDGET, SABSHARE, SABNOTES, SABPROMPTER : premières versions
- [x] Design system unifié `SabkitTheme` et maquettes de toutes les applications
- [ ] SABHOME : launcher complet sur 4 écrans
- [ ] SABFORGE : serveur personnel (LLM local, RAG, Git)
- [ ] SABPLANNING, SABFLUX, SABKEYS, SABMAIL

---

## 🤝 Contribuer

Les contributions sont les bienvenues :

1. Forkez le dépôt et créez une branche (`git switch -c feat/ma-fonctionnalite`)
2. Respectez le [design system](docs/design-system.md) et le thème `SabkitTheme`
3. Écrivez des messages de commit au format [Conventional Commits](https://www.conventionalcommits.org/fr/) (`feat:`, `fix:`, `docs:`…)
4. Ouvrez une pull request avec une description et, pour les changements d'interface, des captures d'écran

---

## 📜 Licence

Distribué sous licence **MIT**.

<div align="center">
<br/>
<sub>Conçu par <b>SABLAB</b> · Digital Experience Laboratory</sub>
</div>
