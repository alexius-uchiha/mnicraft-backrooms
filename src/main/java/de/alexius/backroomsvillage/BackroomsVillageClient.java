package de.alexius.backroomsvillage;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class BackroomsVillageClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BackroomsVillage.MOD_ID, "controls"));

    @Override
    public void onInitializeClient() {
        KeyMapping enterKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.backrooms_village.enter",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_L,
                CATEGORY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (enterKey.consumeClick()) {
                if (client.player != null && client.getConnection() != null)
                    client.getConnection().sendCommand("backroomsvillage");
            }
        });
    }
}
