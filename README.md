# Douyin MC

Client-only Fabric mod for Minecraft 1.21.10. It opens Douyin in an in-game Chromium browser supplied by an MCEF-compatible browser mod, then exposes keybinds for common Douyin navigation.

## Requirements

- Minecraft Java Edition 1.21.10
- Fabric Loader 0.17.2 or newer
- Fabric API 0.138.4+1.21.10
- Java 21 for building and running Minecraft 1.21.10
- An MCEF-compatible Fabric browser runtime for 1.21.10, such as MCEF Keksuccino fork / MCBrowser / BrowserMCEF

The mod does not store your Douyin username, password, cookies, tokens, or QR login data. Login is handled inside the embedded browser.

## Default Controls

- `R`: open Douyin screen
- `Page Down`: next video
- `Page Up`: previous video
- `Space`: play/pause
- `O`: reload Douyin

Controls can be changed in Minecraft's keybind settings under the `Douyin MC` category.

## Build

```powershell
gradle build
```

If you add a Gradle wrapper later, use:

```powershell
.\gradlew.bat build
```

The built jar will be in `build/libs`.
