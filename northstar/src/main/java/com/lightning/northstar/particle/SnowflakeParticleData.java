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

public class SnowflakeParticleData implements ParticleOptions, ICustomParticleDataWithSprite<SnowflakeParticleData>  {
	
	public static final MapCodec<SnowflakeParticleData> CODEC = RecordCodecBuilder.mapCodec(i -> 
	i.group(
		Codec.INT.fieldOf("x").forGetter(p -> p.posX),
		Codec.INT.fieldOf("y").forGetter(p -> p.posY),
		Codec.INT.fieldOf("z").forGetter(p -> p.posZ))
	.apply(i, SnowflakeParticleData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, SnowflakeParticleData> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT, p -> p.posX,
		ByteBufCodecs.INT, p -> p.posY,
		ByteBufCodecs.INT, p -> p.posZ,
		SnowflakeParticleData::new
	);
	
	
	final int posX;
	final int posY;
	final int posZ;
	
	
	public SnowflakeParticleData(Vec3i pos) {
		this(pos.getX(), pos.getY(), pos.getZ());
	}

	public SnowflakeParticleData(int posX, int posY, int posZ) {
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
	}

	public SnowflakeParticleData() {
		this(0, 0, 0);
	}

	@Override
	public ParticleType<?> getType() {
		return NorthstarParticles.SNOWFLAKE.get();
	}
	
	@Override
	public MapCodec<SnowflakeParticleData> getCodec(ParticleType<SnowflakeParticleData> type) {
		return CODEC;
	}

	@Override
	public StreamCodec<? super RegistryFriendlyByteBuf, SnowflakeParticleData> getStreamCodec() {
		return STREAM_CODEC;
	}
	@Override
	@OnlyIn(Dist.CLIENT)
	public SpriteParticleRegistration<SnowflakeParticleData> getMetaFactory() {
		return SnowflakeParticle.Factory::new;
	}
}
