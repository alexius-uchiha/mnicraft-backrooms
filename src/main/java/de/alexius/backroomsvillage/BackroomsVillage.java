package de.alexius.backroomsvillage;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class BackroomsVillage implements ModInitializer {
    public static final String MOD_ID = "backrooms_village";
    public static final ResourceKey<Level> VILLAGE_DIMENSION =
            ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(MOD_ID, "village"));

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(net.minecraft.commands.Commands.literal("backroomsvillage")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            ServerLevel destination = context.getSource().getServer().getLevel(VILLAGE_DIMENSION);
                            if (destination == null) return 0;
                            buildVillage(destination);
                            player.teleportTo(destination, 0.5, 96.0, 0.5,
                                    java.util.Set.of(), player.getYRot(), player.getXRot(), true);
                            player.setDeltaMovement(0.0, -0.65, 0.0);
                            player.hurtMarked = true;
                            return Command.SINGLE_SUCCESS;
                        })));
    }

    private static void buildVillage(ServerLevel level) {
        for (int x = -48; x <= 48; x++) {
            for (int z = -48; z <= 48; z++) {
                double wave = Math.sin(x * 0.12) * 2.0 + Math.cos(z * 0.10) * 2.0
                        + Math.sin((x + z) * 0.07) * 1.5;
                int ground = 78 + (int) Math.round(wave);
                for (int y = ground - 3; y < ground; y++)
                    level.setBlock(new BlockPos(x, y, z), Blocks.DIRT.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x, ground, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            }
        }
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++)
            level.setBlock(new BlockPos(x, 80, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
            level.setBlock(new BlockPos(x, 80, z), Blocks.GRAVEL.defaultBlockState(), 3);

        int[][] homes = {{-16,-12},{12,-16},{-20,14},{16,15},{0,27},{29,0},{-31,-2},{4,-32}};
        for (int[] home : homes) buildHouse(level, home[0], 81, home[1]);
        for (int x = -30; x <= 30; x++)
            level.setBlock(new BlockPos(x, 80, 0), Blocks.DIRT_PATH.defaultBlockState(), 3);
        for (int z = -30; z <= 30; z++)
            level.setBlock(new BlockPos(0, 80, z), Blocks.DIRT_PATH.defaultBlockState(), 3);
    }

    private static void buildHouse(ServerLevel level, int x, int y, int z) {
        for (int dx = 0; dx < 7; dx++) for (int dz = 0; dz < 7; dz++) {
            level.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.OAK_PLANKS.defaultBlockState(), 3);
            for (int dy = 1; dy <= 4; dy++) {
                boolean wall = dx == 0 || dx == 6 || dz == 0 || dz == 6;
                boolean doorway = dx == 3 && dz == 0 && dy <= 2;
                boolean window = dy == 2 && ((dx == 0 && (dz == 2 || dz == 4))
                        || (dx == 6 && (dz == 2 || dz == 4)) || (dz == 6 && (dx == 2 || dx == 4)));
                if (wall && !doorway)
                    level.setBlock(new BlockPos(x + dx, y + dy, z + dz),
                            window ? Blocks.GLASS.defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState(), 3);
            }
            level.setBlock(new BlockPos(x + dx, y + 5, z + dz), Blocks.OAK_PLANKS.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x + 3, y + 1, z), Blocks.OAK_PLANKS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 2, z), Blocks.OAK_PLANKS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 1, z + 3), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 2, y + 1, z + 3), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 6, z + 3), Blocks.TORCH.defaultBlockState(), 3);
    }
}
