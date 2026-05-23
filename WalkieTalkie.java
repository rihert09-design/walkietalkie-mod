package com.walkietalkie.mod.network;

import com.walkietalkie.mod.blockentity.WalkieTalkieBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BlockTogglePacket {

    private final BlockPos pos;

    public BlockTogglePacket(BlockPos pos) {
        this.pos = pos;
    }

    public BlockTogglePacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            BlockEntity be = player.level().getBlockEntity(pos);
            if (be instanceof WalkieTalkieBlockEntity radio) {
                if (player.blockPosition().distSqr(pos) < 64) {
                    radio.toggleActive();
                }
            }
        });
        ctx.setPacketHandled(true);
    }
}
