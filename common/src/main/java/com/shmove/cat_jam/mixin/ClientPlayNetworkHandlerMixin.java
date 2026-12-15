package com.shmove.cat_jam.mixin;

import com.shmove.cat_jam.cat_jam;
import com.shmove.cat_jam.discs.Disc;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.block.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPlayNetworkHandlerMixin implements TickablePacketListener, ClientGamePacketListener {

    @Shadow public abstract RegistryAccess.Frozen registryAccess();

    @Inject(method = "handleLevelEvent(Lnet/minecraft/network/protocol/game/ClientboundLevelEventPacket;)V", at = @At("TAIL"))
    public void onNetworkJukeboxWorldEvent(ClientboundLevelEventPacket packet, CallbackInfo ci) {

        final BlockPos pos = packet.getPos();

        // Additional behaviour when jukebox disc is inserted or ejected
        if (packet.getType() == LevelEvent.SOUND_PLAY_JUKEBOX_SONG) {
            try {
                final Registry<JukeboxSong> jukeboxSongRegistry = this.registryAccess().lookup(Registries.JUKEBOX_SONG).orElseThrow(() -> new RuntimeException("Failed to get jukebox song registry"));
                final JukeboxSong song = jukeboxSongRegistry.byId(packet.getData());
                if (song == null) throw new RuntimeException("Failed to discern sound event value " + packet.getData());

                final String discID = song.soundEvent().getRegisteredName();
                final Disc disc = cat_jam.discManager.getDisc(discID);
                cat_jam.addMusicSource(pos, disc);
            } catch (RuntimeException ex) {
                cat_jam.LOGGER.error("Couldn't handle world event with jukebox at (" + packet.getPos().toShortString() + ") with error; " + ex.getMessage());
            }
        }
        else if (packet.getType() == LevelEvent.SOUND_STOP_JUKEBOX_SONG) {
            cat_jam.removeMusicSource(pos);
        }

    }

}
