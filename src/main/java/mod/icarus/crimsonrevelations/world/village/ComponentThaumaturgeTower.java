package mod.icarus.crimsonrevelations.world.village;

import mod.icarus.crimsonrevelations.NewCrimsonRevelations;
import mod.icarus.crimsonrevelations.registry.ModVillagersNCR;
import net.minecraft.block.BlockStoneBrick;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.fml.common.registry.VillagerRegistry;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.blocks.BlocksTC;

import java.util.List;
import java.util.Random;

public class ComponentThaumaturgeTower extends StructureVillagePieces.Village {
    private int averageGroundLevel = -1;

    // TODO: Loot table
    public static final ResourceLocation TOWER_CHEST_LOOT = new ResourceLocation(NewCrimsonRevelations.MODID, "loot_tables/structures/thaumaturge_tower");

    public ComponentThaumaturgeTower() {
    }

    public ComponentThaumaturgeTower(StructureVillagePieces.Start startPiece, int type, Random rand, StructureBoundingBox boundingBox, EnumFacing facing) {
        super(startPiece, type);
        this.setCoordBaseMode(facing);
        this.boundingBox = boundingBox;
    }

    public static ComponentThaumaturgeTower buildComponent(StructureVillagePieces.Start startPiece, List<StructureComponent> pieces, Random random, int x, int y, int z, EnumFacing facing, int type) {
        StructureBoundingBox box = StructureBoundingBox.getComponentToAddBoundingBox(x, y, z, 0, 0, 0, 6, 12, 6, facing);
        return canVillageGoDeeper(box) && StructureComponent.findIntersecting(pieces, box) == null ? new ComponentThaumaturgeTower(startPiece, type, random, box, facing) : null;
    }

    @Override
    protected void writeStructureToNBT(@NotNull NBTTagCompound tagCompound) {
        super.writeStructureToNBT(tagCompound);
        tagCompound.setInteger("AvgGroundLevel", this.averageGroundLevel);
    }

    @Override
    protected void readStructureFromNBT(@NotNull NBTTagCompound compound, @NotNull TemplateManager template) {
        super.readStructureFromNBT(compound, template);
        this.averageGroundLevel = compound.getInteger("AvgGroundLevel");
    }

    @Override
    public boolean addComponentParts(@NotNull World world, @NotNull Random rand, @NotNull StructureBoundingBox bb) {
        if (this.averageGroundLevel < 0) {
            this.averageGroundLevel = this.getAverageGroundLevel(world, bb);
            if (this.averageGroundLevel < 0) {
                return true;
            }
            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.maxY + 12 - 1, 0);
        }

        IBlockState air = Blocks.AIR.getDefaultState();
        IBlockState cobblestone = Blocks.COBBLESTONE.getDefaultState();
        IBlockState chiseledStoneBricks = Blocks.STONEBRICK.getDefaultState().withProperty(BlockStoneBrick.VARIANT, BlockStoneBrick.EnumType.CHISELED);
        IBlockState glassPane = Blocks.GLASS_PANE.getDefaultState();
        IBlockState planks = BlocksTC.plankGreatwood.getDefaultState();

        this.fillWithBlocks(world, bb, 2, 1, 2, 4, 11, 4, air, air, false);

        // Floors
        this.fillWithBlocks(world, bb, 2, 0, 2, 4, 0, 4, planks, planks, false);
        this.fillWithBlocks(world, bb, 2, 5, 2, 4, 5, 4, planks, planks, false);
        this.fillWithBlocks(world, bb, 2, 10, 2, 4, 10, 4, planks, planks, false);

        // Walls
        this.fillWithBlocks(world, bb, 1, 0, 2, 1, 11, 4, cobblestone, cobblestone, false);
        this.fillWithBlocks(world, bb, 2, 0, 1, 4, 11, 1, cobblestone, cobblestone, false);
        this.fillWithBlocks(world, bb, 5, 0, 2, 5, 11, 4, cobblestone, cobblestone, false);
        this.fillWithBlocks(world, bb, 2, 0, 5, 4, 11, 5, cobblestone, cobblestone, false);

        // Corners
        int[] corners = {1, 5};
        for (int x : corners) {
            for (int z : corners) {
                this.setBlockState(world, chiseledStoneBricks, x, 0, z, bb);
                this.setBlockState(world, chiseledStoneBricks, x, 5, z, bb);
                this.setBlockState(world, chiseledStoneBricks, x, 10, z, bb);
            }
        }

        // Windows
        for (int y = 2; y <= 3; y++) {
            this.setBlockState(world, glassPane, 1, y, 3, bb);
            this.setBlockState(world, glassPane, 5, y, 3, bb);
        }

        for (int y = 7; y <= 8; y++) {
            this.setBlockState(world, glassPane, 1, y, 3, bb);
            this.setBlockState(world, glassPane, 5, y, 3, bb);
            this.setBlockState(world, glassPane, 3, y, 1, bb);
        }

        // Ladders + Trapdoor
        IBlockState ladder = Blocks.LADDER.getDefaultState().withProperty(BlockLadder.FACING, EnumFacing.SOUTH);
        IBlockState trapdoor = Blocks.TRAPDOOR.getDefaultState()
                .withProperty(BlockTrapDoor.FACING, EnumFacing.SOUTH)
                .withProperty(BlockTrapDoor.HALF, BlockTrapDoor.DoorHalf.TOP)
                .withProperty(BlockTrapDoor.OPEN, false);

        for (int y = 1; y <= 9; y++) {
            this.setBlockState(world, ladder, 3, y, 4, bb);
        }

        this.setBlockState(world, trapdoor, 3, 10, 4, bb);

        // Glowstone
        this.setBlockState(world, Blocks.GLOWSTONE.getDefaultState(), 3, 5, 3, bb);

        // Chest
        this.generateChest(world, bb, rand, 3, 6, 2, TOWER_CHEST_LOOT);

        // Door
        this.setBlockState(world, air, 3, 1, 1, bb);
        this.setBlockState(world, air, 3, 2, 1, bb);
        this.createVillageDoor(world, bb, rand, 3, 1, 1, EnumFacing.NORTH);

        // Stairs
        IBlockState stateAtDoor = this.getBlockStateFromPos(world, 3, 0, 0, bb);
        IBlockState stateBelowDoor = this.getBlockStateFromPos(world, 3, -1, 0, bb);
        if (stateAtDoor.getBlock().isAir(stateAtDoor, world, new BlockPos(this.getXWithOffset(3, 0), this.getYWithOffset(0), this.getZWithOffset(3, 0)))
                && !stateBelowDoor.getBlock().isAir(stateBelowDoor, world, new BlockPos(this.getXWithOffset(3, 0), this.getYWithOffset(-1), this.getZWithOffset(3, 0)))) {
            IBlockState stairs = Blocks.STONE_STAIRS.getDefaultState().withProperty(BlockStairs.FACING, EnumFacing.NORTH);
            this.setBlockState(world, stairs, 3, 0, 0, bb);
        }

        for (int z = 1; z <= 5; z++) {
            for (int x = 1; x <= 5; x++) {
                this.clearCurrentPositionBlocksUpwards(world, x, 12, z, bb);
                this.replaceAirAndLiquidDownwards(world, cobblestone, x, -1, z, bb);
            }
        }

        this.spawnVillagers(world, bb, 3, 1, 3, 1);
        return true;
    }

    @Override
    protected VillagerRegistry.@NotNull VillagerProfession chooseForgeProfession(int count, VillagerRegistry.@NotNull VillagerProfession prof) {
        return ModVillagersNCR.THAUMATURGE != null ? ModVillagersNCR.THAUMATURGE : prof;
    }
}