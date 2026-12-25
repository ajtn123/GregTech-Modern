# Notices

[GregTech CEu: Modern](https://github.com/GregTechCEu/GregTech-Modern) is by the GregTech CEu team and contributors and licensed under LGPL-3.0 (`LICENSE`, in JARs `LICENSES/LGPL-3.0.txt`), which adds permissions to [GPL-3.0](LICENSES/GPL-3.0.txt). This fork is based on version 8.0.0 at `d49b4309a`.

GTOCEuM has modified it since December 5, 2026, to run on Minecraft 26.1.2 and NeoForge and for its pack. These changes are under LGPL-3.0 too. The source of a JAR is the commit it was built from in the [fork](https://github.com/ajtn123/GregTech-Modern).

## GregTech Odyssey

Code from GregTech Odyssey (GTO) is marked with `GTO` in comments. It comes from

- the [GTO Edition](https://github.com/GregTech-Odyssey/GregTech-Modern) of this mod, up to `c01965cf86`, under LGPL-3.0, and
- [GTOCore](https://github.com/GregTech-Odyssey/GTOCore-Main/tree/082e6f07) 0.6.0, for the tooltips of rotor coatings. It was under LGPL-3.0 at that commit of October 17, 2026.

## Textures and content

Upstream's textures and content are based on

- the textures of [GregTech: Refreshed](https://modrinth.com/resourcepack/gregtech-refreshed) by @ULSTICK, with edits and additions by @Ghostipedia, and of the [ZedTech GTCEu Resourcepack](https://github.com/brachy84/zedtech-ceu) by brachy84, with community edits,
- material item textures by @TTFTCUTS and @Rosethorns,
- [TecTech](https://github.com/Technus/TecTech), for the textures of the Ender Fluid Link Cover, Auto-Maintenance Hatch, Optical Fiber and Data Bank,
- [GregTech: New Horizons](https://www.curseforge.com/minecraft/modpacks/gt-new-horizons), for Wooden Forms, World Accelerators and the Extreme Combustion Engine,
- [IMPACT: GregTech Edition](https://gt-impact.github.io/#/), for the Primitive Water Pump,
- [GregTech++](https://www.curseforge.com/minecraft/mc-mods/gregtech-gt-gtplusplus), for the Steam Grinder, and
- [Crops++](https://www.curseforge.com/minecraft/mc-mods/berries), for the Certificate of Not Being a Noob Anymore.

The fonts in `assets/gtceu/textures/font/` are under the SIL Open Font License 1.1, whose text is in that folder.

This fork contains no art from GTO. [`tools/gto-sprites.mjs`](https://github.com/ajtn123/GregTech-Modern/blob/26.1.2-gto/tools/gto-sprites.mjs) draws 22 textures and four nano saber animations of its own: filters, the advanced machine controller and recipe handler covers, the infinite spray can, GUI controls, nano sabers and a neutral texture for machine effects. OpenAI Codex wrote these drawings and their generator, the machine light renderer, the shader detection changes, the beam and ring integration and the single-pass fusion fade.

## Included from other projects

Paths start at `com/gregtechceu/gtceu/`. Files with a license in their header follow that.

| What | From | License |
| --- | --- | --- |
| `Registrate-MC26.1-1.5.7.jar` in `META-INF/jarjar/`, unchanged | [Registrate](https://github.com/tterrag1098/Registrate/tree/dcc30fa) by tterrag | [MPL-2.0](LICENSES/MPL-2.0.txt) |
| `modularui-mc26.1.2-3.3.1.jar` in `META-INF/jarjar/` | [GTOCEuM's fork](https://github.com/ajtn123/ModularUI-Modern) of ModularUI Modern by brachy84 and contributors | LGPL-3.0, with a notice of its own |
| `client/model/quad/` (`EncodingFormat`, `MeshBuilder`, `MutableQuadView`, `QuadView`, `SpriteFinder`), `client/util/TextureHelper`, `client/util/quad/GeometryHelper`, `core/mixins/client/TextureAtlasMixin` | [Fabric API](https://github.com/FabricMC/fabric) by FabricMC | [Apache-2.0](LICENSES/Apache-2.0.txt) |
| `client/util/quad/transformers/` (`InterpolationHelper`, `QuadCornerKicker`, `QuadReInterpolator`, `QuadTinter`) | [CodeChickenLib](https://github.com/TheCBProject/CodeChickenLib) by covers1624 | LGPL-2.1 or later |
| `utils/LevelAttached` | [Flywheel](https://github.com/Engine-Room/Flywheel) by Jozufozu | [MIT](LICENSES/MIT-Flywheel.txt) |
| `core/config/GTEarlyConfig`, `data/pack/GTDynamicPackContents` | [ModernFix](https://github.com/embeddedt/ModernFix) by embeddedt | LGPL-3.0 or later |
| `common/item/armor/IJetpack` | [Simply Jetpacks 2](https://github.com/Tomson124/SimplyJetpacks2) by Tomson124 and StormedPanda | [MIT](LICENSES/MIT-Simply-Jetpacks.txt) |
| Item handler of `common/machine/storage/QuantumChestMachine` | [Functional Storage](https://github.com/Buuz135/FunctionalStorage) by Buuz135 | [MIT](LICENSES/MIT-Functional-Storage.txt) |
| Wrench part of `common/item/tool/behavior/ToolModeSwitchBehavior` | [Create](https://github.com/Creators-of-Create/Create) by the Create team | [MIT](LICENSES/MIT-Create.txt) |
| Logic of `common/item/behavior/ItemMagnetBehavior` | [Draconic Evolution](https://github.com/Draconic-Inc/Draconic-Evolution/tree/1.12.2) by brandon3055 | "Don't Be a Jerk", which allows using parts of the code if they stay open source |
| Recipe schema of `integration/kjs/recipe/GTShapedRecipeSchema` | [KubeJS](https://github.com/KubeJS-Mods/KubeJS) by LatvianModder | LGPL-3.0 |
