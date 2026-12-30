package net.yak.mononym;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.yak.mononym.networking.ServerboundNameTagRenamePayload;
import net.yak.mononym.recipe.RenameItemRecipe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Mononym implements ModInitializer {
	public static final String MOD_ID = "mononym";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static RecipeSerializer<RenameItemRecipe> RENAME_ITEM = registerRecipe("crafting_special_renameitem", RenameItemRecipe.SERIALIZER);

	@Override
	public void onInitialize() {

		LOGGER.info("those who name");

		PayloadTypeRegistry.serverboundPlay().register(ServerboundNameTagRenamePayload.ID, ServerboundNameTagRenamePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ServerboundNameTagRenamePayload.ID, new ServerboundNameTagRenamePayload.Receiver());

	}

	private static <S extends RecipeSerializer<T>, T extends Recipe<?>> S registerRecipe(String id, S serializer) {
		return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id(id), serializer);
	}

	public static Identifier id(String id) {
		return Identifier.fromNamespaceAndPath(MOD_ID, id);
	}
}