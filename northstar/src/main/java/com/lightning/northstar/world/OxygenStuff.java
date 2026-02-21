package com.lightning.northstar.world;

import com.lightning.northstar.util.NbtCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;

import org.lwjgl.glfw.GLFW;

import java.util.Set;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.NorthstarTags;
import com.lightning.northstar.NorthstarTags.NorthstarItemTags;
import com.lightning.northstar.particle.GlowstoneParticleData;
import com.lightning.northstar.world.dimension.NorthstarPlanets;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class OxygenStuff {
	public static HashMap<BlockPos, Integer> oxygenBlocks = new HashMap<BlockPos, Integer>();
	public static HashMap<Set<BlockPos>,ResourceKey<Level>> oxygenSources = new HashMap<Set<BlockPos>,ResourceKey<Level>>();
	public static HashMap<Set<BlockPos>,ResourceKey<Level>> tickingQueue = new HashMap<Set<BlockPos>,ResourceKey<Level>>();
	public static Set<LivingEntity> oxygenatedEntities = new HashSet<LivingEntity>();
	public static int power = 2000;
	public static int maximumOxy = 2000;
	public static boolean debugMode = false;

	public static boolean hasOxygen(BlockPos pos, ResourceKey<Level> level) {
		if(NorthstarPlanets.getPlanetOxy(level))
			return true;
		if(!oxygenSources.containsValue(level)) {return false;}
    	for(Entry<Set<BlockPos>, ResourceKey<Level>> blocks:	oxygenSources.entrySet()) {
    		if(blocks.getValue() == level) {
    			if(blocks.getKey().contains(pos)) {
    				return true;
    			}
    		}
    	}
    	return false;
	}
	@SubscribeEvent
    public static void onWorldTick(LevelTickEvent.Post event){
		if(!event.getLevel().isClientSide)
			return;
    	long t = event.getLevel().getGameTime();
    	if(InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_O)){
				debugMode = true;
		}else {
			debugMode = false;
		}
    	if(t % 40 == 0 && debugMode) {
    		try {
	    		for(Entry<Set<BlockPos>, ResourceKey<Level>> blocks:	oxygenSources.entrySet()) {
	    			if(blocks.getValue() == event.getLevel().dimension()) {
	    				for(BlockPos pos : blocks.getKey()) {
	    					event.getLevel().addParticle(new GlowstoneParticleData(), pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, 0,0,0);
	    				}
	    			}
	    			
	    		}
    		}catch(Exception e) {
    			//huh
    		}
    	}
    	
    }	
    public static Set<BlockPos> spreadOxy(Level level, Set<BlockPos> list, int maxSize) {
    	List<BlockPos> newBlocks = new ArrayList<BlockPos>();
    	newBlocks.addAll(list);
		for(int i = 0; i < newBlocks.size() && i < maxSize;i++) {
		    	BlockPos pos = newBlocks.get(i);
		    	for(Direction direction : Direction.values()) {
		    		BlockPos blockpos = pos.relative(direction);
		    		if(list.contains(blockpos)) {
		    			continue;
		    		}
		    		if(getIsAir(level.getBlockState(blockpos)) && list.size() < maxSize) 
		    		{list.add(blockpos); newBlocks.add(blockpos);}
		    	}
		}
		return list;   
    }

	public static void removeSource(BlockPos pos, Level level, Set<BlockPos> list, Set<BlockPos> newlist) {
		Set<BlockPos> templist = list;
		oxygenSources.remove(list, level.dimension());
		if(!level.isClientSide) {
			for(BlockPos block : templist) {
				if(!newlist.contains(block)) {
					if(!level.getBlockState(block).isAir()) {
						level.getBlockState(block).tick((ServerLevel) level, block, level.random);
					}
					level.setBlock(block, level.getBlockState(block).updateShape(Direction.NORTH, level.getBlockState(block), level, block, block), 2);
				}
			}
		}
	}
    
    public static List<BlockPos> spreadOxyNew(BlockPos pos, Level level, List<BlockPos> list, int maxSize) {
    	java.util.List<BlockPos> newblockslist = new ArrayList<BlockPos>();
    	boolean flag = false;
        BlockPos.MutableBlockPos blockpos = new BlockPos.MutableBlockPos();
        for(Direction direction : Direction.values()) {
        	blockpos.setWithOffset(pos, direction);
        	BlockPos newpos = new BlockPos(blockpos.getX(), blockpos.getY(), blockpos.getZ());
        	if(list.contains(blockpos))
        		continue;
        	if(getIsAir(level.getBlockState(newpos)) && list.size() < maxSize) 
        	{list.add(newpos); newblockslist.add(newpos);flag = true;}
        }
        if(flag) {
        	int i = 0;
        	while(newblockslist.size() != 0 || list.size() < maxSize) {
        		for(;newblockslist.get(i) == null || list.size() > maxSize; i++) {
        			BlockPos blockpos2 = newblockslist.get(i);
//        			System.out.println(blockpos2);
        			BlockPos.MutableBlockPos mutpos = blockpos2.mutable();
        			for(Direction direction : Direction.values()) {
                		mutpos.setWithOffset(pos, direction);
                		BlockPos newpos = new BlockPos(mutpos.getX(), mutpos.getY(), mutpos.getZ());
                		if(getIsAir(level.getBlockState(newpos)) && list.size() < maxSize && !list.contains(blockpos2)) 
                		{list.add(newpos); newblockslist.add(newpos);}
                	}
                	newblockslist.remove(blockpos2);
                	i--;
        		}
        	}
        }
		return list;   
    }
    public static List<BlockPos> spreadOxy2(Level level, List<BlockPos> list, int maxSize, List<BlockPos> parentList) {
    	java.util.List<BlockPos> newblockslist = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos blockpos = new BlockPos.MutableBlockPos();
        for(int i = 0; i < list.size() && list.size() < maxSize; i++) {
        	BlockPos iPos = list.get(i);
//        	System.out.println(list.size());
        	for(Direction direction : Direction.values()) {
        		blockpos.setWithOffset(iPos, direction);
        		BlockPos newpos = new BlockPos(blockpos.getX(), blockpos.getY(), blockpos.getZ());
        		if(list.contains(newpos) || parentList.contains(newpos))
        			continue;
        		if(getIsAir(level.getBlockState(newpos)) && list.size() < maxSize) 
        		{newblockslist.add(newpos);}
        	}
        }
        parentList.addAll(newblockslist);
		return newblockslist;
    }
	
    public static boolean getIsAir(BlockState state) {
    	boolean slideFlag = false;
    	if(state.getBlock() instanceof SlidingDoorBlock) {
    		slideFlag = state.getValue(SlidingDoorBlock.OPEN);
    	}
        return state.is(NorthstarTags.NorthstarBlockTags.AIR_PASSES_THROUGH.tag) || !state.getFluidState().isEmpty() || slideFlag;
     }
    
    
	public static ItemStack getOxy(LivingEntity entity) {
		for(ItemStack items : entity.getArmorSlots())
		{
			if (items.is(NorthstarTags.NorthstarItemTags.OXYGEN_SOURCES.tag)){
				return items;
			}
		}
		
		
		return new ItemStack(Items.AIR);
		
	}
	
	public static void register() {
	}
	@SuppressWarnings("unused")
	@SubscribeEvent
	public static void onUpdateLivingEntity(EntityTickEvent.Post event) {
		if (!(event.getEntity() instanceof LivingEntity entity)) return;
		Level world = entity.level();
		boolean tick = world.getGameTime() % 20 == 0;
		if (world == null)
			return;
		if(tick) {
			boolean creativeFlag = false;
			if(entity instanceof Player) {
				creativeFlag = ((Player) entity).isCreative();
			}
			if(checkForAir(entity) || NorthstarPlanets.getPlanetOxy(world.dimension()) || creativeFlag) {
				return;
			}
			
			else{
//				System.out.println("clover would like to cry but they have no eyes");
				boolean oxyflag = false;
				int sealedArmorCount = 0;
				for(ItemStack armor : entity.getArmorSlots()) {
					if(armor.is(NorthstarItemTags.OXYGEN_SEALING.tag))
						sealedArmorCount++;
					CompoundTag armorTag = NbtCompat.getTag(armor);
					if(armorTag == null)
						continue;
					if(armorTag.contains("Oxygen") && (armor.is(NorthstarTags.NorthstarItemTags.OXYGEN_SOURCES.tag)) && armorTag.getInt("Oxygen") > 0 && !OxygenStuff.checkForAir(entity)) {
						depleteOxy(armor);
						oxyflag = true;
					}
				}
				if(oxyflag && sealedArmorCount >= 4) {
					if(!oxygenatedEntities.contains(entity)) {
						oxygenatedEntities.add(entity);
					}
					return;
				}
			}
			if(oxygenatedEntities.contains(entity)) {
				oxygenatedEntities.remove(entity);
			}
		}
		
	}
    public static boolean checkForAir(LivingEntity entity) {
    	if(entity.level().isClientSide)
    		return false;
	    	try {
	    		for(Entry<Set<BlockPos>, ResourceKey<Level>> blocks:	oxygenSources.entrySet()) {
	    			if(blocks.getValue() == entity.level().dimension()) {
	    				if((blocks.getKey().contains(entity.blockPosition()) || blocks.getKey().contains(entity.blockPosition().above()))) {
	    					return true;
	    				}
					}
	    		}		
	    	}catch(Exception e) {
	    		//bruh
	    	}
    		
    	
		return false;
	}
	public static void depleteOxy(ItemStack stack) {
		CompoundTag tag = NbtCompat.getOrCreateTag(stack);
		int oxy = tag.getInt("Oxygen");
		int newOxy = Mth.clamp(oxy - 1, 0, 5000);
		tag.remove("Oxygen");
		tag.putInt("Oxygen", newOxy);
		NbtCompat.setTag(stack, tag);
		Component loreComponent = Component.literal("Oxygen: " + newOxy + "mb").setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false));
		stack.set(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(java.util.List.of(loreComponent)));
	}

}
