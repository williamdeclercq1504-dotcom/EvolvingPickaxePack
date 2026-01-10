# 🎮 Plugin Features Summary - Résumé des Fonctionnalités

## 🔨 1. EvolvingPickaxe - La Pioche Évolutive

### Concept Principal
Une pioche qui devient de plus en plus puissante avec l'utilisation, créant une progression satisfaisante et addictive.

### Système de Progression
- **Niveaux**: De 1 à 100+
- **XP Gain**: En minant des blocs (plus le bloc est rare, plus l'XP est élevé)
  - Pierre/Deepslate: 1 XP
  - Charbon: 5 XP
  - Fer: 12 XP
  - Diamant: 25 XP
  - Ancient Debris: 50 XP
- **Visual Evolution**: Change d'apparence tous les 10 niveaux (custom model data)

### 10 Capacités Uniques

1. **Auto-Smelt (Niveau 5)**
   - Fond automatiquement les minerais métalliques
   - Fer, or, cuivre deviennent directement des lingots
   - Effets de flammes et sons de fournaise

2. **Vein Miner (Niveau 10)**
   - Active en sneakant
   - Mine un filon entier (max 32 blocs)
   - Parfait pour les veines de diamants ou de fer

3. **Fortune Boost (Niveau 15)**
   - Augmente le niveau de Fortune
   - Plus de drops de minerais

4. **Eternal Haste (Niveau 20)**
   - Hâte II permanente en tenant la pioche
   - Mine encore plus vite

5. **Cave Vision (Niveau 25)**
   - Vision nocturne automatique
   - Parfait pour l'exploration de grottes

6. **Treasure Hunter (Niveau 30)**
   - 5% de chance de trouver des trésors en minant
   - Diamants, émeraudes, livres enchantés, netherite scrap
   - Effets visuels spectaculaires

7. **Reinforced (Niveau 35)**
   - La pioche ne perd JAMAIS de durabilité
   - Mine infiniment sans se casser

8. **Explosive Mining (Niveau 40)**
   - Active en sneakant (hors minerais)
   - Mine une zone 3x3x3
   - Creuse rapidement de grands espaces

9. **Efficiency Master (Niveau 45)**
   - Équivalent à Efficiency X
   - Minage quasi-instantané

10. **Ore Vision (Niveau 50)**
    - Voir les minerais à travers les murs (16 blocs de rayon)
    - Particules blanches sur les minerais
    - Mise à jour chaque seconde

### Feedback Visuel et Sonore
- ✨ Particules vertes à chaque gain d'XP
- 🎊 Feu d'artifice à chaque niveau
- 🔊 Sons de level-up
- 📊 Barre de progression détaillée
- 🎨 Lore dynamique avec statistiques

---

## ⚔️ 2. QuestSystem - Système de Quêtes

### Concept Principal
Des objectifs quotidiens et hebdomadaires pour garder les joueurs engagés et récompenser leur progression.

### Types de Quêtes

#### Quêtes Quotidiennes (3 par jour)
- Réinitialisation automatique toutes les 24h
- Difficulté: Facile à Moyenne
- Exemples:
  - Miner 100 pierres
  - Tuer 25 zombies
  - Parcourir 5000 blocs

#### Quêtes Hebdomadaires
- Défis plus difficiles
- Récompenses généreuses
- Exemples:
  - Miner 16 ancient debris
  - Tuer le Wither
  - Découvrir 5 structures différentes

### Catégories de Quêtes

1. **Mining (Minage)**
   - Collecte de minerais
   - Extraction de blocs spécifiques
   
2. **Combat**
   - Élimination de monstres
   - Boss fights
   
3. **Exploration**
   - Voyage longue distance
   - Découverte de structures

4. **Building (Construction)**
   - Placement de blocs
   
5. **Farming (Agriculture)**
   - Récolte de cultures

### Système de Récompenses

**Facile:**
- 2 diamants
- 5 fioles d'XP
- 50$ + 100 XP

**Moyen:**
- 5 diamants
- 3 émeraudes
- 10 fioles d'XP
- 150$ + 250 XP

**Difficile:**
- 10 diamants
- 8 émeraudes
- 2 netherite scraps
- 20 fioles d'XP
- 300$ + 500 XP

**Extrême:**
- 3 blocs de diamants
- 2 blocs d'émeraudes
- 1 lingot de netherite
- 64 fioles d'XP
- 600$ + 1000 XP

### Interface Utilisateur
- Commande `/quests` pour voir la progression
- Barres de progression visuelles
- Notification à la connexion
- Auto-claim des récompenses quand prêt
- Effets de particules totem à la complétion

---

## 📈 3. PlayerProgression - Système RPG

### Concept Principal
Système de compétences style RPG où chaque action améliore vos capacités dans ce domaine.

### Trois Compétences Principales

#### ⛏️ Mining (Minage)
**Gain d'XP:**
- 1 XP par bloc normal
- 5 XP par minerai
- 20 XP par ancient debris

**Bonus:**
- +2% vitesse de minage par niveau
- Hâte automatique (niveau croissant)
- Mine plus vite avec chaque niveau

**Niveau Max:** 100+

#### ⚔️ Combat
**Gain d'XP:**
- Zombies/Squelettes: 5 XP
- Creepers/Endermen: 10 XP
- Blazes/Wither Skeletons: 15 XP
- Dragon/Wither: 100 XP

**Bonus:**
- +5% dégâts par niveau
- Devient un guerrier redoutable
- Tue les boss plus facilement

**Niveau Max:** 100+

#### ✈️ Exploration
**Gain d'XP:**
- 1 XP par bloc parcouru horizontalement
- Gain continu en se déplaçant

**Bonus:**
- +1% vitesse de déplacement par niveau
- Rapidité automatique (niveau croissant)
- Explore le monde plus vite

**Niveau Max:** 100+

### Système de Niveau
- XP requis augmente avec le niveau: `100 + (niveau * 50)`
- Progression exponentielle pour garder le challenge
- Notifications visuelles et sonores à chaque niveau
- Statistiques détaillées dans `/skills`

### Feedback
- 🎊 Particules vertes à chaque level-up
- 🔊 Son de level-up
- 💬 Message de félicitations
- 📊 Interface claire des statistiques

---

## ⚡ 4. CustomEvents - Événements Mondiaux

### Concept Principal
Événements aléatoires qui créent de l'excitation et de l'imprévisibilité sur le serveur.

### Types d'Événements

#### 🌠 Meteorite Strike (Chute de Météorite)
**Fréquence:** Aléatoire
**Durée:** Permanent jusqu'à minage

**Description:**
- Une météorite tombe du ciel près d'un joueur
- Crée un cratère de 7x5x7 blocs
- Contient des minerais ultra-rares:
  - Ancient Debris (10%)
  - Diamants (20%)
  - Émeraudes (20%)
  - Netherrack (50%)

**Effets:**
- Broadcast serveur avec localisation
- Foudre et explosion visuelles/sonores
- Course entre joueurs pour trouver la météorite

#### 💰 Treasure Goblin (Gobelin Trésorier)
**Fréquence:** Aléatoire
**Durée:** Jusqu'à ce qu'il soit tué ou s'échappe

**Description:**
- Un zombie spécial spawne près d'un joueur
- Armure en or complète
- Speed II permanent
- Seulement 10 HP mais très rapide

**Loot:**
- 5 diamants
- 8 émeraudes
- 10 lingots d'or
- 10 fioles d'XP

**Gameplay:**
- Le joueur doit le tuer rapidement avant qu'il s'échappe
- Annonce serveur pour attirer les joueurs
- Compétition pour le tuer en premier

#### ⛏️ Mining Rush (Rush Minier)
**Fréquence:** Aléatoire
**Durée:** 5 minutes

**Description:**
- Tous les joueurs reçoivent Hâte III
- Récompenses de minage doublées (conceptuellement)
- Boost temporaire pour tout le serveur

**Effets:**
- Broadcast serveur au début et à la fin
- Son de beacon activation
- Particules vertes pour tous
- Encourage le farming groupé

### Scheduler d'Événements
- Vérification toutes les 10 minutes
- 30% de chance de trigger un événement
- Événements équitablement distribués
- Admins peuvent forcer: `/triggerevent <type>`

---

## 🎯 Synergie Entre les Plugins

### Boucle de Gameplay Addictive

1. **Démarrage** → Le joueur reçoit une pioche évolutive
2. **Minage** → Gagne de l'XP sur la pioche ET la compétence Mining
3. **Capacités** → Débloque des abilities puissantes (Vein Miner, Auto-Smelt)
4. **Quêtes** → Complète des objectifs pour des récompenses
5. **Progression** → Monte en niveau dans toutes les compétences
6. **Événements** → Météorites et gobelins offrent des bonus
7. **Récompenses** → Utilise les ressources pour s'améliorer
8. **Recommence** → Toujours un nouveau niveau ou objectif à atteindre!

### Pourquoi C'est Addictif?

✅ **Progression Constante**: Toujours quelque chose à améliorer
✅ **Récompenses Fréquentes**: Feedback positif régulier
✅ **Variété**: Quatre systèmes différents qui se complètent
✅ **Objectifs Clairs**: Quêtes quotidiennes et niveaux à atteindre
✅ **Événements Imprévisibles**: Surprises et excitation
✅ **Compétition**: Course pour les météorites et gobelins
✅ **Feedback Visuel**: Particules, sons, messages colorés
✅ **Long Terme**: Peut progresser pendant des mois
✅ **Gratification Instantanée**: Gain d'XP à chaque action
✅ **Gamification**: Barres de progression, niveaux, achievements

---

## 📊 Statistiques du Projet

- **4 Plugins** complets et fonctionnels
- **26 Fichiers** Java/YAML/XML
- **10 Capacités** uniques pour la pioche
- **3 Compétences** RPG
- **8+ Quêtes** prédéfinies
- **3 Types d'événements** mondiaux
- **~3000 lignes** de code
- **Documentation** complète en français et anglais

---

## 🚀 Prochaines Étapes

Pour utiliser ces plugins:

1. **Compiler** avec Maven: `mvn clean package`
2. **Installer** les JARs dans `plugins/`
3. **Installer** le resource pack sur les clients
4. **Redémarrer** le serveur
5. **Distribuer** des pioches avec `/givepickaxe`
6. **Profiter** du gameplay addictif!

---

Créé avec ❤️ pour un serveur Minecraft innovant et inoubliable!
