package com.lightning.northstar.block.tech.temperature_regulator;

import com.lightning.northstar.Northstar;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.BasePacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class TemperatureRegulatorEditPacket extends BlockEntityConfigurationPacket<TemperatureRegulatorBlockEntity> {

	public static final CustomPacketPayload.Type<TemperatureRegulatorEditPacket> TYPE =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "temp_regulator_edit"));

	public static final StreamCodec<ByteBuf, TemperatureRegulatorEditPacket> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public TemperatureRegulatorEditPacket decode(ByteBuf buf) {
			BlockPos pos = BlockPos.STREAM_CODEC.decode(buf);
			int offX = ByteBufCodecs.VAR_INT.decode(buf);
			int offY = ByteBufCodecs.VAR_INT.decode(buf);
			int offZ = ByteBufCodecs.VAR_INT.decode(buf);
			int sizeX = ByteBufCodecs.VAR_INT.decode(buf);
			int sizeY = ByteBufCodecs.VAR_INT.decode(buf);
			int sizeZ = ByteBufCodecs.VAR_INT.decode(buf);
			int temp = ByteBufCodecs.VAR_INT.decode(buf);
			boolean envFill = ByteBufCodecs.BOOL.decode(buf);
			return new TemperatureRegulatorEditPacket(pos, offX, offY, offZ, sizeX, sizeY, sizeZ, temp, envFill);
		}

		@Override
		public void encode(ByteBuf buf, TemperatureRegulatorEditPacket pkt) {
			BlockPos.STREAM_CODEC.encode(buf, pkt.pos);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.offsetX);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.offsetY);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.offsetZ);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.sizeChangeX);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.sizeChangeY);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.sizeChangeZ);
			ByteBufCodecs.VAR_INT.encode(buf, pkt.temp);
			ByteBufCodecs.BOOL.encode(buf, pkt.envFill);
		}
	};

	int offsetX;
	int offsetY;
	int offsetZ;
	int sizeChangeX;
	int sizeChangeY;
	int sizeChangeZ;
	int temp;
	boolean envFill;

	public static TemperatureRegulatorEditPacket changeStuff(BlockPos pos, int X, int Y, int Z, int sizeX, int sizeY, int sizeZ, int tempChange, boolean envFill) {
		return new TemperatureRegulatorEditPacket(pos, X, Y, Z, sizeX, sizeY, sizeZ, tempChange, envFill);
	}

	public TemperatureRegulatorEditPacket(BlockPos pos, int offX, int offY, int offZ, int sizeX, int sizeY, int sizeZ, int tempChange, boolean envFill) {
		super(pos);
		this.offsetX = offX;
		this.offsetY = offY;
		this.offsetZ = offZ;
		this.sizeChangeX = sizeX;
		this.sizeChangeY = sizeY;
		this.sizeChangeZ = sizeZ;
		this.temp = tempChange;
		this.envFill = envFill;
	}

	@Override
	@SuppressWarnings("unchecked")
	public BasePacketPayload.PacketTypeProvider getTypeProvider() {
		return new BasePacketPayload.PacketTypeProvider() {
			@Override
			public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> getType() {
				return (CustomPacketPayload.Type<T>) TYPE;
			}
		};
	}

	@Override
	protected void applySettings(ServerPlayer player, TemperatureRegulatorBlockEntity be) {
		be.changeTemp(temp);
		be.changeSize(sizeChangeX, sizeChangeY, sizeChangeZ, offsetX, offsetY, offsetZ, envFill);
	}
}