package com.lightning.northstar.contraptions;

import com.lightning.northstar.Northstar;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RocketContraptionQuickSyncPacket implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RocketContraptionQuickSyncPacket> TYPE =
		new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "rocket_contraption_quick_sync"));

	public static final StreamCodec<FriendlyByteBuf, RocketContraptionQuickSyncPacket> STREAM_CODEC =
		StreamCodec.of(RocketContraptionQuickSyncPacket::encode, RocketContraptionQuickSyncPacket::decode);

	public int contraptionEntityId;
	boolean slowing;

	public RocketContraptionQuickSyncPacket(boolean vActiveLaunch, int id) {
		slowing = vActiveLaunch;
		contraptionEntityId = id;
	}

	private static RocketContraptionQuickSyncPacket decode(FriendlyByteBuf buffer) {
		boolean slowing = buffer.readBoolean();
		int id = buffer.readInt();
		return new RocketContraptionQuickSyncPacket(slowing, id);
	}

	private static void encode(FriendlyByteBuf buffer, RocketContraptionQuickSyncPacket pkt) {
		buffer.writeBoolean(pkt.slowing);
		buffer.writeInt(pkt.contraptionEntityId);
	}

	public static void handle(RocketContraptionQuickSyncPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (FMLEnvironment.dist == Dist.CLIENT) {
				RocketContraptionEntity.handleQuickSyncPacket(packet);
			}
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
