# 🎮 Collection de Plugins Addictifs pour Minecraft

Une collection de 10 plugins super addictifs pour serveur Minecraft Paper 1.21.11!

## 📦 Plugins Inclus

### 1. 🎁 DailyRewards - Récompenses Journalières
Système de récompenses quotidiennes pour encourager les connexions régulières.

**Commandes:**
- `/daily` - Réclamer ta récompense journalière

**Fonctionnalités:**
- Série de connexions consécutives
- Récompenses qui augmentent avec la série
- Bonus spéciaux aux paliers (7, 14, 30 jours)
- Effets visuels et sonores

---

### 2. ⚔️ CustomEnchants - Enchantements Personnalisés
Enchantements uniques avec des effets spéciaux impressionnants!

**Enchantements disponibles:**
- **Vampire** - Vole la vie des ennemis
- **Foudre** - Chance d'invoquer la foudre
- **Poison** - Applique du poison
- **Gel** - Ralentit les ennemis
- **Exécution** - Dégâts bonus sur ennemis faibles
- **Explosif** - Explose les blocs
- **Auto-Fonte** - Fait fondre automatiquement les minerais
- **Veine** - Mine les minerais connectés

---

### 3. 🔥 KillStreak - Séries de Kills
Système de séries de kills avec récompenses progressives.

**Fonctionnalités:**
- Suivi des séries de kills
- Récompenses à chaque palier (3, 5, 7, 10, 15, 20+ kills)
- Annonces serveur pour les grosses séries
- Effets visuels spectaculaires
- Perte de série à la mort

**Paliers:**
- 3 kills: Vitesse I
- 5 kills: Force I + Pommes d'or
- 7 kills: Résistance I + Régénération II
- 10 kills: Pomme enchantée + Absorption II
- 15+ kills: Diamants, Émeraudes, Force II
- 20+ kills: Débris de Netherite

---

### 4. 🎲 LuckyBlocks - Blocs Chanceux
Blocs spéciaux qui donnent des récompenses ou événements aléatoires!

**Commandes:**
- `/luckyblock` ou `/lb` - Obtenir un Lucky Block

**Probabilités:**
- 5% - Très malchanceux (Wither, explosion)
- 10% - Malchanceux (Explosion, mobs, poison)
- 25% - Petite récompense (Fer, or, XP)
- 30% - Bonne récompense (Diamants, émeraudes)
- 20% - Excellente récompense (Diamants multiples)
- 10% - JACKPOT! (Netherite, élytres, items légendaires)

---

### 5. 📊 PlayerLeveling - Système de Niveaux RPG
Système de progression RPG avec niveaux et compétences.

**Commandes:**
- `/level` ou `/lvl` - Voir ton niveau
- `/skills` - Voir tes compétences

**Fonctionnalités:**
- Gain d'XP en minant et tuant des mobs
- Points de vie maximum augmentent avec le niveau
- Compétences débloquées aux niveaux 10, 20, 30
- Barre de progression XP en temps réel
- Effets visuels au level up

---

### 6. 📦 CustomCrates - Système de Caisses
Caisses à clés avec différents niveaux de rareté.

**Commandes:**
- `/crate <common|rare|epic|legendary>` - Obtenir une caisse
- `/key` - Obtenir une clé

**Types de caisses:**
- **Commune** (Coffre) - Fer, or
- **Rare** (Ender Chest) - Diamants, émeraudes, XP
- **Épique** (Barrel) - Diamants, pommes enchantées, livres
- **Légendaire** (Shulker Box) - Netherite, élytres, items légendaires

---

### 7. 🎯 ChallengesSystem - Système de Défis
Défis journaliers pour garder les joueurs engagés.

**Commandes:**
- `/challenges` ou `/defis` - Voir les défis

**Défis disponibles:**
- Mineur Dévoué - Miner 100 blocs → 5 diamants
- Chasseur - Tuer 50 monstres → 10 émeraudes
- Bûcheron - Couper 50 arbres → 3 pommes d'or
- Guerrier - Tuer 10 joueurs → 1 pomme enchantée

**Note:** Les défis se réinitialisent chaque jour!

---

### 8. 💀 BountyHunter - Primes sur Joueurs
Système de primes pour créer du PvP dynamique.

**Commandes:**
- `/bounty` - Voir les primes actives
- `/bounty <joueur> <montant>` - Placer une prime

**Fonctionnalités:**
- Placer des primes sur d'autres joueurs
- Récompenses en diamants et émeraudes
- Annonces serveur pour les primes
- Coût: 1 diamant = 100$ de prime

---

### 9. 🏟️ MobArena - Arène de Survie
Arène avec vagues progressives de monstres.

**Commandes:**
- `/arena join` - Rejoindre l'arène
- `/arena leave` - Quitter l'arène
- `/arena start` - Démarrer l'arène (admin)

**Fonctionnalités:**
- Vagues infinies de difficulté croissante
- Nouveaux types de mobs à partir de la vague 3, 5, 7, 10
- Récompenses par vague (diamants, émeraudes)
- Classement des joueurs par vagues atteintes

---

### 10. 💰 EconomyBoost - Économie Améliorée
Système d'économie avec métiers et boutique.

**Commandes:**
- `/money` ou `/balance` - Voir ton argent
- `/job [métier]` - Choisir/voir les métiers
- `/shop` - Ouvrir la boutique
- `/pay <joueur> <montant>` - Envoyer de l'argent

**Métiers disponibles:**
- ⛏ **Mineur** - 5$ par minerai
- ⚔ **Chasseur** - 10$ par mob tué
- 🪓 **Bûcheron** - 3$ par bûche
- 🌾 **Fermier** - 2$ par récolte

**Boutique:**
- Diamants x5 - 500$
- Émeraudes x3 - 300$
- Pomme d'or x1 - 200$
- Pomme enchantée x1 - 1000$

---

## 🛠️ Installation

### Prérequis
- Java 21+
- Maven 3.8+
- Serveur Paper 1.21.11

### Compilation

```bash
# Cloner le repository
git clone https://github.com/williamdeclercq1504-dotcom/EvolvingPickaxePack.git
cd EvolvingPickaxePack

# Compiler tous les plugins
mvn clean package

# Les fichiers JAR seront dans les dossiers target/ de chaque plugin
```

### Installation sur le serveur

1. Copier les fichiers JAR de `*/target/*.jar` vers le dossier `plugins/` de votre serveur
2. Redémarrer le serveur
3. Les plugins se chargeront automatiquement!

---

## 🎨 Caractéristiques Communes

Tous les plugins incluent:
- ✅ Interface en français
- ✅ Messages colorés et formatés
- ✅ Effets visuels (particules, sons)
- ✅ Sauvegarde automatique des données
- ✅ Compatible Paper 1.21.11
- ✅ Optimisé pour les performances
- ✅ Aucune dépendance externe

---

## 🔧 Configuration

Chaque plugin génère automatiquement ses fichiers de configuration et de données dans `plugins/<NomDuPlugin>/`.

---

## 📝 Notes Importantes

- Les plugins sont conçus pour être addictifs et encourager l'engagement des joueurs
- Système de récompenses progressives pour garder les joueurs motivés
- Effets visuels et sonores pour une expérience immersive
- Annonces serveur pour créer une compétition amicale

---

## 🤝 Support

Pour toute question ou problème, ouvrir une issue sur GitHub.

---

## 📜 Licence

Ces plugins sont fournis tels quels pour usage sur serveur Minecraft privé.

---

## 🎯 Pourquoi ces plugins sont addictifs?

1. **Système de récompenses** - Gratification immédiate et progressive
2. **Objectifs clairs** - Défis et paliers à atteindre
3. **Compétition** - Classements et annonces publiques
4. **Progression** - Sens de croissance et d'amélioration
5. **Variété** - 10 systèmes différents pour ne jamais s'ennuyer
6. **Effets visuels** - Feedback satisfaisant à chaque action
7. **Rareté** - Items légendaires et moments JACKPOT
8. **Social** - Interactions entre joueurs (primes, économie)
9. **Réinitialisation** - Défis quotidiens pour revenir chaque jour
10. **Surprises** - Lucky Blocks et récompenses aléatoires

---

Bon jeu! 🎮🔥
