package com.lightning.northstar.block.tech.rocket_controls;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.contraptions.RocketContraptionEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RocketControlsInputPacket implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RocketControlsInputPacket> TYPE =
		new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "rocket_controls_input"));

	public static final StreamCodec<FriendlyByteBuf, RocketControlsInputPacket> STREAM_CODEC =
		StreamCodec.of(RocketControlsInputPacket::encode, RocketControlsInputPacket::decode);

	private Collection<Integer> activatedButtons;
	private boolean press;
	private int contraptionEntityId;
	private BlockPos controlsPos;
	private boolean stopControlling;

	public RocketControlsInputPacket(Collection<Integer> activatedButtons, boolean press, int contraptionEntityId,
		BlockPos controlsPos, boolean stopControlling) {
		this.contraptionEntityId = contraptionEntityId;
		this.activatedButtons = activatedButtons;
		this.press = press;
		this.controlsPos = controlsPos;
		this.stopControlling = stopControlling;
	}

	private static RocketControlsInputPacket decode(FriendlyByteBuf buffer) {
		int contraptionEntityId = buffer.readInt();
		ArrayList<Integer> activatedButtons = new ArrayList<>();
		boolean press = buffer.readBoolean();
		int size = buffer.readVarInt();
		for (int i = 0; i < size; i++)
			activatedButtons.add(buffer.readVarInt());
		BlockPos controlsPos = buffer.readBlockPos();
		boolean stopControlling = buffer.readBoolean();
		return new RocketControlsInputPacket(activatedButtons, press, contraptionEntityId, controlsPos, stopControlling);
	}

	private static void encode(FriendlyByteBuf buffer, RocketControlsInputPacket pkt) {
		buffer.writeInt(pkt.contraptionEntityId);
		buffer.writeBoolean(pkt.press);
		buffer.writeVarInt(pkt.activatedButtons.size());
		pkt.activatedButtons.forEach(buffer::writeVarInt);
		buffer.writeBlockPos(pkt.controlsPos);
		buffer.writeBoolean(pkt.stopControlling);
	}

	public static void handle(RocketControlsInputPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!(context.player() instanceof ServerPlayer player))
				return;
			Level world = player.getCommandSenderWorld();
			UUID uniqueID = player.getUUID();

			if (player.isSpectator() && packet.press)
				return;

			Entity entity = world.getEntity(packet.contraptionEntityId);
			if (!(entity instanceof RocketContraptionEntity rce))
				return;
			if (packet.stopControlling) {
				rce.stopControlling(packet.controlsPos);
				return;
			}

			if (rce.toGlobalVector(Vec3.atCenterOf(packet.controlsPos), 0)
				.closerThan(player.position(), 16))
				RocketControlsServerHandler.receivePressed(world, rce, packet.controlsPos, uniqueID, packet.activatedButtons, packet.press);
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
