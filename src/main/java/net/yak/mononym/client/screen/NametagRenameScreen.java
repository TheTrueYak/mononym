package net.yak.mononym.client.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.yak.mononym.Mononym;
import net.yak.mononym.networking.ServerboundNameTagRenamePayload;

public class NametagRenameScreen extends Screen {

    private static final WidgetSprites APPLY_BUTTON_TEXTURES = new WidgetSprites(Mononym.id("apply_button"), Mononym.id("apply_button_highlighted"));
    private static final WidgetSprites CANCEL_BUTTON_TEXTURES = new WidgetSprites(Mononym.id("cancel_button"), Mononym.id("cancel_button_highlighted"));
    private EditBox textField;
    private ImageButton applyButton;
    private ImageButton cancelButton;
    private boolean markedForUpdate = false;

    private final ItemStack stack;
    private final int handId;

    protected NametagRenameScreen(ItemStack stack, int handId) {
        super(Component.literal(""));
        this.stack = stack;
        this.handId = handId;
    }

    @Override
    protected void init() {
        int halfWidth = this.width / 2;
        int halfHeight = this.height / 2;
        Component name = this.stack.get(DataComponents.CUSTOM_NAME);

        this.textField = new EditBox(minecraft.font, halfWidth - 75, halfHeight - 28, 150, 17, null, stack.getHoverName());
        this.textField.setBordered(false);
        this.textField.setMaxLength(50);
        this.textField.setValue(name != null ? name.getString() : ""); // sets default to current name, otherwise leaves blank
        this.addRenderableWidget(this.textField);
        this.setInitialFocus(this.textField);

        this.applyButton = new ImageButton(halfWidth + 70, halfHeight - 7, 9, 9, APPLY_BUTTON_TEXTURES, buttonWidget -> {
            this.confirm();
            this.onClose();
        });
        this.applyButton.active = this.canApply();
        this.addRenderableWidget(applyButton);

        this.cancelButton = new ImageButton(halfWidth + 57, halfHeight - 7, 9, 9, CANCEL_BUTTON_TEXTURES, buttonWidget -> {
            this.onClose();
        });
        this.cancelButton.active = true;
        this.addRenderableWidget(cancelButton);

    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED,
                Mononym.id("textures/gui/name_tag_screen.png"),
                graphics.guiWidth() / 2 - 120,
                graphics.guiHeight() / 2 - 60,
                0, 0, 256, 150, 256, 256);
    }

    @Override
    public void tick() {
        if (this.markedForUpdate) {
            this.applyButton.active = this.canApply();
            markedForUpdate = false;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        this.applyButton.active = this.canApply();
        boolean value = super.keyPressed(event);
        if (event.isConfirmation()) { // (enter key)
            if (this.applyButton.active) {
                this.confirm();
                this.onClose();
                return true;
            }
        }
        this.markedForUpdate = true;
        return value;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        this.markedForUpdate = true;
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean canApply() {
        String currentName = this.stack.has(DataComponents.CUSTOM_NAME) ? this.stack.get(DataComponents.CUSTOM_NAME).getString() : "";
        String newName = this.textField.getValue();
        if (newName.isBlank() && this.stack.has(DataComponents.CUSTOM_NAME)) {
            return true;
        }
        return !(currentName.equals(newName));
    }

    private void confirm() {
        this.minecraft.player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0f, 1.0f);
        ClientPlayNetworking.send(new ServerboundNameTagRenamePayload(this.minecraft.player.getId(), this.handId, this.textField.getValue()));
    }

    public static void open(ItemStack stack, int id) {
        Minecraft.getInstance().setScreenAndShow(new NametagRenameScreen(stack, id));
    }

}
