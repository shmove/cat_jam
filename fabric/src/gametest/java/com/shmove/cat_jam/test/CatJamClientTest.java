package com.shmove.cat_jam.test;

import com.shmove.cat_jam.access.JammingEntity;
import com.shmove.cat_jam.access.JammingEntityModel;
import com.shmove.cat_jam.behaviour.JammingState;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Puts a tamed, sitting cat next to a jukebox, plays a disc and checks that the cat's head bobs.
 */
public class CatJamClientTest implements FabricClientGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("cat_jam-gametest");

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            // Chat (advancement messages) would cover the cat in the screenshots.
            context.runOnClient(client -> client.options.chatVisibility().set(ChatVisiblity.HIDDEN));
            BlockPos player = context.computeOnClient(client -> client.player.blockPosition());
            BlockPos jukebox = player.offset(4, 0, -1);
            BlockPos catPos = player.offset(4, 0, 0);
            world.getServer().runCommand("setblock " + jukebox.getX() + " " + jukebox.getY() + " " + jukebox.getZ() + " minecraft:jukebox");
            world.getServer().runCommand("summon minecraft:cat " + (catPos.getX() + 0.5) + " " + catPos.getY() + " " + (catPos.getZ() + 0.5) + " {Tags:[\"jam\"],NoAI:1b,Rotation:[90f,0f]}");
            world.getServer().runCommand("tp @p " + player.getX() + " " + player.getY() + " " + player.getZ() + " facing " + (catPos.getX() + 0.5) + " " + (catPos.getY() - 1.5) + " " + (catPos.getZ() + 0.5));
            world.getServer().runOnServer(server -> {
                var serverPlayer = server.getPlayerList().getPlayers().getFirst();
                for (Cat cat : serverPlayer.level().getEntitiesOfClass(Cat.class, serverPlayer.getBoundingBox().inflate(10))) {
                    cat.tame(serverPlayer);
                    cat.setOrderedToSit(true);
                    cat.setInSittingPose(true);
                }
            });
            context.waitTicks(10);

            check(context.computeOnClient(client -> cat(client) != null), "the cat is on the client");
            check(context.computeOnClient(client -> ((JammingEntity) cat(client)).cat_jam$isInValidStateToJam()), "a tamed, sitting cat can jam");
            check(context.computeOnClient(client -> !isJamming(cat(client))), "the cat does not jam without music");
            float restingHead = context.computeOnClient(CatJamClientTest::posedHeadPitch);
            context.takeScreenshot("cat_jam-before");

            world.getServer().runOnServer(server -> {
                var level = server.getPlayerList().getPlayers().getFirst().level();
                ((JukeboxBlockEntity) level.getBlockEntity(jukebox)).setTheItem(new ItemStack(Items.MUSIC_DISC_CAT));
            });
            context.waitFor(client -> isJamming(cat(client)), 100);
            LOGGER.info("ok: the cat starts jamming when the jukebox plays");

            List<Float> pitches = new ArrayList<>();
            for (int i = 0; i < 30; i++) {
                pitches.add(context.computeOnClient(CatJamClientTest::posedHeadPitch));
                if (i == 12) context.takeScreenshot("cat_jam-jamming");
                context.waitTick();
            }
            LOGGER.info("Head pitch at rest {}, while jamming {}", restingHead, pitches);
            long distinct = pitches.stream().distinct().count();
            float maxNod = (float) pitches.stream().mapToDouble(p -> p - restingHead).max().orElse(0);
            check(distinct >= 5, "the head pose changes from tick to tick (" + distinct + " distinct pitches)");
            check(maxNod >= 0.09f, "the head nods further down than at rest (by " + maxNod + " rad)");

            world.getServer().runOnServer(server -> {
                var level = server.getPlayerList().getPlayers().getFirst().level();
                ((JukeboxBlockEntity) level.getBlockEntity(jukebox)).popOutTheItem();
            });
            context.waitFor(client -> !isJamming(cat(client)), 100);
            LOGGER.info("ok: the cat stops jamming when the disc is taken out");
        }
    }

    private static Cat cat(Minecraft client) {
        for (var entity : client.level.entitiesForRendering()) {
            if (entity instanceof Cat cat) return cat;
        }
        return null;
    }

    private static boolean isJamming(Cat cat) {
        JammingState state = ((JammingEntity) cat).cat_jam$getJammingState();
        return state.getNodTick() >= 0 || state.getSlightNodTick() >= 0;
    }

    /** Builds a render state for the cat and poses its model, as rendering does, then reads the head pitch. */
    @SuppressWarnings("unchecked")
    private static float posedHeadPitch(Minecraft client) {
        Cat cat = cat(client);
        EntityRenderer<? super Cat, ?> renderer = client.getEntityRenderDispatcher().getRenderer(cat);
        var living = (LivingEntityRenderer<Cat, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.LivingEntityRenderState>>) (Object) renderer;
        var state = living.createRenderState(cat, 0f);
        living.getModel().setupAnim(state);
        return ((JammingEntityModel) living.getModel()).cat_jam$getHead().xRot;
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("Check failed: " + what);
        }
        LOGGER.info("ok: {}", what);
    }
}
