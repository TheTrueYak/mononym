package net.yak.mononym.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.yak.mononym.client.screen.NametagRenameScreen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Item.class)
public abstract class ItemMixin {

	@WrapMethod(method = "use")
	private InteractionResult mononym$nameTagScreen(Level world, Player user, InteractionHand hand, Operation<InteractionResult> original) {
		ItemStack stack = user.getItemInHand(hand);
		if (stack.is(Items.NAME_TAG)) {
			user.startUsingItem(hand);
			user.swing(hand, SwingAnimation.DEFAULT, true);
			if (world.isClientSide()) {
				NametagRenameScreen.open(stack, hand == InteractionHand.MAIN_HAND ? 0 : 1);
			}
			return InteractionResult.SUCCESS;
		}
		return original.call(world, user, hand);
	}

	@WrapMethod(method = "overrideStackedOnOther")
	private boolean mononym$renameWithClick(ItemStack stack, Slot slot, ClickAction clickType, Player player, Operation<Boolean> original) {
		if (clickType == ClickAction.SECONDARY && !stack.isEmpty() && stack.is(Items.NAME_TAG)) {
			ItemStack slotStack = slot.getItem();
			if (!slotStack.isEmpty() && !slotStack.is(Items.NAME_TAG)) {
				if (stack.is(Items.NAME_TAG) && stack.has(DataComponents.CUSTOM_NAME)) {
					if (!stack.getHoverName().equals(slotStack.getHoverName())) {
						slotStack.set(DataComponents.CUSTOM_NAME, stack.getHoverName());
						stack.shrink(1);
						slot.setChanged();
						if (player.level().isClientSide()) {
							player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.0f, 1.0f);
						}
					}
					return true;
				}
			}
		}
		return original.call(stack, slot, clickType, player);
	}

}