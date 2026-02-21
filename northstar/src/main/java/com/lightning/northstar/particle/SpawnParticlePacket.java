package com.lightning.northstar.particle;

import com.lightning.northstar.Northstar;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.depot.EjectorBlock;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.content.logistics.depot.EjectorTargetHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Unused packet – kept for reference. Not registered in NorthstarPackets.
 */
public class SpawnParticlePacket implements CustomPacketPayload {

	public static final Type<SpawnParticlePacket> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "spawn_particle"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SpawnParticlePacket> STREAM_CODEC =
		StreamCodec.of(SpawnParticlePacket::write, SpawnParticlePacket::new);

	private int h, v;
	private BlockPos pos;
	private Direction facing;

	public SpawnParticlePacket(int h, int v, BlockPos pos, Direction facing) {
		this.h = h;
		this.v = v;
		this.pos = pos;
		this.facing = facing;
	}

	public SpawnParticlePacket(RegistryFriendlyByteBuf buffer) {
		h = buffer.readInt();
		v = buffer.readInt();
		pos = buffer.readBlockPos();
		facing = Direction.from3DDataValue(buffer.readVarInt());
	}

	public static void write(RegistryFriendlyByteBuf buffer, SpawnParticlePacket pkt) {
		buffer.writeInt(pkt.h);
		buffer.writeInt(pkt.v);
		buffer.writeBlockPos(pkt.pos);
		buffer.writeVarInt(pkt.facing.get3DDataValue());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SpawnParticlePacket pkt, IPayloadContext context) {
		context.enqueueWork(() -> {
			ServerPlayer player = (ServerPlayer) context.player();
			if (player == null)
				return;
			Level world = player.level();
			if (world == null || !world.isLoaded(pkt.pos))
				return;
			BlockEntity blockEntity = world.getBlockEntity(pkt.pos);
			BlockState state = world.getBlockState(pkt.pos);
			if (blockEntity instanceof EjectorBlockEntity)
				((EjectorBlockEntity) blockEntity).setTarget(pkt.h, pkt.v);
			if (AllBlocks.WEIGHTED_EJECTOR.has(state))
				world.setBlockAndUpdate(pkt.pos, state.setValue(EjectorBlock.HORIZONTAL_FACING, pkt.facing));
		});
	}

	public static class ClientBoundRequest implements CustomPacketPayload {

		public static final Type<ClientBoundRequest> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "spawn_particle_client"));

		public static final StreamCodec<RegistryFriendlyByteBuf, ClientBoundRequest> STREAM_CODEC =
			StreamCodec.of(ClientBoundRequest::write, ClientBoundRequest::new);

		BlockPos pos;

		public ClientBoundRequest(BlockPos pos) {
			this.pos = pos;
		}

		public ClientBoundRequest(RegistryFriendlyByteBuf buffer) {
			this.pos = buffer.readBlockPos();
		}

		public static void write(RegistryFriendlyByteBuf buffer, ClientBoundRequest pkt) {
			buffer.writeBlockPos(pkt.pos);
		}

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public static void handle(ClientBoundRequest pkt, IPayloadContext context) {
			context.enqueueWork(() -> {
				if (FMLEnvironment.dist == Dist.CLIENT) {
					EjectorTargetHandler.flushSettings(pkt.pos);
				}
			});
		}

	}
	
}
