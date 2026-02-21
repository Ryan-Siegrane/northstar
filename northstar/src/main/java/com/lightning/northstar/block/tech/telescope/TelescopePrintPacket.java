package com.lightning.northstar.block.tech.telescope;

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

public class TelescopePrintPacket extends BlockEntityConfigurationPacket<TelescopeBlockEntity> {

	public static final CustomPacketPayload.Type<TelescopePrintPacket> TYPE =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "telescope_print"));

	public static final StreamCodec<ByteBuf, TelescopePrintPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, p -> p.pos,
			ByteBufCodecs.STRING_UTF8, p -> p.planetname != null ? p.planetname : "",
			TelescopePrintPacket::new
	);

	private String planetname;

	public TelescopePrintPacket(BlockPos pos, String planetname) {
		super(pos);
		this.planetname = planetname;
	}

	public static TelescopePrintPacket print(BlockPos pos, String strin) {
		return new TelescopePrintPacket(pos, strin);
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
	protected void applySettings(ServerPlayer player, TelescopeBlockEntity be) {
		Level level = be.getLevel();
		BlockPos blockPos = be.getBlockPos();
		BlockState blockState = level.getBlockState(blockPos);

		if (!(blockState.getBlock() instanceof TelescopeBlock))
			return;

		be.print(planetname, player);
	}
}