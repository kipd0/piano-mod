package dev.kipd0.piano;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kipd0.piano.config.NoteBlockData;
import dev.kipd0.piano.config.PianoConfig;
import dev.kipd0.piano.config.SongNote;
import dev.kipd0.piano.screen.LayoutScreen;
import dev.kipd0.piano.screen.SongScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PianoClient implements ClientModInitializer {
    public static final PianoConfig CONFIG =
            PianoConfig.load();

    public static final SongPlayer PLAYER =
            new SongPlayer();

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(
                            "piano",
                            "main"
                    )
            );

    private static KeyMapping layoutEditorKey;
    private static KeyMapping songEditorKey;
    private static KeyMapping playSongKey;
    private static KeyMapping assignNoteKey;

    @Override
    public void onInitializeClient() {
        layoutEditorKey =
                register(
                        "key.piano.layout_editor",
                        InputConstants.KEY_N
                );

        songEditorKey =
                register(
                        "key.piano.song_editor",
                        InputConstants.KEY_M
                );

        playSongKey =
                register(
                        "key.piano.play_song",
                        InputConstants.KEY_P
                );

        assignNoteKey =
                register(
                        "key.piano.assign_note",
                        InputConstants.KEY_B
                );

        ClientTickEvents.END_CLIENT_TICK
                .register(
                        this::onClientTick
                );

        AttackBlockCallback.EVENT.register(
                (player, level, hand, pos, direction) -> {

                    if (!level.isClientSide()
                            || !PLAYER.isPlaying()) {
                        return InteractionResult.PASS;
                    }

                    SongNote current =
                            PLAYER.currentNote();

                    NoteBlockData expected =
                            CONFIG.noteForCurrentSong(
                                    current
                            );

                    if (current != null
                            && expected != null
                            && expected.x == pos.getX()
                            && expected.y == pos.getY()
                            && expected.z == pos.getZ()) {

                        BlockState state =
                                level.getBlockState(pos);

                        if (state.is(Blocks.NOTE_BLOCK)) {
                            int actualNote =
                                    state.getValue(
                                            NoteBlock.NOTE
                                    );

                            String actualInstrument =
                                    state.getValue(
                                                    NoteBlock.INSTRUMENT
                                            )
                                            .getSerializedName();

                            if (actualNote
                                    == current.noteBlock

                                    && SongNote
                                    .normalizeInstrument(
                                            actualInstrument
                                    )
                                    .equals(
                                            SongNote
                                                    .normalizeInstrument(
                                                            current.instrument
                                                    )
                                    )) {

                                PLAYER.acceptCurrentNote();
                            }
                        }
                    }

                    return InteractionResult.PASS;
                }
        );

        PianoRenderer.register();
    }

    private void onClientTick(
            Minecraft client
    ) {
        while (layoutEditorKey.consumeClick()) {
            if (client.screen == null) {
                client.setScreen(
                        new LayoutScreen()
                );
            }
        }

        while (songEditorKey.consumeClick()) {
            if (client.screen == null) {
                client.setScreen(
                        new SongScreen()
                );
            }
        }

        while (playSongKey.consumeClick()) {
            if (client.screen != null) {
                continue;
            }

            if (PLAYER.isPlaying()) {
                PLAYER.stop();

                message(
                        client,
                        "Stopped song"
                );

            } else {
                CONFIG.activateCurrentSongLayout();

                if (PLAYER.play(
                        CONFIG.currentSong()
                )) {
                    message(
                            client,
                            "Playing: "
                                    + CONFIG.currentSongName()
                    );

                } else {
                    message(
                            client,
                            "The selected song has no notes"
                    );
                }
            }
        }

        while (assignNoteKey.consumeClick()) {
            if (client.screen == null) {
                assignLookedAtNote(client);
            }
        }
    }

    private void assignLookedAtNote(
            Minecraft client
    ) {
        if (client.level == null
                || client.player == null) {
            return;
        }

        if (!(client.hitResult
                instanceof BlockHitResult hit)) {

            message(
                    client,
                    "Look at a note block first"
            );

            return;
        }

        BlockPos pos =
                hit.getBlockPos();

        BlockState state =
                client.level.getBlockState(pos);

        if (!state.is(Blocks.NOTE_BLOCK)) {
            message(
                    client,
                    "That block is not a note block"
            );

            return;
        }

        int note =
                state.getValue(
                        NoteBlock.NOTE
                );

        String instrument =
                state.getValue(
                                NoteBlock.INSTRUMENT
                        )
                        .getSerializedName();

        NoteBlockData data =
                new NoteBlockData(
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        instrument
                );

        NoteBlockData previous =
                CONFIG.assignNote(
                        note,
                        data
                );

        String token =
                SongNote.token(
                        note,
                        instrument
                );

        String action =
                previous != null
                        && !previous.samePosition(data)
                        ? "Replaced"
                        : "Saved";

        message(
                client,
                action
                        + " "
                        + token
                        + " ("
                        + prettyInstrument(instrument)
                        + ") to "
                        + CONFIG.currentLayoutName()
        );
    }

    private static KeyMapping register(
            String translationKey,
            int key
    ) {
        return KeyBindingHelper
                .registerKeyBinding(
                        new KeyMapping(
                                translationKey,
                                InputConstants.Type.KEYSYM,
                                key,
                                CATEGORY
                        )
                );
    }

    private static void message(
            Minecraft client,
            String text
    ) {
        if (client.player != null) {
            client.player
                    .displayClientMessage(
                            Component.literal(text),
                            true
                    );
        }
    }

    private static String prettyInstrument(
            String instrument
    ) {
        if (instrument == null
                || instrument.isBlank()) {
            return "unknown";
        }

        return instrument.replace(
                '_',
                ' '
        );
    }
}
