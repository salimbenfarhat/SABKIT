# SABKIT — Design System

Design system commun à toutes les applications SAB (SABBOX, SABHOME,
SABNOTES, SABPLANNING, SABFLUX, SABKEYS, SABMAIL).

L’identité visuelle commune s’appuie sur le logo SABLAB et ses trois couleurs de marque.

Les [références visuelles SABLAB](design-assets/README.md) illustrent la palette,
la typographie, les composants et leur application sur des écrans SABBOX.

---

## 1. Identité visuelle

| Élément | Choix | Usage |
|---------|-------|-------|
| Ambiance | Sombre, nette et lumineuse | Surfaces noires, textes blancs et points d’attention dorés |
| Accent | Or SABLAB | Action principale, sélection et focus |
| Style | Plat, arrondi, aéré | Aplats, contours fins et hiérarchie typographique |
| Densité | Confortable | Espaces généreux et lecture facile sur mobile |

### Logo SABLAB

| Fond | Variante recommandée |
|------|-----------------------|
| Noir | Blanc sur noir ou or sur fond transparent |
| Blanc | Noir sur blanc ou noir sur fond transparent |
| Or | Noir sur or ou noir sur fond transparent |

Utiliser les PNG fournis avec leurs proportions d’origine. Sur les supports
clairs, la variante or sur blanc peut servir de signature graphique lorsque la
mention « Digital Experience Laboratory » reste lisible. Pour les petites tailles,
préférer la variante noire sur blanc. Vérifier le contraste des variantes
transparentes sur leur fond réel.

---

## 2. Palette de couleurs

### Couleurs de marque

| Token | Hex | Usage |
|-------|-----|-------|
| `brand-black` | `#000000` | Fond principal du thème sombre et texte sur or |
| `brand-white` | `#FFFFFF` | Texte principal sur fond sombre et fond des supports clairs |
| `brand-gold` | `#D4AF37` | Or exact du logo, actions principales, sélection et focus |

### Surfaces et texte

| Token | Hex | Usage |
|-------|-----|-------|
| `bg` | `#000000` | Fond principal |
| `surface` | `#121212` | Cartes, bulles et panneaux |
| `surface-elevated` | `#1C1C1C` | Dialogues et menus flottants |
| `surface-hover` | `#282828` | Survol ou pression sur une surface neutre |
| `border` | `#353535` | Séparateurs et bordures décoratives |
| `border-control` | `#767676` | Contour des champs et des contrôles |
| `text-primary` | `#FFFFFF` | Titres et texte principal |
| `text-secondary` | `#CCCCCC` | Sous-titres et texte d’aide |
| `text-muted` | `#A3A3A3` | Métadonnées et navigation inactive |

### Accent

| Token | Hex | Usage |
|-------|-----|-------|
| `accent` | `#D4AF37` | Actions principales et focus |
| `accent-hover` | `#E7C65D` | Survol d’une action principale |
| `accent-soft` | `#30270F` | Fond de sélection et badges |
| `accent-text` | `#D4AF37` | Liens sur fond sombre et texte des badges |
| `on-accent` | `#000000` | Texte et icônes sur aplat or |

Le noir sur l’or offre un contraste d’environ 9,99:1. L’or sur blanc
offre environ 2,10:1. Sur fond blanc, utiliser le noir pour les textes,
les liens et les icônes fonctionnelles. Réserver l’or de marque aux aplats
avec texte noir et aux éléments décoratifs.

### États et applications

Toutes les applications SAB partagent l’accent or. Le nom et l’icône
identifient chaque application.

| État | Traitement |
|------|------------|
| Succès | Coche et libellé « Réussi » en blanc |
| Avertissement | Triangle et libellé « Attention » en or sur fond sombre |
| Erreur | Icône d’erreur et message explicite en blanc, bordure visible pour un champ invalide |
| Information | Icône d’information et libellé en blanc |

---

## 3. Typographie

**Manrope** donne aux titres un dessin géométrique qui reprend les formes
rondes du logo. **Inter** garde les textes d’interface lisibles à petite taille.
**JetBrains Mono** reste la police des contenus à chasse fixe.

| Token | Police | Taille / interligne | Graisse | Usage |
|-------|--------|----------------------|---------|-------|
| `display` | Manrope | 32 / 38sp | 800 | Titre de page |
| `title` | Manrope | 24 / 30sp | 700 | Titre de section |
| `heading` | Manrope | 18 / 24sp | 700 | Titre de carte |
| `body` | Inter | 16 / 24sp | 400 | Texte principal |
| `caption` | Inter | 12 / 16sp | 500 | Métadonnées et labels courts |
| `mono` | JetBrains Mono | 13 / 18sp | 400 | Code et données à aligner |

Utiliser des titres blancs sur fond sombre. L’éclat vient du contraste,
des aplats or et de l’espace autour des titres. Préférer une casse naturelle
et un texte sans halo, ombre ni dégradé. En cas d’indisponibilité des polices,
utiliser la sans-serif système pour Manrope et Inter, et la monospace système
pour JetBrains Mono.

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
| Primary | `accent` | `on-accent` | Action principale |
| Secondary | `surface-elevated` | `text-primary` | Action secondaire |
| Ghost | transparent | `accent-text` | Lien, action discrète |
| Danger | `surface-elevated` | `text-primary` | Action destructive avec icône et libellé explicite, par exemple « Supprimer » |

### Carte
Fond `surface` · bordure `border` 1dp · rayon `radius-md` · padding `space-md`.

### Bulle de chat

| Rôle | Fond | Texte | Alignement |
|------|------|-------|-----------|
| Utilisateur | `accent` | `on-accent` | Droite |
| SABBOX | `surface-elevated` | `text-primary` | Gauche |

### Input
Fond `surface` · bordure `border-control` (contour `accent` de 2dp au focus) · rayon `radius-sm` · padding `space-sm`.

### Badge
Fond `accent-soft` · texte `accent-text` · rayon `radius-full` · padding 4dp 10dp.

### Bottom Navigation
Fond `bg` · actif `accent` avec icône et libellé mis en évidence · inactif `text-muted` · label `caption`.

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

Le thème commun est défini dans `shared/src/main/kotlin/dev/sabkit/shared/theme/SabkitTheme.kt`.
Pour appliquer cette charte dans les applications, reporter les tokens de couleur
et les styles typographiques dans ce thème partagé. Utiliser les rôles du thème
dans les composants pour que toutes les applications bénéficient des mêmes choix.

---

## 9. Règles non négociables

- Les applications utilisent le thème sombre. Le blanc est aussi un fond prévu pour les supports de marque clairs.
- L’or est l’unique accent de marque. Réserver ses aplats aux actions principales et aux sélections.
- Utiliser du texte et des icônes noirs sur fond or.
- Indiquer les erreurs, avertissements et sélections par un libellé, une icône ou un autre repère visuel en plus de la couleur.
- Viser au moins 4,5:1 pour le texte courant, et 3:1 pour le grand texte et les contours des contrôles nécessaires à leur identification.
- Utiliser un rayon d’au moins 8dp et un padding de 16dp ou plus pour les cartes et les sections.
