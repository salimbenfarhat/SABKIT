# SABKIT — Second Cerveau Personnel, Souverain & Open-Source

Un écosystème d'applications Android et serveur formant un assistant personnel complet, privé et modulaire. Aucune dépendance à un seul fournisseur, données conservées chez l'utilisateur et validation humaine permanente.

---

## 📱 Composants du Système

| Module | Type | Rôle | État |
|--------|------|------|------|
| **SABBOX** | Android App (`/sabbox`) | Chatbox centrale, orchestrateur conversationnel, sélecteur de profils & modèles | 🟢 Actif (v0.1) |
| **SABBRAIN** | Android App/Lib (`/sabbrain`) | Base documentaire Markdown, mémoire longue (racine, savoir, milieu) | 🟢 Actif (v0.1) |
| **SABHOME** | Android App (`/sabhome`) | Launcher Android customisé sur-mesure (4 écrans) | 🔵 En cours |
| **SABFORGE** | VPS Server (`/sabforge`) | Serveur personnel : LLM, RAG, dépôt Git, atelier de dev | 🔵 Planifié |
| **SABNOTES** | Android Satellite | Notes, capture rapide, inbox (pont MCP) | 🔵 Planifié |
| **SABPLANNING** | Android Satellite | Agenda, réveils, organisation (pont MCP) | 🔵 Planifié |
| **SABFLUX** | Android Satellite | Finances, suivi d'investissements (pont MCP) | 🔵 Planifié |
| **SABKEYS** | Android Satellite | Coffre-fort de mots de passe sécurisé (pont MCP) | 🔵 Planifié |
| **SABMAIL** | Android Satellite | Messagerie multi-comptes souveraine (pont MCP) | 🔵 Planifié |

---

## 🛠️ Fonctionnalités Implémentées (SABBOX & SABBRAIN)

- 🎨 **Design System SABLAB** : Fond noir pur (`#000000`), accent Or SABLAB (`#D4AF37`), typographie et composants épurés.
- 👤 **Gestion des Profils & Personas** : Multi-profils avec System Prompts personnalisés (Développeur, Rédacteur, PM...).
- 📜 **Historique & Multi-Sessions** : Tiroir latéral (Drawer), recherche textuelle, titrage automatique et persistance des chats.
- 🕵️ **Mode Incognito / Éphémère** : Session de chat sans aucune trace ni persistance locale sur disque.
- 💾 **Sauvegarde & Restauration** : Export local `.sabbox` / JSON et synchronisation Cloud (Google Drive, OneDrive, pCloud, Dropbox).
- 🧠 **Lecteur SABBRAIN Markdown** : Chargement et catégorisation des fichiers Markdown (`racine`, `savoir`, `milieu`).
- ⚡ **Multi-Providers IA** : Intégration dynamique de Gemini (`gemini-2.5-flash`) et Groq (`llama-3.3-70b-versatile`).

---

## 🏗️ Structure du Projet Multi-Modules (Android Studio)

Le projet s'ouvre dans une seule et même fenêtre Android Studio en chargeant le dossier racine `SABKIT` :

```text
📁 SABKIT/
 ├── 📁 sabbox/        # Application Chatbox & Orchestrateur (module :sabbox)
 ├── 📁 sabbrain/      # Base documentaire & Mémoire Markdown (module :sabbrain)
 ├── 📁 docs/          # Specifications, Architecture & Design System
 ├── build.gradle.kts  # Gradle Root Build File
 └── settings.gradle.kts # Gradle Multi-Module Settings
```

---

## 🚀 Prérequis & Compilation

- Android Studio Ladybug / ME / 2024.2+ (avec JDK 17/21).
- Un téléphone Android 10+ (débogage USB / Wi-Fi via ADB ou Tailscale).

```bash
# Compilation et assemblage de tous les modules
./gradlew :sabbox:assembleDebug :sabbrain:assembleDebug
```

---

## 📜 Licence

MIT — Voir LICENSE
