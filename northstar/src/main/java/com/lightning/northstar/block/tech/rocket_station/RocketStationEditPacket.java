package com.lightning.northstar.block.tech.rocket_station;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RocketStationEditPacket extends BlockEntityConfigurationPacket<RocketStationBlockEntity> {

	public static final CustomPacketPayload.Type<RocketStationEditPacket> TYPE =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "rocket_station_edit"));

	public static final StreamCodec<ByteBuf, RocketStationEditPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, p -> p.pos,
			ByteBufCodecs.BOOL, p -> p.tryAssemble != null,
			ByteBufCodecs.BOOL, p -> p.tryAssemble != null ? p.tryAssemble : false,
			(pos, hasAssemble, assemble) -> {
				RocketStationEditPacket pkt = new RocketStationEditPacket(pos);
				if (hasAssemble) pkt.tryAssemble = assemble;
				return pkt;
			}
	);

	Boolean tryAssemble;

	public static RocketStationEditPacket dropSchedule(BlockPos pos) {
		return new RocketStationEditPacket(pos);
	}

	public static RocketStationEditPacket tryAssemble(BlockPos pos) {
		RocketStationEditPacket packet = new RocketStationEditPacket(pos);
		packet.tryAssemble = true;
		return packet;
	}

	public static RocketStationEditPacket tryDisassemble(BlockPos pos) {
		RocketStationEditPacket packet = new RocketStationEditPacket(pos);
		packet.tryAssemble = false;
		return packet;
	}

	public static RocketStationEditPacket configure(BlockPos pos, boolean assemble) {
		RocketStationEditPacket packet = new RocketStationEditPacket(pos);
		packet.tryAssemble = assemble;
		return packet;
	}

	public RocketStationEditPacket(BlockPos pos) {
		super(pos);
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
	protected void applySettings(ServerPlayer player, RocketStationBlockEntity be) {
		Level level = be.getLevel();
		BlockPos blockPos = be.getBlockPos();
		BlockState blockState = level.getBlockState(blockPos);

		if (!(blockState.getBlock() instanceof RocketStationBlock))
			return;

		if (tryAssemble != null && tryAssemble)
			be.queueAssembly(player);
	}
}