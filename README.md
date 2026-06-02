# Douyin MC

Minecraft 1.21.10 Fabric setup for opening Douyin through MCEF/BrowserModMCEF and controlling it in picture-in-picture mode.

## What Is Included

- `dist/douyin_mc-1.0.0.jar`: safe-loading placeholder mod.
- `dist/browsermod-1.0-1.21.10.patched.jar`: patched BrowserModMCEF jar used for PiP keyboard control.
- `tools/patch_browsermod_pip_keypress.py`: patch script used to make BrowserModMCEF send `ArrowUp` / `ArrowDown` key events to MCEF while PiP is active.
- `src/`: Fabric client mod scaffold source.

The actual working behavior currently comes from the patched BrowserModMCEF jar. The `douyin_mc-1.0.0.jar` file is only a safe-loading placeholder.

## Requirements

- Minecraft Java Edition `1.21.10`
- Fabric Loader for `1.21.10`
- Fabric API `0.138.4+1.21.10`
- MCEF for Fabric `1.21.10`
- BrowserModMCEF `1.0-1.21.10`
- Java 21

## Install

1. Open your Minecraft instance folder.
2. Open the `mods` folder.
3. Back up the original BrowserModMCEF jar:

   ```text
   browsermod-1.0-1.21.10.jar
   ```

4. Copy this repository file into `mods`:

   ```text
   dist/browsermod-1.0-1.21.10.patched.jar
   ```

5. Rename it to:

   ```text
   browsermod-1.0-1.21.10.jar
   ```

6. Optional: also copy this placeholder jar into `mods`:

   ```text
   dist/douyin_mc-1.0.0.jar
   ```

## Set Douyin As The Default Page

Create or edit this file in your Minecraft instance:

```text
config/mcef/browsermod/browsertabs.json
```

Use this content:

```json
{
  "activeIndex": 0,
  "tabs": [
    {
      "url": "https://www.douyin.com/"
    }
  ]
}
```

## Controls

Default BrowserModMCEF controls:

- `B`: open or close browser
- `P`: toggle picture-in-picture mode
- `Up`: previous video / send `ArrowUp`
- `Down`: next video / send `ArrowDown`

If the keys conflict with other mods, change them in:

```text
Options -> Controls -> BrowserMod
```

## Usage

1. Start Minecraft.
2. Press `B` to open BrowserModMCEF.
3. Log in to Douyin in the browser.
4. Press `P` to switch to picture-in-picture mode.
5. Use `Up` / `Down` to switch videos.

## Restore Original BrowserModMCEF

If the patched jar causes problems:

1. Delete the patched `browsermod-1.0-1.21.10.jar`.
2. Restore your backed-up original BrowserModMCEF jar.
3. Start Minecraft again.

## Notes

- This setup does not store Douyin usernames, passwords, cookies, tokens, or QR login data.
- Login is handled by the embedded MCEF browser.
- The patched jar is version-specific and was prepared for BrowserModMCEF `1.0-1.21.10`.
