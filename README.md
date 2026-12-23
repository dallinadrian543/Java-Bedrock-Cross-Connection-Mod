# JavaBedrockCrossConnectionNeoForgeMod

Multi-target Minecraft Java/Bedrock cross-connection repository built automatically with **GitHub Actions**. Produces a unified **NeoForge server mod**, **multiple NeoForge & Fabric client mods**, **cross-version ViaVersion protocol addons**, and a **Bedrock resource pack `.zip`** so Bedrock, NeoForge, and Fabric clients can all connect to the same server.

## Client ↔ Server Compatibility Matrix

The server targets **Minecraft Java `26.3` / NeoForge `26.3.0.119`** (the latest version where Geyser, Hydraulic, Floodgate-NeoForge, and non-beta NeoForge align).

| Target | Artifact Name | Supported MC Versions | How It Connects to the MC `26.3` Server |
| --- | --- | --- | --- |
| **Bedrock Resource Pack** | `bedrock-resource-pack-zip` | Bedrock `26.40–26.71` (`min_engine_version` `1.21.0`) | Drop `.zip` into `config/Geyser-NeoForge/packs/` (also auto-extracted by `server-neoforge`) |
| **NeoForge Server (Latest Aligned)** | `neoforge-server-mc26.3` | MC Java `26.3` / Bedrock `26.40–26.71` | Bundles `Geyser-NeoForge`, `Hydraulic-NeoForge` (with `PackConverter`), `Floodgate-Neoforge-2.2.7-b69`, Geyser extensions, and `bedrock-pack` `.zip` |
| **NeoForge Client (MC `26.3`)** | `neoforge-client-mc26.3` | MC Java `26.3` | Native connection + `Hydraulic-NeoForge` client support |
| **NeoForge Client (MC `26.2`)** | `neoforge-client-connector-mc26.2` | MC Java `26.2` | Pair with `fabric-client-viafabric-mc26.2` via Sinytra Connector to join MC `26.3` |
| **Fabric Client (`ViaFabricPlus`)** | `fabric-client-viafabricplus-mc26.4` | MC Java `26.4.1` (connects to `1.0–26.4.1`) | Select protocol `26.3` in multiplayer screen to join the server |
| **Fabric Client (`ViaFabric 26.4`)** | `fabric-client-viafabric-mc26.4` | MC Java `26.4.1` | Protocol-translates to MC `26.3` |
| **Fabric Client (`ViaFabric 26.2`)** | `fabric-client-viafabric-mc26.2` | MC Java `26.2` | Protocol-translates to MC `26.3` |
| **Fabric Client (`ViaFabric 26.1`)** | `fabric-client-viafabric-mc26.1` | MC Java `26.1.x` | Protocol-translates to MC `26.3` |
| **Fabric Client (`Geyser-Fabric`)** | `fabric-client-geyser-mc26.3` | MC Java `26.3` | Native Fabric `26.3` match |
| **Fabric Client (`Hydraulic-Fabric`)** | `fabric-client-hydraulic-mc26.3` | MC Java `26.3` | Native Fabric `26.3` custom item/block compatibility |
| **Fabric Client (`Rainbow`)** | `fabric-client-rainbow-mc26.3` | MC Java `26.3` | Geyser resource pack generator mod for Fabric `26.3` |
| **Protocol Addons & Libraries** | `protocol-addons-and-libraries` | MC Java `1.7–26.4.1` | `ViaVersion`, `ViaBackwards`, `ViaRewind`, `ViaAprilFools`, `PackConverter`, `Floodgate` plugin API/core |

## Repository Structure

```text
.
├── .github/workflows/build.yml   # Parallel CI building all targets + Bedrock .zip pack
├── .gitmodules                   # All 15 upstream repositories configured as Git submodules
├── patches/                      # Compatibility patches applied on top of upstream submodules
├── scripts/apply_patches.sh      # Idempotent patch applier used locally and in CI
├── server-neoforge/              # Unified NeoForge 26.3.0.119 server mod (Jar-in-Jar + auto-extractor)
├── client-neoforge/              # Unified NeoForge 26.3.0.119 client mod (bundles Hydraulic)
├── crossconnect/                 # Shared NeoForge cross-connection module
├── bedrock-pack/                 # Bedrock resource pack + Python validator/zip builder
├── modules/                      # All 15 upstream open-source repositories (Git submodules)
├── LICENSE                       # GPL-3.0 (combined repository)
└── THIRD_PARTY_NOTICES.md        # Preserved MIT, LGPL-3.0, and GPL-3.0 notices
```

## Upstream Submodules

All upstream source projects under `modules/` are tracked as Git submodules (including nested submodules such as `GeyserMC/mappings`, `GeyserMC/languages`, and `Blockception/Minecraft-bedrock-json-schemas`):

| Submodule Path | Upstream Repository | Branch |
| --- | --- | --- |
| `modules/Connector-26.2.x` | https://github.com/Sinytra/Connector | `26.2.x` |
| `modules/EmoteOffhandExtension-master` | https://github.com/GeyserMC/EmoteOffhandExtension | `master` |
| `modules/Floodgate-master` | https://github.com/GeyserMC/Floodgate | `master` |
| `modules/Geyser-master` | https://github.com/GeyserMC/Geyser | `master` |
| `modules/GeyserConnect-master` | https://github.com/GeyserMC/GeyserConnect | `master` |
| `modules/Hydraulic-master` | https://github.com/GeyserMC/Hydraulic | `master` |
| `modules/PackConverter-master` | https://github.com/GeyserMC/PackConverter | `master` |
| `modules/Rainbow-master` | https://github.com/GeyserMC/Rainbow | `master` |
| `modules/ThirdPartyCosmetics-master` | https://github.com/GeyserMC/ThirdPartyCosmetics | `master` |
| `modules/ViaAprilFools-main` | https://github.com/ViaVersion/ViaAprilFools | `main` |
| `modules/ViaBackwards-master` | https://github.com/ViaVersion/ViaBackwards | `master` |
| `modules/ViaFabric-ver-26.x` | https://github.com/ViaVersion/ViaFabric | `ver/26.x` |
| `modules/ViaFabricPlus-ver-26.4` | https://github.com/ViaVersion/ViaFabricPlus | `ver/26.4` |
| `modules/ViaRewind-master` | https://github.com/ViaVersion/ViaRewind | `master` |
| `modules/ViaVersion-master` | https://github.com/ViaVersion/ViaVersion | `master` |

## Key Compatibility Notes

- Compatibility patches live in `patches/` and are applied cleanly on top of the upstream submodules by `scripts/apply_patches.sh` (automatically run by GitHub Actions after recursive checkout).
- **`Geyser-master` & `Hydraulic-master`** are aligned to **NeoForge `26.3.0.119`**, with git-version provider fallbacks in `Geyser-master/core/build.gradle.kts`.
- **`EmoteOffhandExtension-master`**, **`ThirdPartyCosmetics-master`**, and **`GeyserConnect-master`** are updated to **Geyser API `2.12.2-SNAPSHOT`**, **Java 21**, and Gradle `9.3.1` (`mavenLocal()` enabled); `GeyserConnect`'s `UpstreamPacketHandler` import and constructor visibility are fixed.
- **`ViaFabric-ver-26.x`** prioritizes `gradlePluginPortal()` and omits the unnecessary `foojay-resolver-convention` plugin when JDK 25 is preinstalled in CI.
- **`GeyserConnect.jar`** is extracted to `config/Geyser-NeoForge/extensions-optional/` because it disables itself when `auth-type` is not `online` (e.g., when Floodgate is active).
- **`bedrock-pack/`** is validated and zipped with `manifest.json` at the archive root by `bedrock-pack/scripts/build_pack.py`. The `.zip` is uploaded separately as `bedrock-resource-pack-zip` **and** embedded inside `server-neoforge` for automatic extraction to `config/Geyser-NeoForge/packs/`.
- **`Floodgate-Neoforge-2.2.7-b69.jar`** is fetched from Modrinth during CI because `modules/Floodgate-master/` holds the plugin modules (Bungee/Spigot/Velocity) rather than `Floodgate-Modded`.

## Building

Clone with submodules and apply compatibility patches locally:

```bash
git clone --recurse-submodules https://github.com/dallinadrian543/Java-Bedrock-Cross-Connection-Mod.git
# Or, if already cloned:
git submodule update --init --recursive
bash scripts/apply_patches.sh
```

Push to `main`/`master` or trigger **Build Multi-Target Mods & Bedrock Pack** from the GitHub **Actions** tab. All JARs and the Bedrock `.zip` pack are uploaded as separate workflow artifacts.

To validate and build the Bedrock pack locally:

```bash
python3 bedrock-pack/scripts/build_pack.py
```

## License

Because this combined project includes GPL-3.0 components (`ViaVersion` suite and `Rainbow`), the combined repository is licensed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)). Original MIT, LGPL-3.0, and GPL-3.0 notices are preserved in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and inside each directory under `modules/`.
