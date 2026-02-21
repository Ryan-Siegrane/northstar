package com.lightning.northstar.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.lightning.northstar.item.NorthstarEnchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

@Mixin(Mob.class)
public class MobMixin {

    @Inject(method = "doHurtTarget", at = @At("HEAD"), cancellable = true)
	private void doHurtTarget(Entity pEntity, CallbackInfoReturnable<Boolean> info) {
		Mob mob = (Mob)(Object) this;
		var registry = mob.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		var holderOpt = registry.get(NorthstarEnchantments.FROSTBITE);
		if (holderOpt.isEmpty()) return;
		int i = EnchantmentHelper.getEnchantmentLevel(holderOpt.get(), mob);
		if (i > 0) {
			pEntity.setTicksFrozen((i * 80) + 150);
		}
	}

}
