package com.lightning.northstar.item.armor;

import javax.annotation.Nullable;

import com.lightning.northstar.NorthstarTags.NorthstarItemTags;
import com.lightning.northstar.world.OxygenStuff;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MartianSteelSpaceSuitArmorItem extends ArmorItem implements GeoItem {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	public static final EquipmentSlot SLOT = EquipmentSlot.CHEST;
	
	public MartianSteelSpaceSuitArmorItem(Holder<ArmorMaterial> materialIn, Type type, Properties builder) {
		super(materialIn, type, builder);
	}

	private <P extends GeoItem> PlayState predicate(AnimationState<P> event) {
		event.getController().setAnimation(RawAnimation.begin().thenLoop("idle"));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "controller", 20, this::predicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
	
	public static boolean hasChestplateOn(Player player) {
		ItemStack chestplate = player.getInventory().getArmor(2);
		return !chestplate.isEmpty();
	}
	
	public static boolean hasCorrectChestplateOn(Holder<ArmorMaterial> material, Player player) {
		for (ItemStack armorStack : player.getInventory().armor) {
			if (!(armorStack.getItem() instanceof ArmorItem)) {
				return false;
			}
		}
		
		ArmorItem chestplate = ((ArmorItem) player.getInventory().getArmor(2).getItem());
		return chestplate.getMaterial() == material;
	}

	public static int getRemainingAir(ItemStack stack) {
		net.minecraft.nbt.CompoundTag tag = com.lightning.northstar.util.NbtCompat.getOrCreateTag(stack);
		return tag.getInt("Air");
	}

	@Nullable
	public static MartianSteelSpaceSuitArmorItem getWornBy(Entity entity) {
		if (!(entity instanceof LivingEntity livingEntity)) {
			return null;
		}
		if (!(livingEntity.getItemBySlot(SLOT).getItem() instanceof MartianSteelSpaceSuitArmorItem item)) {
			return null;
		}
		return item;
	}

	@Override
	public boolean isEnchantable(ItemStack p_77616_1_) {
		return true;
	}
}
