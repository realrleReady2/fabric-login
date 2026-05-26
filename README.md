# Fabric Login

Server-side authentication mod for **Minecraft 26.1.2** (Fabric). Designed for dedicated servers with `online-mode=false` so players must register and log in before they can play.

## Requirements

- Minecraft **26.1.2**
- Fabric Loader **0.19.2+**
- Fabric API **0.149.0+26.1.2** (or newer for 26.1.2)
- **Java 25** for building and running the server

## Build

Requires **JDK 21+** to run Gradle (configured in `gradle.properties`). Compilation uses **Java 25** via Gradle toolchains (auto-downloaded on first build).

```bash
./gradlew build
```

On Windows, point `JAVA_HOME` at your JDK 21+ install, then run `.\gradlew.bat build`.

The mod JAR is in `build/libs/` (e.g. `fabric-login-1.0.1.jar`). Third-party libraries (jBCrypt) are bundled via Loom `include` — do not remove them from the JAR.

## Install

1. Install [Fabric server](https://fabricmc.net/use/server/) for Minecraft 26.1.2.
2. Put **Fabric API** and **fabric-login** JARs in the server `mods/` folder.
3. Set in `server.properties`:

   ```properties
   online-mode=false
   ```

4. Restart the server.

Clients do **not** need this mod (`environment: server`).

## Commands

| Command | Description |
|---------|-------------|
| `/register <password> <confirm>` | Create an account and log in |
| `/login <password>` | Log in to an existing account |
| `/logout` | End your session (movement and actions are blocked again) |

Passwords must be at least 4 characters. After 5 failed login attempts, login is blocked for 60 seconds.

## Data

Accounts are stored at:

```
config/fabric_login/accounts.json
```

Passwords are hashed with BCrypt (cost 12). Plain passwords are never saved.

## Behavior

Until logged in, players cannot:

- Move away from their join position (rubber-band teleport)
- Break or use blocks
- Use items or attack entities
- Send chat messages

## License

MIT
