package net.milkev.vanillamultiblockmachines.common;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.milkev.milkevsmultiblocklibrary.common.MilkevsMultiBlockLibrary;
import net.milkev.vanillamultiblockmachines.common.composter.ComposterControllerBlockEntity;
import net.milkev.vanillamultiblockmachines.common.composter.ComposterControllerBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class VanillaMultiblockMachines implements ModInitializer {

	public static final String MOD_ID = "vanillamultiblockmachines";
	
	public static ComposterControllerBlock COMPOSTER_CONTROLLER = new ComposterControllerBlock(AbstractBlock.Settings.create().strength(4, 5));
	public static BlockEntityType<ComposterControllerBlockEntity> COMPOSTER_CONTROLLER_BLOCK_ENTITY = BlockEntityType.Builder.create(ComposterControllerBlockEntity::new, COMPOSTER_CONTROLLER).build();
	//make block model that just uses the vanilla composter side texture on all 5 sides except the bottom, use the bottom texture of the composter on the bottom
	public static Block COMPOSTER_WALL = new Block(AbstractBlock.Settings.create().strength(4, 5));
	
	@Override
	public void onInitialize() {
		
		//register as normal
		RegisterBlockItem("composter_multiblock_controller", COMPOSTER_CONTROLLER, new Item.Settings(), ItemGroups.FUNCTIONAL);
		RegisterBlockEntity("composter_multiblock_controller_block_entity", COMPOSTER_CONTROLLER_BLOCK_ENTITY);
		RegisterBlockItem("composter_multiblock_wall", COMPOSTER_WALL, new Item.Settings(), ItemGroups.FUNCTIONAL);
		//call this with a reference to your block entity. This is what makes the preview render work. If you dont care for the preview, just dont do this.
		MilkevsMultiBlockLibrary.registerMultiblock(COMPOSTER_CONTROLLER_BLOCK_ENTITY);
		
		System.out.println(MOD_ID + " Initialized");
	}
	
	public static Identifier id(String id) {
		return Identifier.of(MOD_ID, id);
	}

	private void RegisterItem(String id, Item object, RegistryKey<ItemGroup> group) {
		Registry.register(Registries.ITEM, id(id), object);
		AddToGroup(group, object);
	}

	private void RegisterBlockItem(String ID, Block block, Item.Settings settings, RegistryKey<ItemGroup> group) {
		Registry.register(Registries.BLOCK, id(ID), block);
		RegisterItem(ID, new BlockItem(block, settings), group);
	}

	private void AddToGroup(RegistryKey<ItemGroup> group, ItemConvertible item) {
		ItemGroupEvents.modifyEntriesEvent(group).register(content -> {
			content.add(item);
		});
	}
	
	private void RegisterBlockEntity(String id, BlockEntityType<?> blockEntityType) {
		Registry.register(Registries.BLOCK_ENTITY_TYPE, id(id), blockEntityType);
	}

}
