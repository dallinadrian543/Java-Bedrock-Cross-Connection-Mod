# Third-Party Notices

`JavaBedrockCrossConnectionNeoForgeMod` aggregates and builds upon the following open-source projects. The combined repository/distribution is licensed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)) because it includes GPL-3.0 components. Each upstream subproject retains its original license and copyright notice in its respective directory under `modules/`.

## MIT-Licensed Projects

| Directory | Project | Copyright |
| --- | --- | --- |
| `modules/Connector-26.2.x/` | [Sinytra Connector](https://github.com/Sinytra/Connector) | Copyright (c) 2023 Su5eD |
| `modules/EmoteOffhandExtension-master/` | [EmoteOffhandExtension](https://github.com/GeyserMC/EmoteOffhandExtension) | Copyright (c) 2026 GeyserMC |
| `modules/Floodgate-master/` | [Floodgate](https://github.com/GeyserMC/Floodgate) | Copyright (c) 2019-2022 GeyserMC |
| `modules/Geyser-master/` | [Geyser](https://github.com/GeyserMC/Geyser) | Copyright (c) 2019-2026 GeyserMC |
| `modules/GeyserConnect-master/` | [GeyserConnect](https://github.com/GeyserMC/GeyserConnect) | Copyright (c) 2019-2020 GeyserMC |
| `modules/Hydraulic-master/` | [Hydraulic](https://github.com/GeyserMC/Hydraulic) | Copyright (c) 2019-2026 GeyserMC |
| `modules/PackConverter-master/` | [PackConverter](https://github.com/GeyserMC/PackConverter) | Copyright (c) 2019-2020 GeyserMC |
| `modules/ThirdPartyCosmetics-master/` | [ThirdPartyCosmetics](https://github.com/GeyserMC/ThirdPartyCosmetics) | Copyright (c) 2024 GeyserMC |

## LGPL-3.0 / GPL-3.0 Projects

| Directory | Project | License |
| --- | --- | --- |
| `modules/Rainbow-master/` | [Rainbow](https://github.com/GeyserMC/Rainbow) | GNU LGPL v3.0 / GPL v3.0 (see `modules/Rainbow-master/LICENSE` and `modules/Rainbow-master/LICENSE.LESSER`) |

## GPL-3.0 Projects

| Directory | Project | Upstream Repository |
| --- | --- | --- |
| `modules/ViaAprilFools-main/` | ViaAprilFools | https://github.com/ViaVersion/ViaAprilFools |
| `modules/ViaBackwards-master/` | ViaBackwards | https://github.com/ViaVersion/ViaBackwards |
| `modules/ViaFabric-ver-26.x/` | ViaFabric | https://github.com/ViaVersion/ViaFabric |
| `modules/ViaFabricPlus-ver-26.4/` | ViaFabricPlus | https://github.com/ViaVersion/ViaFabricPlus |
| `modules/ViaRewind-master/` | ViaRewind | https://github.com/ViaVersion/ViaRewind |
| `modules/ViaVersion-master/` | ViaVersion | https://github.com/ViaVersion/ViaVersion |

## Runtime-Fetched Artifact in CI

When building the NeoForge server JAR in GitHub Actions, the workflow downloads the matching NeoForge build of **Floodgate** (`Floodgate-Neoforge-2.2.7-b69.jar`, MIT License, Copyright (c) GeyserMC) from Modrinth for Minecraft `26.3`, because `modules/Floodgate-master/` contains the Bungee/Spigot/Velocity plugin modules rather than the separate `Floodgate-Modded` NeoForge module.
