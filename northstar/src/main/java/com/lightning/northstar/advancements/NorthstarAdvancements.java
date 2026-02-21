package com.lightning.northstar.advancements;

import static com.lightning.northstar.advancements.NorthstarAdvancement.TaskType.SILENT;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import org.slf4j.Logger;

import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import com.lightning.northstar.block.NorthstarBlocks;
import com.mojang.logging.LogUtils;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public class NorthstarAdvancements implements DataProvider {

	public static final List<NorthstarAdvancement> ENTRIES = new ArrayList<>();
	
	// Lazy-initialized advancements (deferred to avoid circular init dependencies)
	private static NorthstarAdvancement ROOT;
	private static NorthstarAdvancement ONE_SMALL_STEP;
	private static NorthstarAdvancement ONE_GIANT_LEAP;
	
	private static synchronized void ensureAdvancementsInitialized() {
		if (ROOT != null) return; // Already initialized
		
		ROOT = create("root", b -> b.icon(NorthstarBlocks.TELESCOPE.get().asItem())
				.title("Welcome to Northstar!")
				.description("Shoot for the stars!")
				.awardedForFree()
				.special(SILENT));
		
		ONE_SMALL_STEP = create("one_small_step", b -> b.icon(NorthstarBlocks.MOON_SAND.get().asItem())
				.title("One Small Step")
				.description("Set foot on the moon")
				.after(ROOT));
		
		ONE_GIANT_LEAP = create("one_giant_leap", b -> b.icon(NorthstarBlocks.MARS_SAND.get().asItem())
				.title("One Giant Leap")
				.description("Set foot on Mars")
				.after(ONE_SMALL_STEP));
	}
	
	public static NorthstarAdvancement getRootAdvancement() {
		ensureAdvancementsInitialized();
		return ROOT;
	}
	
	public static NorthstarAdvancement getOneSmallStepAdvancement() {
		ensureAdvancementsInitialized();
		return ONE_SMALL_STEP;
	}
	
	public static NorthstarAdvancement getOneGiantLeapAdvancement() {
		ensureAdvancementsInitialized();
		return ONE_GIANT_LEAP;
	}
	
	private static NorthstarAdvancement create(String id, UnaryOperator<NorthstarAdvancement.Builder> b) {
		return new NorthstarAdvancement(id, b);
	}

	// Datagen

	private static final Logger LOGGER = LogUtils.getLogger();
	private final PackOutput packOutput;

	public NorthstarAdvancements(PackOutput packOutput) {
		this.packOutput = packOutput;
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		Set<ResourceLocation> set = Sets.newHashSet();
		Consumer<AdvancementHolder> consumer = (holder) -> {
			if (!set.add(holder.id()))
				throw new IllegalStateException("Duplicate advancement " + holder.id());
		};

		for (NorthstarAdvancement advancement : ENTRIES)
			advancement.save(consumer);
		
		return CompletableFuture.completedFuture(null);
	}

	@Override
	public String getName() {
		return "Northstar's Advancements";
	}

	public static JsonObject provideLangEntries() {
		JsonObject object = new JsonObject();
		for (NorthstarAdvancement advancement : ENTRIES)
			advancement.appendToLang(object);
		return object;
	}

	public static void register() {}

}
