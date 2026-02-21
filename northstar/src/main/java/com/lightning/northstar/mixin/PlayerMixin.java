package com.lightning.northstar.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.lightning.northstar.item.NorthstarEnchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

@Mixin(Player.class)
public class PlayerMixin {

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
	private void attack(Entity pTarget, CallbackInfo info) {
        Player self = (Player)(Object) this;
        var registry = self.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var holderOpt = registry.get(NorthstarEnchantments.FROSTBITE);
        if (holderOpt.isEmpty()) return;
        int j = EnchantmentHelper.getEnchantmentLevel(holderOpt.get(), self);
        if (j > 0 && pTarget instanceof LivingEntity) {
            pTarget.setTicksFrozen((j * 80) + 150);
        }
	}
	
}
