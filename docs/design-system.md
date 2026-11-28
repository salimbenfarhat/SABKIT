# SABKIT — Design System

Design system commun à toutes les applications SAB (SABBOX, SABHOME,
SABNOTES, SABPLANNING, SABFLUX, SABKEYS, SABMAIL).

> Objectif : une identité cohérente. Aucune app ne doit ressembler à un
> produit différent. Une seule famille visuelle.

---

## 1. Identité visuelle

| Élément | Choix | Pourquoi |
|---------|-------|----------|
| Ambiance | Sombre, profond, calme | C'est un cerveau, pas un réseau social |
| Accent | Violet électrique | Unique, mémorable, indépendant des GAFAM |
| Style | Flat, arrondi, aéré | Moderne, lisible sur mobile |
| Densité | Confortable | On passe du temps dessus, ça doit respirer |

---

## 2. Palette de couleurs

### Surfaces

| Token | Hex | Usage |
|-------|-----|-------|
| `bg` | `#0A0A0F` | Fond principal |
| `surface` | `#14141F` | Cartes, bulles, panneaux |
| `surface-elevated` | `#1E1E2E` | Dialogues, menus flottants |
| `surface-hover` | `#252538` | État pressé / survol |
| `border` | `#2A2A3C` | Séparateurs, bordures |

### Texte

| Token | Hex | Usage |
|-------|-----|-------|
| `text-primary` | `#F0F0F5` | Titres, texte principal |
| `text-secondary` | `#9090A8` | Sous-titres, placeholders |
| `text-muted` | `#5A5A72` | Texte désactivé, timestamps |

### Accent

| Token | Hex | Usage |
|-------|-----|-------|
| `accent` | `#7C5CFC` | Boutons, liens, actifs |
| `accent-hover` | `#9B7FFF` | Survol |
| `accent-soft` | `#7C5CFC20` | Fond de sélection, badges |
| `accent-text` | `#C4B5FF` | Texte sur fond accent |

### Sémantique

| Token | Hex | Usage |
|-------|-----|-------|
| `success` | `#34D399` | Succès, positif |
| `warning` | `#FBBF24` | Alerte |
| `error` | `#F87171` | Erreur, négatif |
| `info` | `#60A5FA` | Info neutre |

### Accents par satellite

| App | Couleur |
|-----|---------|
| SABBOX | `#7C5CFC` (violet) |
| SABHOME | `#7C5CFC` (violet) |
| SABNOTES | `#60A5FA` (bleu) |
| SABPLANNING | `#34D399` (vert) |
| SABFLUX | `#FBBF24` (or) |
| SABKEYS | `#F87171` (rouge doux) |
| SABMAIL | `#A78BFA` (violet clair) |

---

## 3. Typographie

Police : **Inter** (gratuite). Alternative mono : **JetBrains Mono**.

| Token | Taille | Poids | Usage |
|-------|--------|-------|-------|
| `display` | 28sp | Bold | Titre de page |
| `title` | 20sp | SemiBold | Titre de section |
| `heading` | 16sp | SemiBold | Titre de carte |
| `body` | 14sp | Regular | Texte principal |
| `caption` | 12sp | Regular | Métadonnées |
| `mono` | 13sp | Regular | Code, montants |

---

## 4. Espacement & Rayons

| Token | Valeur | Usage |
|-------|--------|-------|
| `space-xs` | 4dp | Éléments serrés |
| `space-sm` | 8dp | Padding boutons, gap |
| `space-md` | 16dp | Padding cartes, marge standard |
| `space-lg` | 24dp | Entre sections |
| `space-xl` | 32dp | Marges d'écran |
| `radius-sm` | 8dp | Boutons, inputs |
| `radius-md` | 12dp | Cartes, bulles |
| `radius-lg` | 16dp | Dialogues |
| `radius-full` | 999dp | Badges, avatars |

---

## 5. Composants

### Boutons

| Variante | Fond | Texte | Usage |
|----------|------|-------|-------|
| Primary | `accent` | blanc | Action principale |
| Secondary | `surface-elevated` | `text-primary` | Action secondaire |
| Ghost | transparent | `accent` | Lien, action discrète |
| Danger | `error` | blanc | Suppression |

### Carte
Fond `surface` · bordure `border` 1dp · rayon `radius-md` · padding `space-md`.

### Bulle de chat

| Rôle | Fond | Texte | Alignement |
|------|------|-------|-----------|
| Utilisateur | `accent` | blanc | Droite |
| SABBOX | `surface-elevated` | `text-primary` | Gauche |

### Input
Fond `surface` · bordure `border` (accent au focus) · rayon `radius-sm` · padding `space-sm`.

### Badge
Fond `accent-soft` · texte `accent-text` · rayon `radius-full` · padding 4dp 10dp.

### Bottom Navigation
Fond `bg` · actif `accent` · inactif `text-muted` · label `caption`.

---

## 6. Icônes

- **Material Symbols** (style outlined)
- Poids 400 par défaut, 600 pour les actives
- Taille 24dp standard, 20dp en liste dense

---

## 7. Motion

| Élément | Durée | Easing |
|---------|-------|--------|
| Transition d'écran | 250ms | Ease-out |
| Apparition de bulle | 200ms | Ease-out |
| Pressé bouton | 100ms | Ease-in-out |
| Loading skeleton | 1200ms loop | Linear |

---

## 8. Thème partagé

Source de vérité unique : `shared/src/main/kotlin/dev/sabkit/shared/theme/SabkitTheme.kt`.

Toutes les apps importent ce fichier. Changer une couleur ici met à jour
tout l'écosystème.

---

## 9. Règles non négociables

- **Jamais de blanc pur** — fond `#0A0A0F`, jamais `#FFFFFF`
- **Jamais de noir pur** — texte `#F0F0F5`, jamais `#000000`
- **Un seul accent visible par écran** — le violet guide l'œil
- **Coins toujours arrondis** — minimum 8dp
- **Paddings généreux** — minimum 16dp
- **Mode sombre uniquement** — pas de light mode
