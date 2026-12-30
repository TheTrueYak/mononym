package net.yak.mononym.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin {

    @Shadow private EditBox name;

    @Shadow @Final private static Identifier TEXT_FIELD_DISABLED_SPRITE;

    @WrapOperation(method = "subInit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AnvilScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener mononym$removeAnvilText(AnvilScreen instance, GuiEventListener element, Operation<GuiEventListener> original, @Cancellable CallbackInfo ci) {
        this.name.setSize(0, 0);
        this.name.setMaxLength(0);
        this.name.setFocused(false);
        return null;
    }

    @WrapOperation(method = "subInit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setEditable(Z)V"))
    private void mononym$removeAnvilTextAccess(EditBox instance, boolean editable, Operation<Void> original) {
        original.call(instance, false);
    }

    /*@WrapOperation(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/ItemCombinerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void mononym$removeAnvilText(AnvilScreen instance, GuiGraphics context, int x, int y, Operation<Void> original) {

    }*/

    /*@WrapOperation(method = "extractLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"))
    private void mononym$removeAnvilText(GuiGraphicsExtractor instance, Font font, Component str, int x, int y, int color, Operation<Void> original) {

    }*/

    @WrapOperation(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void mononym$removeTextBackground(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier location, int x, int y, int width, int height, Operation<Void> original) {
        original.call(instance, renderPipeline, TEXT_FIELD_DISABLED_SPRITE, x, y, width, height);
    }

}
