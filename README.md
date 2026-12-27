# Elemental Mastery: Stone

A Minecraft **1.21.1 (Fabric)** mod focused on elemental shamanism, living stone elementals, geodes, totems, and stoneworking.

## Development Prerequisites

To build, run, and continue developing this project in any IDE (VS Code, IntelliJ IDEA, Antigravity, Eclipse, etc.), you need:

1. **Java Development Kit (JDK) 21**
   - Required by Minecraft 1.21.1 and Fabric Loom.
   - Ensure `JAVA_HOME` points to a JDK 21 installation and `java -version` reports Java 21.
2. **Gradle Wrapper (included)**
   - Use `./gradlew` (macOS/Linux) or `.\gradlew.bat` (Windows) — no separate Gradle install is needed.
3. **Optional Asset & Model Tools**
   - **Blockbench**: For editing `.bbmodel` entity/block models in `models/` and `*.bbmodel`.
   - **Pixelorama** (or any 16×16 pixel-art editor): For editing item, block, and entity textures in `src/main/resources/assets/elemental_masonry/textures/`.

## Common Commands

- **Build the mod:**
  ```powershell
  .\gradlew.bat build
  ```
- **Run the Minecraft client (dev environment):**
  ```powershell
  .\gradlew.bat runClient
  ```
- **Run the dedicated server:**
  ```powershell
  .\gradlew.bat runServer
  ```
- **Generate IDE run configurations (if needed):**
  - **VS Code / Antigravity:** Open the folder; `.vscode/launch.json` is included. To get the instant Run & Debug button on the side panel, install the **Gradle for Java** (`vscjava.vscode-gradle`) or **Extension Pack for Java** (`vscjava.vscode-java-pack`) extension, or use the included `.vscode/launch.json` configurations.
  - **IntelliJ IDEA:** Import `build.gradle` as a Gradle project.
