// language: Java, file: BioToggleSortPacket.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.network;

import com.biosynthesis.mekanism_biosynthesis.MekaBioSynthesis;
import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.ISortableMachine;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * Client-to-server payload toggling parallel lane Auto-Sort on Advanced Bio-Synthesis machines.
 */
public record BioToggleSortPacket(BlockPos pos) implements CustomPacketPayload {

    public static final Type<BioToggleSortPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MekaBioSynthesis.MOD_ID, "toggle_sort"));

    public static final StreamCodec<ByteBuf, BioToggleSortPacket> STREAM_CODEC =
            BlockPos.STREAM_CODEC.map(BioToggleSortPacket::new, BioToggleSortPacket::pos);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BioToggleSortPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player.distanceToSqr(Vec3.atCenterOf(packet.pos())) <= 64.0D
                    && player.level().getBlockEntity(packet.pos()) instanceof ISortableMachine sortable) {
                sortable.toggleSorting();
            }
        });
    }
}
