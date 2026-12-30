package net.yak.mononym.networking;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.yak.mononym.Mononym;

public record ServerboundNameTagRenamePayload(int entityId, int handId, String name) implements CustomPacketPayload {
    public static final Identifier PAYLOAD_ID = Mononym.id("name_tag_rename");
    public static final Type<ServerboundNameTagRenamePayload> ID = new Type<>(PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundNameTagRenamePayload> CODEC = StreamCodec.composite(ByteBufCodecs.INT, ServerboundNameTagRenamePayload::entityId, ByteBufCodecs.INT, ServerboundNameTagRenamePayload::handId, ByteBufCodecs.STRING_UTF8, ServerboundNameTagRenamePayload::name, ServerboundNameTagRenamePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<ServerboundNameTagRenamePayload> {

        @Override
        public void receive(ServerboundNameTagRenamePayload payload, ServerPlayNetworking.Context context) {
            Entity entity = context.player().level().getEntity(payload.entityId());
            if (entity instanceof Player playerEntity) {
                ItemStack stack = playerEntity.getItemInHand(payload.handId() == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                if (stack.is(Items.NAME_TAG)) {
                    playerEntity.level().playSound(null, playerEntity, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0f, 1.0f);
                    if (payload.name.isBlank() && stack.has(DataComponents.CUSTOM_NAME)) {
                        stack.remove(DataComponents.CUSTOM_NAME);
                    }
                    else {
                        stack.set(DataComponents.CUSTOM_NAME, Component.literal(payload.name()));
                    }
                }
            }
        }
    }
}
