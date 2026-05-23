package com.walkietalkie.mod.blockentity;

import com.walkietalkie.mod.WalkieTalkie;
import com.walkietalkie.mod.block.WalkieTalkieBlock;
import com.walkietalkie.mod.screen.WalkieTalkieBlockMenu;
import com.walkietalkie.mod.util.FrequencyUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WalkieTalkieBlockEntity extends BlockEntity implements MenuProvider {

    private float frequency = 1.0f;
    private boolean active = false;
    private String lastMessage = "";
    private int messageTimer = 0;
    private static final int MESSAGE_DISPLAY_TICKS = 100; // 5 seconds

    public WalkieTalkieBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WALKIE_TALKIE_BE.get(), pos, state);
    }

    // ─── Tick ───────────────────────────────────────────────────────────────────

    public static void tick(Level level, BlockPos pos, BlockState state,
                            WalkieTalkieBlockEntity be) {
        if (be.messageTimer > 0) {
            be.messageTimer--;
            if (be.messageTimer == 0) {
                be.lastMessage = "";
                be.setChanged();
            }
        }
    }

    // ─── Broadcasting ────────────────────────────────────────────────────────────

    /**
     * Broadcast a message to all block radios on same frequency within range.
     * Called from server side only.
     */
    public void broadcastMessage(ServerLevel serverLevel, String message) {
        if (!active) return;

        BlockPos origin = this.getBlockPos();

        // Find all WalkieTalkieBlockEntities in loaded chunks on same frequency
        List<WalkieTalkieBlockEntity> receivers = new ArrayList<>();
        serverLevel.blockEntityList.forEach(be -> {
            if (be instanceof WalkieTalkieBlockEntity other && other != this) {
                if (Math.abs(other.frequency - this.frequency) < 0.01f && other.active) {
                    double dist = Math.sqrt(origin.distSqr(other.getBlockPos()));
                    if (FrequencyUtil.hasSignal(dist)) {
                        receivers.add(other);
                    }
                }
            }
        });

        for (WalkieTalkieBlockEntity receiver : receivers) {
            double dist = Math.sqrt(origin.distSqr(receiver.getBlockPos()));
            float quality = FrequencyUtil.getSignalQuality(dist);
            String displayMsg = applyStatic(message, quality);
            receiver.receiveMessage(displayMsg);
        }
    }

    private String applyStatic(String message, float quality) {
        if (quality >= 1.0f) return message;
        // At lower quality, randomly replace characters with static symbols
        StringBuilder sb = new StringBuilder();
        String staticChars = "█▓▒░#~";
        for (char c : message.toCharArray()) {
            if (Math.random() > quality && c != ' ') {
                sb.append(staticChars.charAt((int)(Math.random() * staticChars.length())));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public void receiveMessage(String msg) {
        this.lastMessage = msg;
        this.messageTimer = MESSAGE_DISPLAY_TICKS;
        this.setChanged();
        // Notify nearby players
        if (this.level instanceof ServerLevel sl) {
            sl.getPlayers(p -> p.blockPosition().distSqr(this.worldPosition) < 64).forEach(p ->
                p.sendSystemMessage(Component.literal(
                    "§7[Рация §6" + FrequencyUtil.formatFrequency(frequency) + "§7] §f" + msg))
            );
        }
    }

    // ─── Frequency Controls ──────────────────────────────────────────────────────

    public void incrementFrequency() {
        this.frequency = FrequencyUtil.nextFrequency(this.frequency);
        setChanged();
        syncToClient();
    }

    public void decrementFrequency() {
        this.frequency = FrequencyUtil.prevFrequency(this.frequency);
        setChanged();
        syncToClient();
    }

    public void setFrequency(float freq) {
        this.frequency = FrequencyUtil.clampFrequency(freq);
        setChanged();
        syncToClient();
    }

    public void toggleActive() {
        this.active = !this.active;
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.level.getBlockState(this.worldPosition);
            this.level.setBlock(this.worldPosition,
                    state.setValue(WalkieTalkieBlock.POWERED, this.active), 3);
        }
        setChanged();
        syncToClient();
    }

    private void syncToClient() {
        if (this.level instanceof ServerLevel sl) {
            sl.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public void drops() {
        // No inventory to drop
    }

    // ─── NBT ─────────────────────────────────────────────────────────────────────

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putFloat("Frequency", frequency);
        tag.putBoolean("Active", active);
        tag.putString("LastMessage", lastMessage);
        tag.putInt("MessageTimer", messageTimer);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        frequency = tag.getFloat("Frequency");
        if (frequency < FrequencyUtil.MIN_FREQ) frequency = FrequencyUtil.MIN_FREQ;
        active = tag.getBoolean("Active");
        lastMessage = tag.getString("LastMessage");
        messageTimer = tag.getInt("MessageTimer");
    }

    // ─── MenuProvider ────────────────────────────────────────────────────────────

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.walkietalkie.walkie_talkie_block");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new WalkieTalkieBlockMenu(id, inv, this);
    }

    // ─── Getters ─────────────────────────────────────────────────────────────────

    public float getFrequency() { return frequency; }
    public boolean isActive() { return active; }
    public String getLastMessage() { return lastMessage; }
}
