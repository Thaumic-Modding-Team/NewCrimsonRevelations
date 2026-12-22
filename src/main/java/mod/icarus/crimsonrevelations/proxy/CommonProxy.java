package mod.icarus.crimsonrevelations.proxy;

import com.invadermonky.thaumicapi.api.ThaumicAPI;
import com.invadermonky.thaumicapi.api.entity.EnumPortalType;
import mod.icarus.crimsonrevelations.NewCrimsonRevelations;
import mod.icarus.crimsonrevelations.casters.foci.*;
import mod.icarus.crimsonrevelations.compat.CompatHandlerNCR;
import mod.icarus.crimsonrevelations.config.ConfigHandlerNCR;
import mod.icarus.crimsonrevelations.config.ConfigLists;
import mod.icarus.crimsonrevelations.entity.EntityCultistArcher;
import mod.icarus.crimsonrevelations.entity.boss.EntityOvergrownTaintacle;
import mod.icarus.crimsonrevelations.registry.*;
import mod.icarus.crimsonrevelations.network.PacketHandler;
import mod.icarus.crimsonrevelations.world.village.ThaumaturgeTowerManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.VillagerRegistry;
import thaumcraft.Thaumcraft;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.api.casters.FocusEngine;
import thaumcraft.api.golems.EnumGolemTrait;
import thaumcraft.api.golems.parts.GolemMaterial;
import thaumcraft.api.items.ItemsTC;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.api.research.ScanBlock;
import thaumcraft.api.research.ScanEntity;
import thaumcraft.api.research.ScanningManager;
import thaumcraft.common.entities.monster.cult.EntityCultistCleric;
import thaumcraft.common.entities.monster.cult.EntityCultistKnight;

public class CommonProxy {
    public void preInit() {
        if (ConfigHandlerNCR.villagers.enableVillagers) {
            VillagerRegistry.instance().registerVillageCreationHandler(new ThaumaturgeTowerManager());
        }
    }

    public void init() {
        this.registerFoci();
        this.registerGolemMaterials();
        this.registerResearch();
        PacketHandler.init();

        ModEntitiesNCR.registerDispenserBehavior();

        CompatHandlerNCR.init();
        ConfigLists.initLists();
        ModLootTablesNCR.init();

        ThaumicAPI.getCultistPortalRegistry().registerSpawn(EnumPortalType.GREATER, EntityCultistArcher.class, 33);
        ThaumicAPI.getCultistPortalRegistry().registerSpawn(EnumPortalType.LESSER, EntityCultistArcher.class, 33);
    }

    public void postInit() {
        ModEntitiesNCR.registerEntitySpawns();

        CompatHandlerNCR.postInit();
    }

    private void registerFoci() {
        FocusEngine.registerElement(FocusEffectBlindingFlash.class, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/foci/blinding_flash.png"), 16776421);
        FocusEngine.registerElement(FocusEffectHex.class, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/foci/hex.png"), 2815273);
        FocusEngine.registerElement(FocusEffectPoison.class, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/foci/poison.png"), 9039872);
        FocusEngine.registerElement(FocusEffectPunch.class, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/foci/punch.png"), 16357381);

        if (Loader.isModLoaded("thaumicaugmentation") && ConfigHandlerNCR.mod_integration_settings.enableTAIntegration) {
            FocusEngine.registerElement(FocusEffectTaintPoison.class, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/foci/taint_poison.png"), 10354925);
        }
    }

    private void registerGolemMaterials() {
        GolemMaterial.register(
                new GolemMaterial("CR_CULT_PLATE", new String[]{"CR_GOLEM_MAT_CULT_PLATE"}, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/entity/golem/mat_cult_plate.png"),
                        4342338, 22, 9, 3, // [Color, Health, Armor , Damage] - [1 = 0.5]
                        new ItemStack(ModItemsNCR.CRIMSON_PLATE), new ItemStack(ItemsTC.mechanismSimple), // Base Component, Base Mechanism
                        new EnumGolemTrait[]{EnumGolemTrait.LIGHT, EnumGolemTrait.FIREPROOF} // Starting Traits
                )
        );
        GolemMaterial.register(
                new GolemMaterial("CR_FLESH", new String[]{"CR_GOLEM_MAT_FLESH"}, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/entity/golem/mat_flesh.png"),
                        13474967, 2, 0, 1, // [Color, Health, Armor , Damage] - [1 = 0.5]
                        new ItemStack(BlocksTC.fleshBlock), new ItemStack(ItemsTC.mechanismSimple), // Base Component, Base Mechanism
                        new EnumGolemTrait[]{EnumGolemTrait.REPAIR} // Starting Traits
                )
        );
        GolemMaterial.register(
                new GolemMaterial("CR_TALLOW", new String[]{"CR_GOLEM_MAT_TALLOW"}, new ResourceLocation(NewCrimsonRevelations.MODID, "textures/entity/golem/mat_tallow.png"),
                        12823156, 14, 4, 3, // [Color, Health, Armor , Damage] - [1 = 0.5]
                        new ItemStack(ModBlocksNCR.MAGIC_TALLOW_BLOCK), new ItemStack(ItemsTC.mechanismSimple), // Base Component, Base Mechanism
                        new EnumGolemTrait[]{} // Starting Traits
                )
        );
    }

    // TODO: Clean this up
    private void registerResearch() {
        ResearchCategories.registerCategory("REVELATIONS", "CrimsonRites", new AspectList(), new ResourceLocation(Thaumcraft.MODID, "textures/items/crimson_rites.png"), new ResourceLocation(NewCrimsonRevelations.MODID, "textures/gui/research_background.jpg"), new ResourceLocation(Thaumcraft.MODID, "textures/gui/gui_research_back_over.png"));

        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/alchemy"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/auromancy"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/bestiary"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/golemancy"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/infusion"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/research"));
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/revelations"));

        ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/compat/thaumcraft"));

        if (ConfigHandlerNCR.distortion_pickaxe.enableDistortionPickaxe)
            ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/optional/distortion_pickaxe"));
        if (ConfigHandlerNCR.ethereal_bloom.enableEtherealBloom)
            ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/optional/ethereal_bloom"));
        if (ConfigHandlerNCR.nutrition_ring.enableNutritionRing)
            ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/optional/nutrition_ring"));
        if (ConfigHandlerNCR.purifying_shovel.enablePurifyingShovel)
            ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/optional/purifying_shovel"));
        if (ConfigHandlerNCR.thaumic_litmus_paper.enableThaumicLitmusPaper)
            ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/optional/litmus_paper"));

        ScanningManager.addScannableThing(new ScanBlock("!CR_MANA_POD", ModBlocksNCR.MANA_POD));

        ScanningManager.addScannableThing(new ScanEntity("!CR_CRIMSON_ARCHER", EntityCultistArcher.class, true));
        ScanningManager.addScannableThing(new ScanEntity("!CR_CRIMSON_CLERIC", EntityCultistCleric.class, true));
        ScanningManager.addScannableThing(new ScanEntity("!CR_CRIMSON_KNIGHT", EntityCultistKnight.class, true));
        ScanningManager.addScannableThing(new ScanEntity("!CR_OVERGROWN_TAINTACLE", EntityOvergrownTaintacle.class, true));

        if (Loader.isModLoaded("thaumicaugmentation") && ConfigHandlerNCR.mod_integration_settings.enableTAIntegration) {
            ThaumcraftApi.registerResearchLocation(new ResourceLocation(NewCrimsonRevelations.MODID, "research/compat/thaumic_augmentation"));
        }
    }
}
