package dev.tty7.minecraftenhancededition.payload;

import dev.tty7.minecraftenhancededition.util.Util;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import org.jetbrains.annotations.NotNull;

import static dev.tty7.minecraftenhancededition.MinecraftEnhancedEdition.LOGGER;

public record SmartPayload(BlockPos pos, boolean smart) implements CustomPacketPayload {
    public static final Type<@NotNull SmartPayload> TYPE = new Type<>(Util.id("smarts"));

    public static final StreamCodec<@NotNull RegistryFriendlyByteBuf, @NotNull SmartPayload> CODEC =
            StreamCodec.composite(
                BlockPos.STREAM_CODEC, SmartPayload::pos,
                ByteBufCodecs.BOOL, SmartPayload::smart,
                SmartPayload::new
            );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SmartPayload.TYPE, SmartPayload::executeServer);
    }

    private void executeServer(@NotNull ServerPlayNetworking.Context context) {
        LOGGER.debug("smarts");

        BlockPos pos = this.pos();
        ServerPlayer player = context.player();
        ServerLevel level = context.player().level();

        if (level.hasChunkAt(pos) || !player.blockPosition().closerThan(pos, player.blockInteractionRange() + 1)) return;

        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.END_PORTAL_FRAME) || state.getValue(EndPortalFrameBlock.HAS_EYE)) return;
        if (!player.mayInteract(level, pos) || !player.isAlive() || player.isSpectator()) return;

        ItemStack useHand = player.getMainHandItem();
        if (!useHand.is(Items.ENDER_EYE)) useHand = player.getOffhandItem();
        if (!useHand.is(Items.ENDER_EYE)) return; //what?? are you stupid?

        //EnderEyeItem.useOn
        if (this.smart()) {
            BlockState newState = state.setValue(EndPortalFrameBlock.HAS_EYE, true);
            Block.pushEntitiesUp(state, newState, level, pos);
            level.setBlock(pos, newState, 2);
            level.updateNeighbourForOutputSignal(pos, Blocks.END_PORTAL_FRAME);

            level.levelEvent(1503, pos, 0);

            BlockPattern.BlockPatternMatch match = EndPortalFrameBlock.getOrCreatePortalShape().find(level, pos);
            if (match != null) {
                BlockPos blockPos = match.getFrontTopLeft().offset(-3, 0, -3);

                for (int x = 0; x < 3; x++) {
                    for (int z = 0; z < 3; z++) {
                        BlockPos portalBlockPos = blockPos.offset(x, 0, z);
                        level.destroyBlock(portalBlockPos, true, null);
                        level.setBlock(portalBlockPos, Blocks.END_PORTAL.defaultBlockState(), 2);
                    }
                }

                level.globalLevelEvent(1038, blockPos.offset(1, 0, 1), 0);
            }
        } else {
            level.playSound(
                null,
                pos,
                SoundEvents.ENDER_EYE_DEATH,
                SoundSource.BLOCKS
            );
        }

        useHand.shrink(1);
    }
}
