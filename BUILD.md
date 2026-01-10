# 🔧 Build Instructions / Instructions de Compilation

## English

### Prerequisites
- Java 21 or higher
- Maven 3.9 or higher
- Active internet connection (to download Paper API)

### Building the Plugins

1. **Clone the repository:**
   ```bash
   git clone https://github.com/williamdeclercq1504-dotcom/EvolvingPickaxePack.git
   cd EvolvingPickaxePack
   ```

2. **Build all plugins:**
   ```bash
   mvn clean package
   ```

3. **Build individual plugin:**
   ```bash
   # For EvolvingPickaxe only
   mvn clean package -pl EvolvingPickaxe
   
   # For QuestSystem only
   mvn clean package -pl QuestSystem
   
   # For PlayerProgression only
   mvn clean package -pl PlayerProgression
   
   # For CustomEvents only
   mvn clean package -pl CustomEvents
   ```

4. **Find compiled JARs:**
   After successful build, JAR files will be located in:
   - `EvolvingPickaxe/target/EvolvingPickaxe.jar`
   - `QuestSystem/target/QuestSystem.jar`
   - `PlayerProgression/target/PlayerProgression.jar`
   - `CustomEvents/target/CustomEvents.jar`

### Installation

1. Copy all JAR files to your Paper server's `plugins/` directory
2. Copy the resource pack files to your client or configure server-side resource pack
3. Restart your server
4. Enjoy the new addictive gameplay!

### Troubleshooting

**Error: Could not resolve Paper API dependency**
- Make sure you have internet connection
- Check that `https://repo.papermc.io` is accessible from your network
- Try clearing Maven cache: `rm -rf ~/.m2/repository/io/papermc`

**Error: Java version mismatch**
- Ensure you're using Java 21 or higher: `java -version`
- Update your `JAVA_HOME` environment variable if needed

**Compilation succeeds but plugins don't load**
- Make sure you're running Paper 1.21 or higher (not Spigot or Bukkit)
- Check server console logs for detailed error messages
- Verify Java version on server matches compilation version

---

## Français

### Prérequis
- Java 21 ou supérieur
- Maven 3.9 ou supérieur
- Connexion Internet active (pour télécharger l'API Paper)

### Compilation des Plugins

1. **Cloner le repository:**
   ```bash
   git clone https://github.com/williamdeclercq1504-dotcom/EvolvingPickaxePack.git
   cd EvolvingPickaxePack
   ```

2. **Compiler tous les plugins:**
   ```bash
   mvn clean package
   ```

3. **Compiler un plugin individuel:**
   ```bash
   # Pour EvolvingPickaxe seulement
   mvn clean package -pl EvolvingPickaxe
   
   # Pour QuestSystem seulement
   mvn clean package -pl QuestSystem
   
   # Pour PlayerProgression seulement
   mvn clean package -pl PlayerProgression
   
   # Pour CustomEvents seulement
   mvn clean package -pl CustomEvents
   ```

4. **Trouver les fichiers JAR compilés:**
   Après une compilation réussie, les fichiers JAR seront dans:
   - `EvolvingPickaxe/target/EvolvingPickaxe.jar`
   - `QuestSystem/target/QuestSystem.jar`
   - `PlayerProgression/target/PlayerProgression.jar`
   - `CustomEvents/target/CustomEvents.jar`

### Installation

1. Copie tous les fichiers JAR dans le dossier `plugins/` de ton serveur Paper
2. Copie les fichiers resource pack sur ton client ou configure le resource pack côté serveur
3. Redémarre le serveur
4. Profite du nouveau gameplay addictif!

### Dépannage

**Erreur: Impossible de résoudre la dépendance Paper API**
- Assure-toi d'avoir une connexion Internet
- Vérifie que `https://repo.papermc.io` est accessible depuis ton réseau
- Essaie de vider le cache Maven: `rm -rf ~/.m2/repository/io/papermc`

**Erreur: Version Java incompatible**
- Assure-toi d'utiliser Java 21 ou supérieur: `java -version`
- Mets à jour ta variable d'environnement `JAVA_HOME` si nécessaire

**La compilation réussit mais les plugins ne se chargent pas**
- Assure-toi d'utiliser Paper 1.21 ou supérieur (pas Spigot ou Bukkit)
- Vérifie les logs de la console du serveur pour des messages d'erreur détaillés
- Vérifie que la version Java du serveur correspond à celle de la compilation

## Project Structure / Structure du Projet

```
EvolvingPickaxePack/
├── pom.xml                          # Parent Maven configuration
├── README.md                        # Main documentation
├── BUILD.md                         # This file
├── .gitignore                       # Git ignore rules
├── EvolvingPickaxePack.zip         # Resource pack (textures)
├── EvolvingPickaxePack2.zip        # Resource pack (models)
│
├── EvolvingPickaxe/                # Plugin 1: Evolving Pickaxe
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/williamdeclercq/evolvingpickaxe/
│       │   ├── EvolvingPickaxePlugin.java
│       │   ├── models/
│       │   ├── managers/
│       │   ├── listeners/
│       │   └── commands/
│       └── resources/
│           └── plugin.yml
│
├── QuestSystem/                    # Plugin 2: Quest System
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/williamdeclercq/questsystem/
│       └── resources/
│           └── plugin.yml
│
├── PlayerProgression/              # Plugin 3: Player Progression
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/williamdeclercq/playerprogression/
│       └── resources/
│           └── plugin.yml
│
└── CustomEvents/                   # Plugin 4: Custom Events
    ├── pom.xml
    └── src/main/
        ├── java/com/williamdeclercq/customevents/
        └── resources/
            └── plugin.yml
```

## Maven Commands Reference

```bash
# Clean build artifacts
mvn clean

# Compile without running tests
mvn package -DskipTests

# Install to local Maven repository
mvn install

# Show dependency tree
mvn dependency:tree

# Update dependencies
mvn versions:update-dependencies

# Build with verbose output
mvn clean package -X
```

## For Developers

### Adding a New Ability to EvolvingPickaxe

1. Add new enum value in `PickaxeAbility.java`
2. Implement ability logic in `PickaxeListener.java`
3. Update `PickaxeManager.java` if needed for UI display
4. Test thoroughly!

### Adding a New Quest Type

1. Add quest in `QuestManager.initializeQuests()`
2. Update `QuestListener.java` to track progress
3. Define rewards in `QuestReward.java`
4. Test quest completion flow

### Adding a New World Event

1. Add new method in `CustomEventsPlugin.java`
2. Add case to `triggerRandomEvent()` switch
3. Add command option to `/triggerevent`
4. Test event spawning and cleanup

## License

Created by WilliamDeclercq for an innovative and addictive Minecraft server experience!
