package com.lightning.northstar.item.armor;

import javax.annotation.Nullable;

import com.lightning.northstar.item.NorthstarCreativeModeTab;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
// REMOVED: EDefaultLoopTypes removed in GeckoLib 4 - use RawAnimation.begin().thenLoop()/thenPlay()
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
// REMOVED: AnimatableManager.ControllerRegistrar removed in GeckoLib 4 - use AnimatableManager.ControllerRegistrar
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.item.GeoArmorItem;
import software.bernie.geckolib.util.GeckoLibUtil;

public class BrokenIronSpaceSuitArmorItem extends GeoArmorItem implements GeoAnimatable{
	private AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
	public static final EquipmentSlot SLOT = EquipmentSlot.CHEST;
	
	public BrokenIronSpaceSuitArmorItem(ArmorMaterial materialIn, EquipmentSlot slot, Properties builder) {
		super(materialIn, slot, builder);
	}

	// Predicate runs every frame
    private <P extends GeoAnimatable> PlayState predicate(AnimationState<P> event) {
        event.getController().setAnimation(new RawAnimation().addAnimation("idle", EDefaultLoopTypes.LOOP));
        return PlayState.CONTINUE;
    }

	// All you need to do here is add your animation controllers to the
	// AnimatableManager.ControllerRegistrar
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.addAnimationController(new AnimationController<BrokenIronSpaceSuitArmorItem>(this, "controller", 20, this::predicate));
	}
	@Override
	public AnimatableInstanceCache getFactory() {
		return this.factory;
	}
	
	public static boolean hasChestplateOn(Player player) {
        ItemStack chestplate = player.getInventory().getArmor(2);
        return !chestplate.isEmpty();
    }
    
    public static boolean hasCorrectChestplateOn(ArmorMaterial material, Player player) {
        for (ItemStack armorStack: player.getInventory().armor) {
            if(!(armorStack.getItem() instanceof ArmorItem)) {
                return false;
            }
        }
        
        ArmorItem chestplate = ((ArmorItem)player.getInventory().getArmor(2).getItem());
        return chestplate.getMaterial() == material;
    }
	@Override
	public boolean canBeDepleted() {
		return true;
	}

	@Override
	public boolean isEnchantable(ItemStack p_77616_1_) {
		return true;
	}
}