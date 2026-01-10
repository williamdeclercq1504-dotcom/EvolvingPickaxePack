# 🎮 EvolvingPickaxePack - Innovative Minecraft Plugin Suite

Une collection de plugins innovants et addictifs pour serveur Minecraft Paper 1.21.11

## 📦 Plugins Inclus

### 1. 🔨 EvolvingPickaxe
Une pioche qui évolue avec l'expérience et débloque des capacités incroyables!

**Fonctionnalités:**
- ✨ Système de niveaux et d'XP (gagne de l'XP en minant)
- 🎯 10 capacités uniques à débloquer:
  - **Auto-Smelt** (Niveau 5): Fond automatiquement les minerais
  - **Vein Miner** (Niveau 10): Mine les filons entiers (32 blocs max)
  - **Fortune Boost** (Niveau 15): Augmente le niveau de Fortune
  - **Eternal Haste** (Niveau 20): Hâte II permanent
  - **Cave Vision** (Niveau 25): Vision nocturne dans les mines
  - **Treasure Hunter** (Niveau 30): Chance de trouver des trésors rares
  - **Reinforced** (Niveau 35): La pioche ne perd jamais de durabilité
  - **Explosive Mining** (Niveau 40): Mine une zone 3x3x3
  - **Efficiency Master** (Niveau 45): Minage instantané
  - **Ore Vision** (Niveau 50): Voir les minerais à travers les murs
- 📊 Statistiques détaillées et barre de progression
- 🎨 Évolution visuelle avec les custom model data

**Commandes:**
- `/pickaxe` - Voir les stats de ta pioche
- `/givepickaxe [joueur]` - Obtenir/donner une pioche évolutive

### 2. ⚔️ QuestSystem
Système de quêtes journalières et hebdomadaires pour garder les joueurs engagés!

**Fonctionnalités:**
- 📅 Quêtes quotidiennes (3 par jour)
- 📆 Quêtes hebdomadaires (défis plus difficiles)
- 🎯 Catégories variées:
  - Minage (collecte de minerais, blocs)
  - Combat (élimination de monstres)
  - Exploration (voyage, découverte de structures)
  - Construction
  - Agriculture
- 🎁 Récompenses généreuses:
  - Diamants, émeraudes
  - Fioles d'expérience
  - Objets rares (netherite, etc.)
- 📊 Suivi de progression en temps réel
- 🔄 Réinitialisation automatique des quêtes

**Commandes:**
- `/quests` - Voir tes quêtes actives
- `/questadmin <reload|reset>` - Administration des quêtes

### 3. 📈 PlayerProgression
Système de compétences RPG avec arbre de talents!

**Fonctionnalités:**
- ⛏️ **Compétence Minage**: 
  - Gagne de l'XP en minant
  - +2% de vitesse de minage par niveau
  - Bonus de Hâte automatique
  
- ⚔️ **Compétence Combat**:
  - Gagne de l'XP en tuant des monstres
  - +5% de dégâts par niveau
  - XP bonus pour les boss (Dragon, Wither)
  
- ✈️ **Compétence Exploration**:
  - Gagne de l'XP en voyageant
  - +1% de vitesse de déplacement par niveau
  - Bonus de rapidité automatique

- 📊 Système de progression exponentielle
- 🎊 Effets visuels et sonores à chaque niveau
- 💪 Bonus passifs qui s'accumulent

**Commandes:**
- `/skills` - Voir toutes tes compétences
- `/skillup <skill>` - Améliorer une compétence

### 4. ⚡ CustomEvents
Événements aléatoires sur le serveur pour créer de l'excitation!

**Fonctionnalités:**
- 🌠 **Chute de Météorite**:
  - Apparaît aléatoirement près des joueurs
  - Crée un cratère rempli de minerais rares
  - Ancient Debris, diamants, émeraudes
  - Effets visuels et sonores spectaculaires
  
- 💰 **Gobelin Trésorier**:
  - Spawne près des joueurs
  - Très rapide (Speed II)
  - Lâche des récompenses massives si tué rapidement
  - 5 diamants, 8 émeraudes, 10 lingots d'or, 10 fioles d'XP
  
- ⛏️ **Rush Minier**:
  - Hâte III pour tous les joueurs
  - Récompenses de minage doublées
  - Dure 5 minutes
  - Broadcast serveur

**Commandes:**
- `/events` - Voir les événements actifs
- `/triggerevent <meteorite|goblin|mining_rush>` - Déclencher un événement (admin)

## 🚀 Installation

1. **Prérequis:**
   - Serveur Paper 1.21+ (compatible 1.21.11)
   - Java 21+
   - Maven 3.9+ (pour compiler)

2. **Compilation:**
   ```bash
   mvn clean package
   ```
   
   **Note**: La compilation nécessite une connexion Internet pour télécharger l'API Paper. Si vous avez des erreurs de connexion, assurez-vous que le repository Paper est accessible depuis votre réseau.

3. **Installation:**
   - Copie les fichiers JAR du dossier `target/` de chaque plugin:
     - `EvolvingPickaxe/target/EvolvingPickaxe.jar`
     - `QuestSystem/target/QuestSystem.jar`
     - `PlayerProgression/target/PlayerProgression.jar`
     - `CustomEvents/target/CustomEvents.jar`
   - Place-les dans le dossier `plugins/` de ton serveur Paper
   - Redémarre le serveur
   - Les fichiers de configuration seront générés automatiquement

4. **Resource Pack:**
   - Les fichiers `EvolvingPickaxePack.zip` et `EvolvingPickaxePack2.zip` contiennent les textures et modèles
   - Active le resource pack sur ton client Minecraft
   - Ou configure le `server.properties` pour forcer le resource pack:
     ```properties
     resource-pack=<URL_de_ton_resource_pack>
     require-resource-pack=true
     ```

## ⚙️ Configuration

Chaque plugin génère un fichier `config.yml` dans `plugins/<PluginName>/`.

### Exemple de configuration EvolvingPickaxe:
```yaml
# XP multiplier
xp-multiplier: 1.0

# Enable visual effects
effects-enabled: true

# Max pickaxe level
max-level: 100
```

## 🎮 Gameplay

### Boucle Addictive
1. **Démarrage**: Les joueurs reçoivent une pioche évolutive
2. **Minage**: Gagner de l'XP et des niveaux sur la pioche
3. **Déblocage**: Nouvelles capacités toutes les 5 niveaux
4. **Quêtes**: 3 quêtes quotidiennes pour des récompenses
5. **Progression**: Monter en niveau dans 3 compétences différentes
6. **Événements**: Événements aléatoires toutes les 10-30 minutes
7. **Récompenses**: Objets rares, XP, argent
8. **Répétition**: Envie de continuer pour débloquer plus!

### Synergies Entre Plugins
- La pioche évolutive aide à compléter les quêtes de minage
- Les compétences améliorent l'efficacité globale
- Les événements donnent des boost temporaires
- Tout contribue à une progression satisfaisante

## 🔧 Commandes Utiles

**Joueur:**
- `/pickaxe` - Stats de la pioche
- `/quests` - Quêtes actives
- `/skills` - Compétences du joueur
- `/events` - Événements en cours

**Admin:**
- `/givepickaxe <joueur>` - Donner une pioche
- `/questadmin reload` - Recharger les quêtes
- `/triggerevent <type>` - Lancer un événement

## 📊 Statistiques et Feedback

Le système utilise de nombreux éléments de feedback pour garder les joueurs engagés:

- 🎊 **Effets visuels**: Particules à chaque action importante
- 🔊 **Sons**: Retour audio pour les niveaux, quêtes, etc.
- 💬 **Messages**: Notifications claires et colorées
- 📈 **Barres de progression**: Visualisation de la progression
- 🏆 **Récompenses**: Items, XP, argent

## 🛠️ Technologies

- **Platform**: Paper API 1.21.1
- **Language**: Java 21
- **Build Tool**: Maven
- **Architecture**: Multi-module project

## 📝 License

Créé par WilliamDeclercq pour un serveur Minecraft innovant et addictif!

## 🤝 Support

Pour des questions ou des bugs, ouvre une issue sur GitHub.

---

**Note**: Ces plugins sont conçus pour fonctionner ensemble mais peuvent aussi être utilisés indépendamment. Chaque plugin ajoute une couche d'engagement et de progression pour créer une expérience de jeu inoubliable!

## 🎯 Roadmap Future

Idées pour de futures fonctionnalités:
- Intégration avec economy plugins (Vault)
- GUI interactives pour les compétences
- Plus d'événements (Blood Moon, King of the Hill)
- Classements et leaderboards
- Achats de bonus avec l'argent des quêtes
- Système de guildes avec bonus collectifs
