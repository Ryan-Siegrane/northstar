package com.lightning.northstar.block.tech.electrolysis_machine;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.item.NorthstarRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class ElectrolysisRecipe extends StandardProcessingRecipe<RecipeInput>  {

	static int counter = 0;
	
	public static ElectrolysisRecipe create(SizedFluidIngredient from, FluidStack toL, FluidStack toR, String name) {
		ResourceLocation recipeId = Northstar.asResource(name);
		return new StandardProcessingRecipe.Builder<>(ElectrolysisRecipe::new, recipeId)
			.withFluidIngredients(from)
			.withFluidOutputs(toL, toR)
			.build();
	}	

	protected ElectrolysisRecipe(IRecipeTypeInfo type, ProcessingRecipeParams params) {
		super(type, params);
	}

	public ElectrolysisRecipe(ProcessingRecipeParams params) {
		this(NorthstarRecipeTypes.ELECTROLYSIS, params);
	}

	@Override
	protected int getMaxInputCount() {
		return 9;
	}

	@Override
	protected int getMaxOutputCount() {
		return 4;
	}

	@Override
	protected int getMaxFluidInputCount() {
		return 2;
	}

	@Override
	protected int getMaxFluidOutputCount() {
		return 2;
	}
	
	@Override
	public boolean matches(RecipeInput pContainer, Level pLevel) {
		return true;
	}

}
