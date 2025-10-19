package net.milkev.vanillamultiblockmachines.common.composter;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.milkev.milkevsmultiblocklibrary.common.blockEntities.MultiBlockEntity;
import net.milkev.vanillamultiblockmachines.common.VanillaMultiblockMachines;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ComposterControllerBlockEntity extends MultiBlockEntity {
    
    private int counter = 200;
    
    //current level and max level of composter to create a bonemeal
    private int level = 0;
    private int maxLevel = 7;
    //amount of time it takes to process something once
    private int processTicks = 0;
    private int maxProcessTicks = 15;
    //amount of items processed at the same time
    private int paralellProcess = 3;
    //we will cache the io blocks locations so that they are only obtained once per load of the area and not everytime we need them
    private List<BlockPos> ioList = new ArrayList<>();
    
    
    public ComposterControllerBlockEntity(BlockPos blockPos, BlockState blockState) {
        //for MultiBlockEntities, pass through the multiblock entity reference from wherever you registered it
        super(VanillaMultiblockMachines.COMPOSTER_CONTROLLER_BLOCK_ENTITY, blockPos, blockState);
    }
    
    private void cacheIO() {
        if(isStructureValid()) {
            if(ioList.isEmpty()) {
                findAllOfBlockFromList(List.of(Blocks.BARREL));
            }
        } else {
            ioList = new ArrayList<>();
        }
    }
    
    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, MultiBlockEntity blockEntity) {
        validateStructure();
        processTicks++;
        if(processTicks >= maxProcessTicks) {
            processTicks = 0;
            for(int i = 0; i < paralellProcess; i++) {
                process();
            }
        }
        //ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE
    }

    private void process() {
        consumeItem();
    }
    
    private void consumeItem() {
    }

    //here we will override the validate structure function to add our own logic for if the multiblock is valid
    //we will add checks to make sure the structure contains atleast 2 io blocks
    //for this check, we dont really care where they are, just that there are two of them
    @Override
    public void validateStructure() {
        //we still need to call validate structure
        super.validateStructure();
        //if the structure was found to be valid, we will apply our own logic
        if(isStructureValid()) {
            //there is a few functions to find blocks which are in the structure, here ill use findAllOfBlockFromList to locate our io blocks, if present
            Optional<Map<BlockPos, Block>> test = findAllOfBlockFromList(List.of(Blocks.BARREL));
            //this is an optional, if there are no blocks found, it will be empty
            if(test.isPresent()) {
                //check to see if there is less than 2 io blocks (aka, if its 1. 0 will mean test is empty, and anything 2 or higher will not pass this condition)
                if(test.get().size() < 2) {
                    //we will use invalidateStructure to set the structure to invalid. This requires a mutableText as input
                    //this text will be shown to the player when they right click on the controller block with the multiblock builder
                    //you can also get the result of this using getInvalidReason() if you want to add it to a gui or indicate to the player some other way
                    invalidateStructure(Text.translatable(VanillaMultiblockMachines.MOD_ID + ".composter.insufficient_io"));
                } 
            } else {
                //if test.isEmpty() basically, if the test is empty, then there is no io blocks in our structure.
                invalidateStructure(Text.translatable(VanillaMultiblockMachines.MOD_ID + ".composter.insufficient_io"));
            }
        }
    }

    //this matrix can be any height vertically but MUST be defined as a perfect square horizontally
    @Override
    protected Block[][][][] getStructureMatrixList() {
        Block[] controller = new Block[]{VanillaMultiblockMachines.COMPOSTER_CONTROLLER}; //our controller block
        Block[] walls = new Block[]{VanillaMultiblockMachines.COMPOSTER_WALL, Blocks.CHEST,Blocks.BARREL}; //the blocks that make up most of the structure. In this particular structure, the io blocks can be in any location
        Block[] air = new Block[]{Blocks.AIR}; //use Blocks.AIR for parts of your structure that can be anything, including air. mostly useful if your structure is not a perfect square
        Block[] sVoid = new Block[]{Blocks.STRUCTURE_VOID}; //use Blocks.STRUCTURE_VOID for parts of your structure that MUST be air
        return new Block[][][][]{
                { //y = -1, lowest y level of structure, for our structure the controller is on the "second level", so this is sort of like y = -1
                        {walls, walls, walls},
                        {walls, walls, walls},
                        {walls, walls, walls}
                },
                { //y = 0, our controller is on this layer
                        {walls, walls, walls},
                        {walls, sVoid, walls},
                        {walls, controller, walls}
                },
                { //y = 1, this is above our controller
                        {walls, walls, walls},
                        {walls, sVoid, walls},
                        {walls, walls, walls}
                }
        };
    }

    @Override
    protected boolean structureCanRotateVertically() {
        return false;
    }


}
