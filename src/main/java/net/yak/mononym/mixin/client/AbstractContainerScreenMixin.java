package net.yak.mononym.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {

    @Shadow @Final protected T menu;

    @Shadow protected abstract @Nullable SlotWidget getHoveredSlot();

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @WrapMethod(method = "extractCarriedItem")
    private void mononym$selectionOverlayTooltip(GuiGraphicsExtractor graphics, Operation<Void> original) {
        original.call(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        Minecraft client = Minecraft.getInstance();
        ItemStack cursorStack = this.menu.getCarried();
        if (client.gui.screen() instanceof CreativeModeInventoryScreen creativeInventoryScreen) {
            if (!creativeInventoryScreen.isInventoryOpen()) {
                return;
            }
        }
        if (this.getHoveredSlot() != null) {
            ItemStack hoveredStack = this.getHoveredSlot().slot().getItem().copy();
            if (cursorStack.is(Items.NAME_TAG) && cursorStack.has(DataComponents.CUSTOM_NAME) && hoveredStack != null && !hoveredStack.isEmpty() && !hoveredStack.is(Items.NAME_TAG) && !cursorStack.getHoverName().equals(hoveredStack.getHoverName())) {
                graphics.setTooltipForNextFrame(this.font, getTooltipFromItem(client, hoveredStack), hoveredStack.getTooltipImage(), mouseX, mouseY, hoveredStack.get(DataComponents.TOOLTIP_STYLE));
                FormattedCharSequence cursorStackText = cursorStack.getHoverName().getVisualOrderText();
                int offset = ClientTooltipComponent.create(cursorStackText).getWidth(font);
                int i = font.width(cursorStackText);
                int j = mouseX + offset / 2;
                ClientTooltipComponent tooltipComponent = ClientTooltipComponent.create(cursorStackText);
                graphics.tooltip(font, List.of(tooltipComponent), j - i / 2, mouseY - 15, DefaultTooltipPositioner.INSTANCE, cursorStack.get(DataComponents.TOOLTIP_STYLE), 0);
            }
        }
    }

}
