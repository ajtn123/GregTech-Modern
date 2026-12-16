package com.gregtechceu.gtceu.config;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.client.bloom.BloomType;

import brachy.modularui.animation.Animator;
import brachy.modularui.screen.RichTooltip;

public class ConfigHolder {

    public static final ConfigHolder INSTANCE = new ConfigHolder();

    public static ConfigHolder getInstance() {
        return INSTANCE;
    }

    public RecipeConfigs recipes = new RecipeConfigs();
    public WorldGenConfigs worldgen = new WorldGenConfigs();
    public MachineConfigs machines = new MachineConfigs();
    public ClientConfigs client = new ClientConfigs();
    public ToolConfigs tools = new ToolConfigs();
    public GameplayConfigs gameplay = new GameplayConfigs();
    public CompatibilityConfigs compat = new CompatibilityConfigs();
    public DeveloperConfigs dev = new DeveloperConfigs();

    public static class RecipeConfigs {

        public boolean generateLowQualityGems = false; // default false
        public boolean disableManualCompression = true; // default true
        public boolean harderBrickRecipes = false; // default false
        public boolean nerfWoodCrafting = false; // default false
        public boolean hardWoodRecipes = false; // default false
        public boolean hardIronRecipes = true; // default true
        public boolean hardRedstoneRecipes = false; // default false
        public boolean hardToolArmorRecipes = false; // default false
        public boolean hardMiscRecipes = false; // default false
        public boolean hardGlassRecipes = true; // default true
        public boolean nerfPaperCrafting = true; // default true
        public boolean hardAdvancedIronRecipes = true; // default true
        public boolean hardDyeRecipes = false; // default false
        public boolean harderCharcoalRecipe = true; // default true
        public boolean flintAndSteelRequireSteel = true; // default true
        public boolean removeVanillaBlockRecipes = false; // default false
        public boolean removeVanillaTNTRecipe = true; // default true
        public int casingsPerCraft = 2;
        public boolean harderCircuitRecipes = false;
        public boolean hardMultiRecipes = false; // default false
        public boolean enchantedTools = false;

        public boolean enableMaceratorRecycling = true;
        public float maceratorRecyclingYield = 1.0f;
        public boolean enableArcRecycling = true;
        public float arcRecyclingYield = 1.0f;
        public boolean enableExtractorRecycling = true;
        public float extractorRecyclingYield = 1.0f;
    }

    public static class CompatibilityConfigs {

        public EnergyCompatConfig energy = new EnergyCompatConfig();

        public AE2CompatConfig ae2 = new AE2CompatConfig();

        public MinimapCompatConfig minimap = new MinimapCompatConfig();

        public boolean hideFacadesInRecipeViewer = true;

        public boolean hideFilledCellsInRecipeViewer = true;

        public boolean hideOreProcessingDiagrams = false;

        public boolean removeSmeltingForEBFMetals = true;

        public boolean showDimensionTier = false;

        public boolean createCompat = true;

        public static class EnergyCompatConfig {

            public boolean nativeEUToFE = true;

            public int feToEuRatio = 4;

            public int euToFeRatio = 4;
        }

        public static class AE2CompatConfig {

            public int updateIntervals = 40;

            public double meHatchEnergyUsage = 4.0;
        }

        public static class MinimapCompatConfig {

            public Toggle toggle = new Toggle();

            public int surfaceRockProspectRange = 24;
            public int oreBlockProspectRange = 24;

            public float oreScaleStop = 1;

            public int oreIconSize = 32;

            public String oreNamePrefix = "- ";

            public String borderColor = "#00000000";

            public Anchor buttonAnchor = Anchor.BOTTOM_LEFT;

            public Direction direction = Direction.VERTICAL;

            public int xOffset = 20;

            public int yOffset = 0;

            public static class Toggle {

                public boolean ftbChunksIntegration = false;

                public boolean journeyMapIntegration = true;

                public boolean xaerosMapIntegration = true;
            }

            public enum Anchor {

                TOP_LEFT,
                TOP_CENTER,
                TOP_RIGHT,
                RIGHT_CENTER,
                BOTTOM_RIGHT,
                BOTTOM_CENTER,
                BOTTOM_LEFT,
                LEFT_CENTER;

                public boolean isCentered() {
                    return this == TOP_CENTER || this == RIGHT_CENTER || this == BOTTOM_CENTER || this == LEFT_CENTER;
                }

                public Direction usualDirection() {
                    return switch (this) {
                        case TOP_CENTER, BOTTOM_CENTER -> Direction.HORIZONTAL;
                        case RIGHT_CENTER, LEFT_CENTER -> Direction.VERTICAL;
                        default -> null;
                    };
                }
            }

            public enum Direction {
                VERTICAL,
                HORIZONTAL
            }

            public int getBorderColor(int materialColor) {
                if (borderColor.equals("material")) {
                    return materialColor;
                }
                // please java may I have an unsigned int
                try {
                    long tmp = Long.decode(borderColor);
                    if (tmp > 0x7FFFFFFF) {
                        tmp -= 0x100000000L;
                    }
                    return (int) tmp;
                } catch (NumberFormatException e) {
                    return 0x00000000;
                }
            }
        }
    }

    public static class WorldGenConfigs {

        public float rubberTreeSpawnChance = 0.5f;

        public boolean sandOresFall = false;

        public boolean increaseDungeonLoot = true;
        public boolean addLoot = true;

        public OreVeinConfigs oreVeins = new OreVeinConfigs();

        public static class OreVeinConfigs {

            public int oreVeinGridSize = 3;
            public int oreVeinRandomOffset = 12;
            public boolean removeVanillaOreGen = true;
            public boolean removeVanillaLargeOreVeins = true;
            public int bedrockOreDistance = 16;
            public boolean infiniteBedrockOresFluids = false;
            public boolean oreIndicators = true;
            public int oreGenerationChunkCacheSize = 512;
            public int oreIndicatorChunkCacheSize = 2048;
        }
    }

    public static class MachineConfigs {

        public boolean requireGTToolsForBlocks = true;
        public boolean shouldWeatherOrTerrainExplosion = true;
        public SuperStorageInteraction superStorageInteraction = SuperStorageInteraction.GTCEU;
        public int energyUsageMultiplier = 100;

        public int prospectorEnergyUseMultiplier = 100;
        public boolean doesExplosionDamagesTerrain = true;
        public boolean harmlessActiveTransformers = false;
        public boolean machineSounds = true;
        public int batchDuration = 100;
        public boolean steelSteamMultiblocks = false;
        public boolean enableCleanroom = true;
        public boolean cleanMultiblocks = false;
        public boolean replaceWithCobbleVersion = true;
        public String replaceMinedBlocksWith = "minecraft:cobblestone";
        public boolean enableResearch = true;
        public boolean enableMaintenance = true;
        public int dualChamberPressurizationMode = 1;
        public boolean sendMultiblockErrorMessages = true;
        public int maintenanceCheckRate = 1000;
        public int autoIOInterval = 5;
        public double recipeDurationMultiplier = 1.0;
        public double generatorDurationMultiplier = 1.0;

        public boolean enableWorldAccelerators = true;

        public String[] worldAcceleratorBlacklist = new String[0];

        public boolean gt6StylePipesCables = true;
        public boolean ghostCircuit = true;
        public boolean doBedrockOres = false;
        public String bedrockOreDropTagPrefix = "raw";
        public int minerSpeed = 320;
        public boolean enableTieredCasings = false;

        public boolean onlyOwnerGUI = false;
        public boolean onlyOwnerBreak = false;
        public int ownerOPBypass = 2;

        /**
         * <strong>Addons mods should not reference this config directly.</strong>
         * Use {@link GTCEuAPI#isHighTier()} instead.
         */
        public boolean highTierContent = false;

        public boolean orderedAssemblyLineItems = true;
        public boolean orderedAssemblyLineFluids = true;

        public int steamMultiParallelAmount = 8;

        public SmallBoilers smallBoilers = new SmallBoilers();
        public LargeBoilers largeBoilers = new LargeBoilers();

        public static class SmallBoilers {

            public int solidBoilerBaseOutput = 120;
            public int hpSolidBoilerBaseOutput = 300;
            public int liquidBoilerBaseOutput = 240;
            public int hpLiquidBoilerBaseOutput = 600;
            public int solarBoilerBaseOutput = 120;
            public int hpSolarBoilerBaseOutput = 360;
        }

        public static class LargeBoilers {

            public int steamPerWater = 160;
            public int bronzeBoilerMaxTemperature = 800;
            public int bronzeBoilerHeatSpeed = 1;
            public int steelBoilerMaxTemperature = 1800;
            public int steelBoilerHeatSpeed = 1;
            public int titaniumBoilerMaxTemperature = 3200;
            public int titaniumBoilerHeatSpeed = 1;
            public int tungstensteelBoilerMaxTemperature = 6400;
            public int tungstensteelBoilerHeatSpeed = 2;
        }

        /** From the GTO edition (5750bf14). */
        public enum SuperStorageInteraction {
            GTCEU,
            DRAWER
        }
    }

    public static class ToolConfigs {

        public int rngDamageElectricTools = 10;
        public int sprayCanChainLength = 16;
        public int treeFellingDelay = 2;
        public NanoSaber nanoSaber = new NanoSaber();
        public int voltageTierNightVision = 1;
        public int voltageTierNanoSuit = 3;
        public int voltageTierAdvNanoSuit = 3;
        public int voltageTierQuarkTech = 5;
        public int voltageTierAdvQuarkTech = 6;
        public int voltageTierImpeller = 2;
        public int voltageTierAdvImpeller = 3;

        public static class NanoSaber {

            // GTO: damage and energy use come from the saber's grade, so they are no longer options

            public boolean zombieSpawnWithSabers = true;
        }
    }

    public static class GameplayConfigs {

        public boolean enableOreFortune = false;

        public boolean hazardsEnabled = true;
        public boolean universalHazards = true;
        public String[] allowedImageDomains = new String[] { "imgur.com", "discord.com", "github.com",
                "raw.githubusercontent.com" };
    }

    public static class ClientConfigs {

        public boolean temperaturesInCelsius = false;
        public boolean machinesEmissiveTextures = true;
        public boolean machinesHaveBERsByDefault = true;
        public boolean aprilFoolsMode = false;
        public boolean toolUseSounds = true;
        public boolean toolCraftingSounds = true;
        public String defaultPaintingColor = "#FFFFFF";
        public boolean useVBO = true;
        public int inWorldPreviewDuration = 10;
        public ArmorHud armorHud = new ArmorHud();
        public RendererOptions renderer = new RendererOptions();
        public BloomOptions bloom = new BloomOptions();
        public TankItemFluidPreview tankItemFluidPreview = new TankItemFluidPreview();
        public UIConfigs ui = new UIConfigs();

        public int getDefaultPaintingColor() {
            // OR with full alpha to differentiate from a machine that's painted white (map color 0xffffff)
            return Long.decode(defaultPaintingColor).intValue() | 0xff000000;
        }

        public static class ArmorHud {

            public int hudLocation = 1;
            public int hudOffsetX = 0;
            public int hudOffsetY = 0;
        }

        public static class BloomOptions {

            public BloomType type = BloomType.UNREAL;

            public boolean emissiveTexturesHaveBloom = true;

            public float maxBrightness = 0.5f;

            public float minBrightness = 0.2f;

            public float baseBrightness = 0.1f;

            public float strength = 1.5f;

            public float blurSampleStep = 1.0f;
        }

        public static class RendererOptions {

            public boolean renderFluids = true;

            public boolean renderGrowingPlants = true;

            public boolean coloredMaterialBlockOutline = true;

            public boolean coloredTieredMachineOutline = true;

            public boolean coloredWireOutline = true;

            public String assemblyLineLaser = "#1FA1FC";

            public int getAssemblyLineLaserColor() {
                return Long.decode(assemblyLineLaser).intValue() | 0xff000000;
            }
        }

        public static class TankItemFluidPreview {

            public boolean drum = false;
            public boolean quantumTank = false;
        }

        public static class UIConfigs {

            public boolean smoothProgressBar = true;
            public int animationTime = Animator.DEFAULT_DURATION_MS;
            public RichTooltip.Pos tooltipPos = RichTooltip.Pos.NEXT_TO_MOUSE;

            public String defaultUIColor = "#FFFFFF";
            public boolean escRestoresLastText = false;
            public boolean useDarkThemeByDefault = false;

            public boolean replaceVanillaTooltips = false;

            public int getDefaultUIColor() {
                return Long.decode(ConfigHolder.INSTANCE.client.ui.defaultUIColor).intValue() | 0xFF000000;
            }
        }
    }

    public static class DeveloperConfigs {

        public boolean debug = false;
        public boolean debugWorldgen = false;
        public boolean doSuperflatOres = false;
        public boolean dumpRecipes = false;
        public boolean dumpAssets = false;
        public boolean autoRebuildResources = false;
    }
}
