package com.lightning.northstar.advancements;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import com.google.gson.JsonObject;
import com.lightning.northstar.Northstar;
import com.simibubi.create.Create;
import com.tterrag.registrate.util.entry.ItemProviderEntry;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class NorthstarAdvancement {

	static final ResourceLocation BACKGROUND = Create.asResource("textures/gui/advancements.png");
	static final String LANG = "advancement." + Northstar.MOD_ID + ".";
	static final String SECRET_SUFFIX = "\u00A77\n(Hidden Advancement)";

	private Advancement.Builder builder;
	private SimpleNorthstarTrigger builtinTrigger;
	private NorthstarAdvancement parent;

	AdvancementHolder datagenResult;

	private String id;
	private String title;
	private String description;

	public NorthstarAdvancement(String id, UnaryOperator<Builder> b) {
		this.builder = Advancement.Builder.advancement();
		this.id = id;

		Builder t = new Builder();
		b.apply(t);
		
		if (!t.externalTrigger) {
			builtinTrigger = NorthstarTriggers.addSimple(id + "_builtin");
			builder.addCriterion("0", builtinTrigger.instance());
		}

		builder.display(t.icon, Component.translatable(titleKey()),
			Component.translatable(descriptionKey()).withStyle(s -> s.withColor(0xDBA213)),
			id.equals("root") ? BACKGROUND : null, t.type.advancementType, t.type.toast, t.type.announce, t.type.hide);

		if (t.type == TaskType.SECRET)
			description += SECRET_SUFFIX;

		NorthstarAdvancements.ENTRIES.add(this);
	}

	private String titleKey() {
		return LANG + id;
	}

	private String descriptionKey() {
		return titleKey() + ".desc";
	}

	public boolean isAlreadyAwardedTo(Player player) {
		if (!(player instanceof ServerPlayer sp))
			return true;
		AdvancementHolder advancementHolder = sp.getServer()
			.getAdvancements()
			.get(Northstar.asResource(id));
		if (advancementHolder == null)
			return true;
		return sp.getAdvancements()
			.getOrStartProgress(advancementHolder)
			.isDone();
	}

	public void awardTo(Player player) {
		if (!(player instanceof ServerPlayer sp))
			return;
		if (builtinTrigger == null)
			throw new UnsupportedOperationException(
				"Advancement " + id + " uses external Triggers, it cannot be awarded directly");
		builtinTrigger.trigger(sp);
	}

	void save(Consumer<AdvancementHolder> t) {
		if (parent != null)
			builder.parent(parent.datagenResult);
		datagenResult = builder.save(t, Northstar.asResource(id)
			.toString());
	}

	void appendToLang(JsonObject object) {
		object.addProperty(titleKey(), title);
		object.addProperty(descriptionKey(), description);
	}

	static enum TaskType {

		SILENT(AdvancementType.TASK, false, false, false),
		NORMAL(AdvancementType.TASK, true, false, false),
		NOISY(AdvancementType.TASK, true, true, false),
		EXPERT(AdvancementType.GOAL, true, true, false),
		SECRET(AdvancementType.GOAL, true, true, true),

		;

		private AdvancementType advancementType;
		private boolean toast;
		private boolean announce;
		private boolean hide;

		private TaskType(AdvancementType advancementType, boolean toast, boolean announce, boolean hide) {
			this.advancementType = advancementType;
			this.toast = toast;
			this.announce = announce;
			this.hide = hide;
		}
	}

	class Builder {

		private TaskType type = TaskType.NORMAL;
		private boolean externalTrigger;
		private int keyIndex;
		private ItemStack icon;

		Builder special(TaskType type) {
			this.type = type;
			return this;
		}

		Builder after(NorthstarAdvancement other) {
			NorthstarAdvancement.this.parent = other;
			return this;
		}

		Builder icon(ItemProviderEntry<?, ?> item) {
			return icon(item.asStack());
		}

		Builder icon(ItemLike item) {
			return icon(new ItemStack(item));
		}

		Builder icon(ItemStack stack) {
			icon = stack;
			return this;
		}

		Builder title(String title) {
			NorthstarAdvancement.this.title = title;
			return this;
		}

		Builder description(String description) {
			NorthstarAdvancement.this.description = description;
			return this;
		}

		Builder whenIconCollected() {
			return externalTrigger(InventoryChangeTrigger.TriggerInstance.hasItems(icon.getItem()));
		}

		Builder whenItemCollected(ItemProviderEntry<?, ?> item) {
			return whenItemCollected(item.asStack()
				.getItem());
		}

		Builder whenItemCollected(ItemLike itemProvider) {
			return externalTrigger(InventoryChangeTrigger.TriggerInstance.hasItems(itemProvider));
		}

		Builder awardedForFree() {
			return externalTrigger(InventoryChangeTrigger.TriggerInstance.hasItems(new ItemLike[] {}));
		}

		Builder externalTrigger(Criterion<?> trigger) {
			builder.addCriterion(String.valueOf(keyIndex), trigger);
			externalTrigger = true;
			keyIndex++;
			return this;
		}

	}

}
