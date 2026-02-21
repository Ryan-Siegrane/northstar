package com.lightning.northstar.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lightning.northstar.NorthstarTags.NorthstarBlockTags;
import com.lightning.northstar.NorthstarTags.NorthstarEntityTags;
import com.lightning.northstar.block.NorthstarBlocks;
import com.lightning.northstar.fluids.NorthstarFluids;
import com.lightning.northstar.world.OxygenStuff;
import com.lightning.northstar.world.TemperatureStuff;
import com.lightning.northstar.advancements.NorthstarAdvancements;
import com.lightning.northstar.world.dimension.NorthstarDimensions;
import com.lightning.northstar.world.dimension.NorthstarPlanets;

import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;

@Mixin(LivingEntity.class)
public class OxygenAndTempEntityMixin {
	int oxyHurtBuffer = 70;
	int tempHurtBuffer = 70;
	protected Object2DoubleMap<net.neoforged.neoforge.fluids.FluidType> forgeFluidTypeHeight = new Object2DoubleArrayMap<>(net.neoforged.neoforge.fluids.FluidType.SIZE.get());

    @Inject(method = "tick", at = @At("TAIL"))
    public void northstar$tick(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if(entity instanceof ZombifiedPiglin)
        	return;
        
        if(entity.level().isClientSide)
        	return;
        ResourceKey<Level> dim = entity.level().dimension();
        // Early return for non-Northstar dimensions to avoid unnecessary work every tick
        if(dim != NorthstarDimensions.MARS_DIM_KEY && dim != NorthstarDimensions.MOON_DIM_KEY
        		&& dim != NorthstarDimensions.VENUS_DIM_KEY && dim != NorthstarDimensions.MERCURY_DIM_KEY
        		&& dim != NorthstarDimensions.EARTH_ORBIT_DIM_KEY)
        	return;
        boolean posHasAir = OxygenStuff.checkForAir(entity);
        if(entity.canBreatheUnderwater()) {posHasAir = true;}
        boolean oxygenated = OxygenStuff.oxygenatedEntities.contains(entity) || NorthstarEntityTags.DOESNT_REQUIRE_OXYGEN.matches(entity);
        int temp = checkTemp(entity);
        boolean hasInsulation = TemperatureStuff.hasInsulation(entity);
        boolean hasHeatProtection = TemperatureStuff.hasHeatProtection(entity);
        boolean creativeCheck = false;
        if(entity instanceof ServerPlayer svp) {
        	creativeCheck = svp.isCreative();
        }
        
        if(posHasAir)
        {oxyHurtBuffer = 40;}
        if(temp > -32 && temp < 300)
        {tempHurtBuffer = 40;}
        
        if(oxyHurtBuffer > 0 ){oxyHurtBuffer--;}
        if(tempHurtBuffer > 0 ){tempHurtBuffer--;}
        
        if (!NorthstarPlanets.getPlanetOxy(dim) && !posHasAir && !oxygenated && !NorthstarEntityTags.DOESNT_REQUIRE_OXYGEN.matches(entity) && oxyHurtBuffer <= 0 && !creativeCheck)
        {entity.hurt(entity.damageSources().drown(), 2f);}
        if (temp < -32 && !entity.isSpectator() && !hasInsulation && tempHurtBuffer <= 0 && !creativeCheck && !NorthstarEntityTags.CAN_SURVIVE_COLD.matches(entity))
        {boolean flag = entity.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES);
        int j = flag ? 7 : 2;
        entity.hurt(entity.damageSources().freeze(), (float)j);
        entity.setTicksFrozen(entity.getTicksRequiredToFreeze());}
        if (temp > 300 && !entity.isOnFire() && !entity.fireImmune() && !hasHeatProtection && tempHurtBuffer <= 0)
        {entity.igniteForSeconds(5);}
        if(entity.level() instanceof ServerLevel) {
        	if(dim == NorthstarDimensions.EARTH_ORBIT_DIM_KEY && entity.getY() < -10) {
                ServerLevel newLevel = entity.level().getServer().getLevel(Level.END);
                net.minecraft.world.level.portal.DimensionTransition transition = new net.minecraft.world.level.portal.DimensionTransition(
                    newLevel, entity.position(), entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(),
                    net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING);
                entity.changeDimension(transition);
        	}
        	if (entity instanceof Player plyer) {
        		if (dim == NorthstarDimensions.MOON_DIM_KEY && !NorthstarAdvancements.getOneSmallStepAdvancement().isAlreadyAwardedTo(plyer)) {
        			if(plyer.level().getBlockState(plyer.blockPosition().below()).is(NorthstarBlockTags.MOON_BLOCKS.tag)) {
        				NorthstarAdvancements.getOneSmallStepAdvancement().awardTo(plyer);
        			}
            		
            	} else if (dim == NorthstarDimensions.MARS_DIM_KEY && !NorthstarAdvancements.getOneGiantLeapAdvancement().isAlreadyAwardedTo(plyer)) {
        			if(plyer.level().getBlockState(plyer.blockPosition().below()).is(NorthstarBlockTags.MARS_BLOCKS.tag)) {
        				NorthstarAdvancements.getOneGiantLeapAdvancement().awardTo(plyer);
        			}
            	}
        	}
        }
        if(getFluidAtPos(entity, entity.level()) == NorthstarFluids.SULFURIC_ACID.get() || getFluidAtPos(entity, entity.level()) == NorthstarFluids.SULFURIC_ACID.getSource().getSource()) {
        	sulfurBurn(entity, entity.getRandom());
        }
        // Venus acid rain damage - deal damage to entities exposed to rain on Venus
        if(dim == NorthstarDimensions.VENUS_DIM_KEY && entity.level() instanceof ServerLevel serverLevel) {
        	if(serverLevel.isRaining() && entity.level().canSeeSky(entity.blockPosition())
        		&& !entity.isSpectator() && !creativeCheck && !entity.fireImmune()) {
        		if(entity.tickCount % 20 == 0) {
        			entity.hurt(entity.damageSources().magic(), 1.0F);
        		}
        	}
        }
    }
	
	
	public void sulfurBurn(Entity entity, RandomSource rando) {
        if (entity.hurt(entity.damageSources().lava(), 6.0F)) {
        	entity.playSound(SoundEvents.GENERIC_BURN, 0.4F, 2.0F + rando.nextFloat() * 0.4F);
         }
	}
	public Fluid getFluidAtPos(Entity entity, Level level) {
		float height = level.getBlockState(entity.blockPosition()).getFluidState().getType().getHeight(level.getFluidState(entity.blockPosition()), level, entity.blockPosition());
		if(height + entity.blockPosition().getY() > entity.position().y)
		{return level.getBlockState(entity.blockPosition()).getFluidState().getType();}
		else{return null;}
	}
   
    
    private static int checkTemp(LivingEntity entity) {
    	return TemperatureStuff.getTempForEntity(entity);    	
    }
    
    
}
