package net.yak.mononym;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class MononymClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, list) -> {
            if (stack.is(Items.NAME_TAG)) {
                list.add(Component.literal("[").withStyle(ChatFormatting.GRAY).append(Component.translatable("tooltip.mononym.use").withStyle(ChatFormatting.GOLD).append(Component.literal("]").append(Component.translatable("tooltip.mononym.rename")).withStyle(ChatFormatting.GRAY))));
            }
        });
    }
}
