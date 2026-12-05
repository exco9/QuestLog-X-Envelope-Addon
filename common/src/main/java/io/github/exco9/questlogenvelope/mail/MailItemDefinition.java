package io.github.exco9.questlogenvelope.mail;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class MailItemDefinition {
    private MailItemDefinition() {}

    static ItemStack parse(JsonElement definition, HolderLookup.Provider registries) {
        if (definition.isJsonObject()) {
            ItemStack stack = ItemStack.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), definition)
                    .result().orElse(ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                return stack;
            }
            var object = definition.getAsJsonObject();
            definition = object.has("id") && object.get("id").isJsonPrimitive()
                    ? object.get("id") : object.get("item");
        }
        if (definition == null || !definition.isJsonPrimitive() || !definition.getAsJsonPrimitive().isString()) {
            return ItemStack.EMPTY;
        }
        ResourceLocation id = ResourceLocation.tryParse(definition.getAsString());
        return id == null ? ItemStack.EMPTY
                : BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }
}
