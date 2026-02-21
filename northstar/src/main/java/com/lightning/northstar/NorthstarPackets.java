package com.lightning.northstar;

import com.lightning.northstar.block.tech.rocket_controls.RocketControlsInputPacket;
import com.lightning.northstar.block.tech.rocket_station.RocketStationEditPacket;
import com.lightning.northstar.block.tech.telescope.TelescopePrintPacket;
import com.lightning.northstar.block.tech.temperature_regulator.TemperatureRegulatorEditPacket;
import com.lightning.northstar.contraptions.RocketContraptionQuickSyncPacket;
import com.lightning.northstar.contraptions.RocketContraptionSyncPacket;
import com.lightning.northstar.contraptions.RocketControlPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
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

        // Client → Server packets
        registrar.playToServer(RocketControlsInputPacket.TYPE, RocketControlsInputPacket.STREAM_CODEC, RocketControlsInputPacket::handle);

        // Server → Client packets
        registrar.playToClient(RocketContraptionSyncPacket.TYPE, RocketContraptionSyncPacket.STREAM_CODEC, RocketContraptionSyncPacket::handle);
        registrar.playToClient(RocketContraptionQuickSyncPacket.TYPE, RocketContraptionQuickSyncPacket.STREAM_CODEC, RocketContraptionQuickSyncPacket::handle);
        registrar.playToClient(RocketControlPacket.TYPE, RocketControlPacket.STREAM_CODEC, RocketControlPacket::handle);

        // Note: RocketStationEditPacket, TemperatureRegulatorEditPacket, TelescopePrintPacket 
        // extend Create's BlockEntityConfigurationPacket - register them as server-bound
        registrar.playToServer(RocketStationEditPacket.TYPE, RocketStationEditPacket.STREAM_CODEC,
            (pkt, ctx) -> pkt.handle((ServerPlayer) ctx.player()));
        registrar.playToServer(TemperatureRegulatorEditPacket.TYPE, TemperatureRegulatorEditPacket.STREAM_CODEC,
            (pkt, ctx) -> pkt.handle((ServerPlayer) ctx.player()));
        registrar.playToServer(TelescopePrintPacket.TYPE, TelescopePrintPacket.STREAM_CODEC,
            (pkt, ctx) -> pkt.handle((ServerPlayer) ctx.player()));
    }

    public static void sendToNear(Level world, BlockPos pos, int range, CustomPacketPayload message) {
        PacketDistributor.sendToPlayersNear(
            (net.minecraft.server.level.ServerLevel) world, null,
            pos.getX(), pos.getY(), pos.getZ(), range, message);
    }
}
