package de.alexius.backroomsvillage;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class BackroomsVillage implements ModInitializer {
    public static final String MOD_ID = "backrooms_village";
    public static final ResourceKey<Level> VILLAGE_DIMENSION =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(MOD_ID, "village"));

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(net.minecraft.commands.Commands.literal("backroomsvillage")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            ServerLevel destination = context.getSource().getServer().getLevel(VILLAGE_DIMENSION);
                            if (destination == null) {
                                return 0;
                            }
                            player.teleportTo(destination, 0.5, 90.0, 0.5,
                                    java.util.Set.of(), player.getYRot(), player.getXRot());
                            return Command.SINGLE_SUCCESS;
                        })));
    }
}
