package com.lightning.northstar.world.features.grower;

import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class ArgyreCeilingTreeGrower {
    public static final TreeGrower GROWER = new TreeGrower(
        "northstar_argyre_ceiling",
        Optional.empty(),
        Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("northstar", "argyre_ceiling"))),
        Optional.empty()
    );
}
