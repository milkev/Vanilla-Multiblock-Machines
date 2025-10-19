package net.milkev.vanillamultiblockmachines.common.composter;

import com.mojang.serialization.MapCodec;
import net.milkev.milkevsmultiblocklibrary.common.MilkevsMultiBlockLibrary;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class ComposterControllerBlock extends BlockWithEntity implements BlockEntityProvider {
    
    public ComposterControllerBlock(Settings settings) {
        super(settings);
    }

    //ima be real idk what "codec" its talking about, if this matters lmk but from what ive been able to find its just kinda... here
    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return null;
    }

    @Override
    public ActionResult onUse(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, BlockHitResult blockHitResult) {
        //no server no do anything, if multiblock builder in hand no do anything
        if(world.isClient || playerEntity.getStackInHand(playerEntity.getActiveHand()).getItem() == MilkevsMultiBlockLibrary.MULTIBLOCK_BUILDER) {return ActionResult.SUCCESS;}
        //get the block entity using an instanceof for safety
        if(world.getBlockEntity(blockPos) instanceof ComposterControllerBlockEntity composterControllerBlockEntity) {
            if (composterControllerBlockEntity.isStructureValid()) {
                //TODO open the composter controllers gui on right click
                //playerEntity.openHandledScreen();
                //TODO remove once gui is in place
                playerEntity.sendMessage(Text.of("no gui yet sorry"), true);
                return ActionResult.CONSUME;
            } else {
                //here we will get the invalid reason for the multiblock and display it to the player when they right click the block
                playerEntity.sendMessage(composterControllerBlockEntity.getInvalidReason(), true);
                return ActionResult.PASS;
            }
        }
        return ActionResult.PASS;
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (world1, pos, state1, blockEntity) -> {
            if (blockEntity instanceof BlockEntityTicker blockEntityTicker) {
                //we use this so that our block entity can tick
                blockEntityTicker.tick(world1, pos, state1, blockEntity);
            }
        };
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new ComposterControllerBlockEntity(blockPos, blockState);
    }
}
