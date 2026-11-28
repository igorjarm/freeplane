---
description: Freeplane's build pipeline and per-platform packaging/deployment structure
last_updated: 2026-11-28 10:08:12
---

# Deployment View

**Status:** 🟡 Draft — distribution tasks and code signing verified; build pipeline and packaging details still TODO

## Build Pipeline

TODO: Gradle tasks → `BIN/` global build output structure (per root CLAUDE.md: plugin JARs to `BIN/plugins/{plugin.id}/lib/`, core JARs to `BIN/core/org.freeplane.core/lib/`).

## Packaging Per Platform

| Platform | Gradle Task | Format | Notes |
|---|---|---|---|
| Windows | `windowsInstaller_jbr`, `windowsInstaller_zulu` (touchscreen) | Inno Setup installer | Optional Jsign signing, see below |
| macOS | `dmg4mac_{arch}`, `signDmg_{arch}`, `notarytool_{arch}` | DMG, codesigned | Native libraries in JARs, including JNA, are signed separately |
| Linux | `gradle freeplaneDeb` | Debian package | TODO |
| Portable | `gradle windowsPortableInstaller` | PortableApps format | Windows only; built under `build/windows-portable` |

`win.dist.gradle`, `mac.dist.gradle` and `linux-packages.gradle` are script files applied by `dist.gradle`,
not task names.

- `gradle dist` is the aggregate task: it includes `binZip`, the source archives, `windowsPortableInstaller`,
  `freeplaneDeb` and, on Windows, the `windowsInstaller_*` tasks.
- The `windowsInstaller_*` tasks exist only on Windows.
- The macOS tasks exist only on macOS with `macapp.codesign.identity` set, per configured architecture
  (`{arch}` is `intel` or `apple`). `dist` does not include them.

## Code Signing

- **Windows** (`win.dist.gradle`): runs only on Windows with `signjar.cardpass` set. Uses Jsign with a
  PKCS11 key store configured in `freeplane/signjar.properties`. Signs the launchers (app image, `BIN`,
  portable), the Inno Setup installer and the portable installer.
- **macOS** (`mac.dist.gradle`): runs only on macOS with `macapp.codesign.identity` set. The `signJna_*`
  tasks and their siblings call `codesign/sign-jars-on-mac.sh`.

## Plugin JAR Placement Conventions

TODO
