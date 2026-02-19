package com.lightning.northstar;

import java.util.function.Function;

import com.lightning.northstar.block.tech.rocket_controls.RocketControlsInputPacket;
import com.lightning.northstar.block.tech.rocket_station.RocketStationEditPacket;
import com.lightning.northstar.block.tech.telescope.TelescopePrintPacket;
import com.lightning.northstar.block.tech.temperature_regulator.TemperatureRegulatorEditPacket;
import com.lightning.northstar.contraptions.RocketContraptionQuickSyncPacket;
import com.lightning.northstar.contraptions.RocketContraptionSyncPacket;
import com.lightning.northstar.contraptions.RocketControlPacket;
import com.simibubi.create.foundation.networking.SimplePacketBase;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class NorthstarPackets {

    public static final String PROTOCOL_VERSION = "3";

    public static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Northstar.MOD_ID)
            .versioned(PROTOCOL_VERSION);

        // TODO: Each packet class needs to implement CustomPacketPayload in NeoForge 1.21
        // This requires each packet to have:
        //   - A static final StreamCodec<FriendlyByteBuf, PacketClass> STREAM_CODEC
        //   - A static final CustomPacketPayload.Type<PacketClass> TYPE
        //   - Override type() method
        //   - A handle(IPayloadContext context) method
        //
        // For now, leaving as a stub since the packet classes themselves need to be
        // refactored from SimplePacketBase to CustomPacketPayload.
        //
        // Client → Server packets:
        //   registrar.playToServer(RocketStationEditPacket.TYPE, RocketStationEditPacket.STREAM_CODEC, RocketStationEditPacket::handle);
        //   registrar.playToServer(TemperatureRegulatorEditPacket.TYPE, TemperatureRegulatorEditPacket.STREAM_CODEC, TemperatureRegulatorEditPacket::handle);
        //   registrar.playToServer(TelescopePrintPacket.TYPE, TelescopePrintPacket.STREAM_CODEC, TelescopePrintPacket::handle);
        //   registrar.playToServer(RocketControlsInputPacket.TYPE, RocketControlsInputPacket.STREAM_CODEC, RocketControlsInputPacket::handle);
        //
        // Server → Client packets:
        //   registrar.playToClient(RocketContraptionSyncPacket.TYPE, RocketContraptionSyncPacket.STREAM_CODEC, RocketContraptionSyncPacket::handle);
        //   registrar.playToClient(RocketContraptionQuickSyncPacket.TYPE, RocketContraptionQuickSyncPacket.STREAM_CODEC, RocketContraptionQuickSyncPacket::handle);
        //   registrar.playToClient(RocketControlPacket.TYPE, RocketControlPacket.STREAM_CODEC, RocketControlPacket::handle);
    }

    public static void sendToNear(Level world, BlockPos pos, int range, Object message) {
        // TODO: Update to NeoForge PacketDistributor API
        // PacketDistributor.sendToPlayersNear(world, null, pos.getX(), pos.getY(), pos.getZ(), range, (Packet<?>) message);
    }
}