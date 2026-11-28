---
description: Freeplane's build pipeline and per-platform packaging/deployment structure
last_updated: 2026-11-28 01:12:20
---

# Deployment View

**Status:** 🟡 Draft — code signing and portable task verified; build pipeline and packaging details still TODO

## Build Pipeline

TODO: Gradle tasks → `BIN/` global build output structure (per root CLAUDE.md: plugin JARs to `BIN/plugins/{plugin.id}/lib/`, core JARs to `BIN/core/org.freeplane.core/lib/`).

## Packaging Per Platform

| Platform | Gradle Task | Format | Notes |
|---|---|---|---|
| Windows | `gradle win.dist` | Inno Setup installer | Optional Jsign signing, see below |
| macOS | `gradle mac.dist` | DMG, codesigned | Native libraries in JARs, including JNA, are signed separately |
| Linux | `gradle linux-packages` | Debian packages | TODO |
| Portable | `gradle windowsPortableInstaller` | PortableApps format | Windows only; built under `build/windows-portable` |

## Code Signing

- **Windows** (`win.dist.gradle`): runs only on Windows with `signjar.cardpass` set. Uses Jsign with a
  PKCS11 key store configured in `freeplane/signjar.properties`. Signs the launchers (app image, `BIN`,
  portable), the Inno Setup installer and the portable installer.
- **macOS** (`mac.dist.gradle`): runs only on macOS with `macapp.codesign.identity` set. The `signJna_*`
  tasks and their siblings call `codesign/sign-jars-on-mac.sh`.

## Plugin JAR Placement Conventions

TODO
