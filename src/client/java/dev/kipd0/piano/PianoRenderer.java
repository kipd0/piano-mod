package dev.kipd0.piano;

import dev.kipd0.piano.config.NoteBlockData;
import dev.kipd0.piano.config.SongNote;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

public final class PianoRenderer {
    private static final double PADDING =
            0.02;

    private static final GizmoStyle CURRENT_STYLE =
            GizmoStyle.strokeAndFill(
                    0xFF35FF62,
                    3.0F,
                    0x4035FF62
            );

    private static final GizmoStyle NEXT_STYLE =
            GizmoStyle.strokeAndFill(
                    0xFFFF4545,
                    2.5F,
                    0x30FF4545
            );

    private PianoRenderer() {
    }

    public static void register() {
        WorldRenderEvents.END_EXTRACTION.register(
                context -> {

                    if (!PianoClient.PLAYER.isPlaying()) {
                        return;
                    }

                    try (
                            var ignored =
                                    context
                                            .worldRenderer()
                                            .collectPerFrameGizmos()
                    ) {
                        SongNote current =
                                PianoClient.PLAYER
                                        .currentNote();

                        SongNote next =
                                PianoClient.PLAYER
                                        .nextNote();

                        renderNote(
                                current,
                                CURRENT_STYLE
                        );

                        if (next != null
                                && (
                                current == null
                                        || !current.sameNote(next)
                        )) {
                            renderNote(
                                    next,
                                    NEXT_STYLE
                            );
                        }

                        int repeats =
                                PianoClient.PLAYER
                                        .remainingRepeats();

                        if (repeats > 1
                                && current != null) {

                            NoteBlockData data =
                                    PianoClient.CONFIG
                                            .noteForCurrentSong(
                                                    current
                                            );

                            if (data != null) {
                                Gizmos.billboardTextOverBlock(
                                        Integer.toString(
                                                repeats
                                        ),
                                        new BlockPos(
                                                data.x,
                                                data.y,
                                                data.z
                                        ),
                                        0,
                                        0xFFFFFFFF,
                                        1.0F
                                );
                            }
                        }
                    }
                }
        );
    }

    private static void renderNote(
            SongNote note,
            GizmoStyle style
    ) {
        if (note == null
                || note.noteBlock < 0
                || note.noteBlock > 24) {
            return;
        }

        NoteBlockData data =
                PianoClient.CONFIG
                        .noteForCurrentSong(
                                note
                        );

        if (data == null) {
            return;
        }

        BlockPos pos =
                new BlockPos(
                        data.x,
                        data.y,
                        data.z
                );

        Gizmos.cuboid(
                new AABB(pos)
                        .inflate(PADDING),
                style
        );
    }
}
