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

public class ColdAirParticleData implements ParticleOptions, ICustomParticleDataWithSprite<ColdAirParticleData>  {
	
	public static final MapCodec<ColdAirParticleData> CODEC = RecordCodecBuilder.mapCodec(i -> 
	i.group(
		Codec.INT.fieldOf("x").forGetter(p -> p.posX),
		Codec.INT.fieldOf("y").forGetter(p -> p.posY),
		Codec.INT.fieldOf("z").forGetter(p -> p.posZ))
	.apply(i, ColdAirParticleData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, ColdAirParticleData> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT, p -> p.posX,
		ByteBufCodecs.INT, p -> p.posY,
		ByteBufCodecs.INT, p -> p.posZ,
		ColdAirParticleData::new
	);
	
	
	final int posX;
	final int posY;
	final int posZ;
	
	
	public ColdAirParticleData(Vec3i pos) {
		this(pos.getX(), pos.getY(), pos.getZ());
	}

	public ColdAirParticleData(int posX, int posY, int posZ) {
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
	}

	public ColdAirParticleData() {
		this(0, 0, 0);
	}

	@Override
	public ParticleType<?> getType() {
		return NorthstarParticles.COLD_AIR.get();
	}
	
	@Override
	public MapCodec<ColdAirParticleData> getCodec(ParticleType<ColdAirParticleData> type) {
		return CODEC;
	}

	@Override
	public StreamCodec<? super RegistryFriendlyByteBuf, ColdAirParticleData> getStreamCodec() {
		return STREAM_CODEC;
	}
	@Override
	@OnlyIn(Dist.CLIENT)
	public SpriteParticleRegistration<ColdAirParticleData> getMetaFactory() {
		return ColdAirParticle.Factory::new;
	}
}
