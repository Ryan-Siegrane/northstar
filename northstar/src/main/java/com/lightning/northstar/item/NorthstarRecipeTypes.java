package com.lightning.northstar.item;

import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.ImmutableSet;
import com.lightning.northstar.Northstar;
import com.lightning.northstar.block.tech.circuit_engraver.EngravingRecipe;
import com.lightning.northstar.block.tech.electrolysis_machine.ElectrolysisRecipe;
import com.lightning.northstar.block.tech.ice_box.FreezingRecipe;
import com.simibubi.create.Create;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import com.lightning.northstar.util.Lang;
import net.createmod.catnip.registry.RegisteredObjectsHelper;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

public enum NorthstarRecipeTypes implements IRecipeTypeInfo {
	
	ENGRAVING(EngravingRecipe::new),
	ELECTROLYSIS(ElectrolysisRecipe::new),
	FREEZING(FreezingRecipe::new);
	
	private final ResourceLocation id;
	private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializerObject;
	@Nullable
	private final Supplier<RecipeType<?>> typeObject;
	private final Supplier<RecipeType<?>> type;
	
	NorthstarRecipeTypes(Supplier<RecipeSerializer<?>> serializerSupplier, Supplier<RecipeType<?>> typeSupplier, boolean registerType) {
		String name = Lang.asId(name());
		id = Create.asResource(name);
		serializerObject = Registers.SERIALIZER_REGISTER.register(name, serializerSupplier);
		if (registerType) {
			typeObject = Registers.TYPE_REGISTER.register(name, typeSupplier);
			type = typeObject;
		} else {
			typeObject = null;
			type = typeSupplier;
		}
	}
	NorthstarRecipeTypes(Supplier<RecipeSerializer<?>> serializerSupplier) {
		String name = Lang.asId(name());
		id = Northstar.asResource(name);
		serializerObject = Registers.SERIALIZER_REGISTER.register(name, serializerSupplier);
		typeObject = Registers.TYPE_REGISTER.register(name, () -> RecipeType.simple(id));
		type = typeObject;
	}

	NorthstarRecipeTypes(StandardProcessingRecipe.Factory<?> processingFactory) {
		this(() -> new StandardProcessingRecipe.Serializer<>(processingFactory));
	}
	public static void register(IEventBus modEventBus) {
		ShapedRecipePattern.setCraftingSize(9, 9);
		Registers.SERIALIZER_REGISTER.register(modEventBus);
		Registers.TYPE_REGISTER.register(modEventBus);
	}
	

	@Override
	public ResourceLocation getId() {
		return id;
	}
	@SuppressWarnings("unchecked")
	@Override
	public <T extends RecipeSerializer<?>> T getSerializer() {
		return (T) serializerObject.get();
	}

	@SuppressWarnings("unchecked")
	@Override
	public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
		return (RecipeType<R>) type.get();
	}
	public <I extends RecipeInput, R extends Recipe<I>> Optional<RecipeHolder<R>> find(I inv, Level world) {
		return world.getRecipeManager()
			.getRecipeFor(getType(), inv, world);
	}
	public static final Set<ResourceLocation> RECIPE_DENY_SET =
			ImmutableSet.of(ResourceLocation.fromNamespaceAndPath("occultism", "spirit_trade"), ResourceLocation.fromNamespaceAndPath("occultism", "ritual"));

		public static boolean shouldIgnoreInAutomation(RecipeHolder<?> recipe) {
			RecipeSerializer<?> serializer = recipe.value().getSerializer();
			if (serializer != null && RECIPE_DENY_SET.contains(RegisteredObjectsHelper.getKeyOrThrow(serializer)))
				return true;
			return recipe.id()
				.getPath()
				.endsWith("_manual_only");
		}

	
	private static class Registers {
		private static final DeferredRegister<RecipeSerializer<?>> SERIALIZER_REGISTER = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Northstar.MOD_ID);
		private static final DeferredRegister<RecipeType<?>> TYPE_REGISTER = DeferredRegister.create(Registries.RECIPE_TYPE, Northstar.MOD_ID);
	}

}
