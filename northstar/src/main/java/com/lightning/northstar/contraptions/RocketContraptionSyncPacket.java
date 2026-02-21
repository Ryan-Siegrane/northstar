package com.lightning.northstar.contraptions;

import com.lightning.northstar.Northstar;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RocketContraptionSyncPacket implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<RocketContraptionSyncPacket> TYPE =
		new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "rocket_contraption_sync"));

	public static final StreamCodec<FriendlyByteBuf, RocketContraptionSyncPacket> STREAM_CODEC =
		StreamCodec.of(RocketContraptionSyncPacket::encode, RocketContraptionSyncPacket::decode);

	public int contraptionEntityId;
	Vec3 pos;
	float lift_vel;
	int launchtime;
	boolean launched;
	boolean landing;
	boolean blasting;
	boolean slowing;
	boolean activeLaunch;

	public RocketContraptionSyncPacket(Vec3 syncedPos, float lift_vel2, int id, int vLaunchtime, boolean vLaunched, boolean vLanding, boolean vBlasting, boolean vSlowing, boolean vActiveLaunch) {
		pos = syncedPos;
		lift_vel = lift_vel2;
		contraptionEntityId = id;
		launchtime = vLaunchtime;
		launched = vLaunched;
		landing = vLanding;
		blasting = vBlasting;
		slowing = vSlowing;
		activeLaunch = vActiveLaunch;
	}

	private static RocketContraptionSyncPacket decode(FriendlyByteBuf buffer) {
		Vec3 pos = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
		float lift_vel = buffer.readFloat();
		int id = buffer.readInt();
		int launchtime = buffer.readInt();
		boolean launched = buffer.readBoolean();
		boolean landing = buffer.readBoolean();
		boolean blasting = buffer.readBoolean();
		boolean slowing = buffer.readBoolean();
		boolean activeLaunch = buffer.readBoolean();
		return new RocketContraptionSyncPacket(pos, lift_vel, id, launchtime, launched, landing, blasting, slowing, activeLaunch);
	}

	private static void encode(FriendlyByteBuf buffer, RocketContraptionSyncPacket pkt) {
		buffer.writeDouble(pkt.pos.x);
		buffer.writeDouble(pkt.pos.y);
		buffer.writeDouble(pkt.pos.z);
		buffer.writeFloat(pkt.lift_vel);
		buffer.writeInt(pkt.contraptionEntityId);
		buffer.writeInt(pkt.launchtime);
		buffer.writeBoolean(pkt.launched);
		buffer.writeBoolean(pkt.landing);
		buffer.writeBoolean(pkt.blasting);
		buffer.writeBoolean(pkt.slowing);
		buffer.writeBoolean(pkt.activeLaunch);
	}

	public static void handle(RocketContraptionSyncPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			if (FMLEnvironment.dist == Dist.CLIENT) {
				RocketContraptionEntity.handleSyncPacket(packet);
			}
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
