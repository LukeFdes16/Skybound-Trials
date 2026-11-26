# Platform Game: Skybound Trials

A Java Swing 2D platform game.

## Run the game

Install Java 21 or newer, then run:

```bash
java -jar PlatformGame.jar
```
OR

use the JAR file already provided.

## Build the Windows EXE

1. Install Java 21 or newer on the Windows computer.
2. Download and open Launch4j: https://launch4j.sourceforge.net/
3. Open `SkyboundTrials.launch4j.xml` in Launch4j.
4. Make sure `SkyboundTrials.jar` is in the same folder.
5. Build the wrapper. Launch4j creates `SkyboundTrials.exe`.

The EXE created this way requires Java 21 or newer on the target computer. To distribute the game without requiring Java to be installed, use `jpackage` on Windows and bundle a Java runtime.

## Project structure

- `src/` - Java source code and game assets
- `bin/` - compiled classes and runtime assets (included for Eclipse convenience)
- `SkyboundTrials.jar` - runnable game archive
- `SkyboundTrials.launch4j.xml` - Launch4j configuration

## Main class

`PlayerGame.GameFrame`
