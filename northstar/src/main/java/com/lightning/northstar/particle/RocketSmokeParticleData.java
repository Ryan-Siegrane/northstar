package com.lightning.northstar.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.foundation.particle.ICustomParticleDataWithSprite;

import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class RocketSmokeParticleData implements ParticleOptions, ICustomParticleDataWithSprite<RocketSmokeParticleData>  {
	
	public static final MapCodec<RocketSmokeParticleData> CODEC = RecordCodecBuilder.mapCodec(i -> 
	i.group(
		Codec.INT.fieldOf("x").forGetter(p -> p.posX),
		Codec.INT.fieldOf("y").forGetter(p -> p.posY),
		Codec.INT.fieldOf("z").forGetter(p -> p.posZ))
	.apply(i, RocketSmokeParticleData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, RocketSmokeParticleData> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT, p -> p.posX,
		ByteBufCodecs.INT, p -> p.posY,
		ByteBufCodecs.INT, p -> p.posZ,
		RocketSmokeParticleData::new
	);
	
	
	final int posX;
	final int posY;
	final int posZ;
	
	
	public RocketSmokeParticleData(Vec3i pos) {
		this(pos.getX(), pos.getY(), pos.getZ());
	}

	public RocketSmokeParticleData(int posX, int posY, int posZ) {
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
	}

	public RocketSmokeParticleData() {
		this(0, 0, 0);
	}

	@Override
	public ParticleType<?> getType() {
		return NorthstarParticles.ROCKET_SMOKE.get();
	}
	
	@Override
	public MapCodec<RocketSmokeParticleData> getCodec(ParticleType<RocketSmokeParticleData> type) {
		return CODEC;
	}

	@Override
	public StreamCodec<? super RegistryFriendlyByteBuf, RocketSmokeParticleData> getStreamCodec() {
		return STREAM_CODEC;
	}
	@Override
	@OnlyIn(Dist.CLIENT)
	public SpriteParticleRegistration<RocketSmokeParticleData> getMetaFactory() {
		return RocketSmokeParticle.Factory::new;
	}
}
