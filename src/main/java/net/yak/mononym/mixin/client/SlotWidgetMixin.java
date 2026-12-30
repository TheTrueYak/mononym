package net.yak.mononym.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.yak.mononym.Mononym;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {

    @Shadow @Final protected static Identifier SLOT_HIGHLIGHT_FRONT_SPRITE;
    @Shadow @Final private Slot slot;
    @Unique private static final Identifier SELECTION_OVERLAY = Mononym.id("selection_overlay");

    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @WrapMethod(method = "extractSlotHighlight")
    private void mononym$selectionOverlay(GuiGraphicsExtractor graphics, Identifier highlightSprite, Operation<Void> original) {
        original.call(graphics, highlightSprite);
        if (highlightSprite.equals(SLOT_HIGHLIGHT_FRONT_SPRITE)) {
            Minecraft client = Minecraft.getInstance();
            if (client.gui.screen() instanceof AbstractContainerScreen<?> screen) {
                ItemStack cursorStack = screen.getMenu().getCarried();
                if (client.gui.screen() instanceof CreativeModeInventoryScreen creativeInventoryScreen) {
                    if (!creativeInventoryScreen.isInventoryOpen()) {
                        return;
                    }
                }
                if (this.slot != null && this.isHovered) {
                    ItemStack hoveredStack = this.slot.getItem().copy();
                    if (cursorStack.is(Items.NAME_TAG) && cursorStack.has(DataComponents.CUSTOM_NAME) && hoveredStack != null && !hoveredStack.isEmpty() && !hoveredStack.is(Items.NAME_TAG) && !cursorStack.getHoverName().equals(hoveredStack.getHoverName())) {
                        graphics.blitSprite(GuiPipeline.TEXTURED, SELECTION_OVERLAY, this.getX(), this.getY(), 18, 18);
                    }
                }
            }
        }
    }

}
