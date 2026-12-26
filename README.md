# Mobile Pause
Pause and screenshot buttons for the Mindustry mobile HUD, in the style of the Command button.
Languages: English, Russian ([README_ru.md](README_ru.md)).
## What it does
- **Pause button.** The built-in mobile pause turns into a player list toggle while you host a game. This button pauses like the desktop pause key: it works when you play alone or host, and it is hidden when you joined someone else's server.
- **Screenshot button.** Saves a picture of the whole map, like the desktop screenshot key.
- **Screenshot folder.** Choose where pictures are saved. An empty value uses the default `screenshots` folder. A path starting with a slash or a drive letter is absolute, any other path is inside the game data folder.
## How it looks
The buttons have the same size, black surface and toggle highlight as the Command button. They are stacked directly above it on the same surface and rise together with it:
- when the build cancel bar appears at the bottom left, the whole stack moves up by the same distance;
- in command mode the queue button appears above Command, and the stack moves up above it.
The pause button stays highlighted while the game is paused, and its label and icon switch between Pause and Resume.
## Settings
Settings > Mobile Pause has a checkbox for each button and a field for the screenshot folder with Apply and Reset buttons. The current folder is shown below the field. The old `mhe-screenshot-folder` value from the script version is picked up automatically.
## Installation
1. Remove the old script version (`mobile-pause`), because both share the same internal name.
2. Download `MobilePause.jar` from the latest release.
3. Open Mods > Import File in the game and pick the jar.
The jar contains desktop classes and Android `classes.dex`. The mod is client side only (`hidden: true`), so nobody else has to install it.
## Building
Requirements: JDK 17 and, for the Android part, an Android SDK with `platforms;android-34` and `build-tools;34.0.0` (`ANDROID_HOME`).
```
./gradlew deploy
```
The result is `build/libs/MobilePause.jar`.
## Releases
The version lives only in `gradle.properties` (`modVersion`). Pull requests and branch pushes are built and verified by the `Build` workflow. A push to `main` runs `Release`: if the tag `v<modVersion>` does not exist yet, it builds, verifies and publishes a GitHub release with the jar and its SHA-256.
## Credits
Java rewrite of the Mobile Pause script mod by ARCYDE.
## License
MIT
