package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
        public static final String MOD_ID = "modid";

        public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

        @Override
        public void onInitialize() {
                LOGGER.info("Hello Fabric world!");

                CommandRegistrationCallback.EVENT.register((dispatcher, access, env) ->
                        dispatcher.register(Commands.literal("to").executes(ctx -> {
                                ServerPlayer p = ctx.getSource().getPlayerOrException();
                                Vec3 eye = p.getEyePosition();
                                Vec3 end = eye.add(p.getLookAngle().scale(200));
                                BlockHitResult hit = p.level().clip(new ClipContext(
                                        eye, end, ClipContext.Block.COLLIDER,
                                        ClipContext.Fluid.NONE, p));
                                if (hit.getType() == HitResult.Type.MISS) {
                                        ctx.getSource().sendFailure(Component.literal("Kuch nahi mila!"));
                                        return 0;
                                }
                                BlockPos t = hit.getBlockPos().relative(hit.getDirection());
                                p.connection.teleport(t.getX() + 0.5, t.getY(), t.getZ() + 0.5,
                                        p.getYRot(), p.getXRot());
                                return 1;
                        }))
                );
        }

        public static Identifier id(String path) {
                return Identifier.fromNamespaceAndPath(MOD_ID, path);
        }
}