package com.lightning.northstar.contraptions;

import java.util.UUID;

import com.lightning.northstar.Northstar;
import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RocketControlPacket implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RocketControlPacket> TYPE =
		new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "rocket_control"));

	public static final StreamCodec<FriendlyByteBuf, RocketControlPacket> STREAM_CODEC =
		StreamCodec.of(RocketControlPacket::encode, RocketControlPacket::decode);

	int rce;
	UUID playerID;
	BlockPos localControlsPos;

	public RocketControlPacket(UUID player, int rce2, BlockPos controlsPos) {
		playerID = player;
		rce = rce2;
		localControlsPos = controlsPos;
	}

	private static RocketControlPacket decode(FriendlyByteBuf buffer) {
		UUID playerID = buffer.readUUID();
		BlockPos pos = buffer.readBlockPos();
		int rce = buffer.readInt();
		return new RocketControlPacket(playerID, rce, pos);
	}

	private static void encode(FriendlyByteBuf buffer, RocketControlPacket pkt) {
		buffer.writeUUID(pkt.playerID);
		buffer.writeBlockPos(pkt.localControlsPos);
		buffer.writeInt(pkt.rce);
	}

	public static void handle(RocketControlPacket packet, IPayloadContext context) {
		RocketHandler.CONTROL_QUEUE.put(Pair.of(packet.playerID, packet.localControlsPos), packet.rce);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
