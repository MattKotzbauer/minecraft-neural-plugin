# Minecraft Neural Plugin

A Minecraft plugin for creating and controlling neural networks within the game.

## Quick Start (Windows)

### 1. Setup test server (first time only)
```bash
setup-server.bat
```
This downloads Paper 1.21.4. After it runs, edit `server\eula.txt` and set `eula=true`, then run it again.

### 2. Build the plugin
```bash
build.bat
```

### 3. Install plugin to server
```bash
install-plugin.bat
```

### 4. Run the server
```bash
run-server.bat
```

### 5. Test in-game
Join the server at `localhost:25565` (in Minecraft, go to Multiplayer > Direct Connection > `localhost`)

In-game commands:
```
/neural test
```

## Development Workflow

1. Edit code in `src/main/java/com/neural/plugin/`
2. Run `build.bat`
3. Run `install-plugin.bat`
4. Restart server or use `/reload confirm` (not recommended for complex changes)

## Manual Commands

If you prefer manual control:

Build: `gradle build`
Run server: `cd server && java -Xmx2G -Xms1G -jar paper.jar --nogui`

## Project Structure

```
minecraft-neural-plugin/
├── build.gradle.kts              # Build configuration
├── build.bat                     # Build the plugin
├── setup-server.bat              # Download and setup Paper server
├── install-plugin.bat            # Copy plugin to server
├── run-server.bat                # Start the test server
├── src/main/
│   ├── java/com/neural/plugin/
│   │   └── NeuralPlugin.java    # Main plugin class
│   └── resources/
│       └── plugin.yml           # Plugin metadata
└── server/                      # Test server directory
    └── plugins/                 # Server plugins folder
```

## Next Steps

- Implement neural network data structures
- Create mob behavior controllers
- Add training commands
- Build visualization tools
