package mod.icarus.crimsonrevelations.registry;

import mod.icarus.crimsonrevelations.block.*;
import mod.icarus.crimsonrevelations.config.ConfigHandlerNCR;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

import java.util.ArrayList;
import java.util.List;

public class ModBlocksNCR {
    public static Block MAGIC_TALLOW_BLOCK = null;
    public static BlockManaPod MANA_POD = null;

    // Optional Content
    public static BlockEtherealBloom ETHEREAL_BLOOM = null;

    public static final List<Block> MOD_BLOCKS = new ArrayList<>();

    public static void initBlocks() {
        MOD_BLOCKS.add(MAGIC_TALLOW_BLOCK = new BlockMaterial("magic_tallow_block", Material.ROCK, MapColor.SAND, 4.0F, 15.0F, SoundType.STONE));
        MOD_BLOCKS.add(MANA_POD = new BlockManaPod("mana_pod"));
        if (ConfigHandlerNCR.ethereal_bloom.enableEtherealBloom) {
            MOD_BLOCKS.add(ETHEREAL_BLOOM = new BlockEtherealBloom("ethereal_bloom"));
        }
    }
}
