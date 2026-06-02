# Douyin MC Publish Notes

This repository contains:

- A Fabric 1.21.10 client mod scaffold for opening Douyin in-game.
- `dist/douyin_mc-1.0.0.jar`, a safe-loading placeholder jar.
- `dist/browsermod-1.0-1.21.10.patched.jar`, a patched BrowserModMCEF jar.
- `tools/patch_browsermod_pip_keypress.py`, the patch script used to make BrowserModMCEF send keyboard up/down events to MCEF while PiP is active.

The patched BrowserModMCEF jar keeps the original BrowserMod keybinds:

- `B`: open or close browser
- `P`: toggle picture-in-picture
- `Up`: previous video / ArrowUp
- `Down`: next video / ArrowDown

The original BrowserModMCEF jar should be backed up before replacing it.
