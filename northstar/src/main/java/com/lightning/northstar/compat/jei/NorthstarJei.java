package com.lightning.northstar.compat.jei;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.block.NorthstarTechBlocks;
import com.lightning.northstar.block.tech.circuit_engraver.EngravingRecipe;
import com.lightning.northstar.block.tech.electrolysis_machine.ElectrolysisRecipe;
import com.lightning.northstar.block.tech.ice_box.FreezingRecipe;
import com.lightning.northstar.compat.jei.category.ElectrolysisCategory;
import com.lightning.northstar.compat.jei.category.EngravingCategory;
import com.lightning.northstar.compat.jei.category.FreezingCategory;
import com.lightning.northstar.item.NorthstarRecipeTypes;
import com.simibubi.create.AllFluids;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;

@JeiPlugin
@SuppressWarnings("unused")
@ParametersAreNonnullByDefault
public class NorthstarJei implements IModPlugin {

	private static final ResourceLocation ID = Northstar.asResource("jei_plugin");

	private final List<CreateRecipeCategory<?>> northstarCategories = new ArrayList<>();
	private IIngredientManager ingredientManager;

	private void loadCategories() {
		northstarCategories.clear();

		northstarCategories.add(builder(EngravingRecipe.class)
		.addTypedRecipes(NorthstarRecipeTypes.ENGRAVING)
		.catalyst(NorthstarTechBlocks.CIRCUIT_ENGRAVER::get)
		.itemIcon(NorthstarTechBlocks.CIRCUIT_ENGRAVER.get())
		.emptyBackground(177, 70)
		.build(Northstar.asResource("engraving"), EngravingCategory::new));

		northstarCategories.add(builder(FreezingRecipe.class)
		.addTypedRecipes(NorthstarRecipeTypes.FREEZING)
		.catalyst(NorthstarTechBlocks.ICE_BOX::get)
		.itemIcon(NorthstarTechBlocks.ICE_BOX.get())
		.emptyBackground(177, 70)
		.build(Northstar.asResource("freezing"), FreezingCategory::new));

		northstarCategories.add(builder(ElectrolysisRecipe.class)
		.addRecipes(() -> ElectrolysisCategory.RECIPES)
		.catalyst(NorthstarTechBlocks.ELECTROLYSIS_MACHINE::get)
		.itemIcon(NorthstarTechBlocks.ELECTROLYSIS_MACHINE.get())
		.emptyBackground(177, 70)
		.build(Northstar.asResource("electrolysis"), ElectrolysisCategory::new));

	}

	private <T extends Recipe<? extends RecipeInput>> CreateRecipeCategory.Builder<T> builder(Class<? extends T> recipeClass) {
		return new CreateRecipeCategory.Builder<>(recipeClass);
	}

	@Override
	@Nonnull
	public ResourceLocation getPluginUid() {
		return ID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		loadCategories();
		registration.addRecipeCategories(northstarCategories.toArray(IRecipeCategory[]::new));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		ingredientManager = registration.getIngredientManager();

		northstarCategories.forEach(c -> c.registerRecipes(registration));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		northstarCategories.forEach(c -> c.registerCatalysts(registration));
	}

	@Override
	public <T> void registerFluidSubtypes(ISubtypeRegistration registration, IPlatformFluidHelper<T> platformFluidHelper) {
		// PotionFluid subtypes are already registered by Create's own JEI plugin
	}

}
