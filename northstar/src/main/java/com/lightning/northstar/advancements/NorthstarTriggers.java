package com.lightning.northstar.advancements;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.advancements.CriteriaTriggers;

public class NorthstarTriggers {
	
	private static final Map<String, SimpleNorthstarTrigger> triggers = new LinkedHashMap<>();

	public static SimpleNorthstarTrigger addSimple(String id) {
		SimpleNorthstarTrigger trigger = new SimpleNorthstarTrigger();
		triggers.put(id, trigger);
		return trigger;
	}

	public static void register() {
		triggers.forEach((id, trigger) -> CriteriaTriggers.register("northstar:" + id, trigger));
	}
	
}
