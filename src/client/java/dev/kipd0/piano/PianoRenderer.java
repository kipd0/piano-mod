package dev.kipd0.piano;

import dev.kipd0.piano.config.NoteBlockData;
import dev.kipd0.piano.config.SongNote;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.world.phys.AABB;

import java.util.List;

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

    private static final RenderStateDataKey<List<SimpleGizmoCollector.GizmoInstance>> NOTE_MARKERS =
            RenderStateDataKey.create(() -> "Piano note markers");

    private PianoRenderer() {
    }

    public static void register() {
        LevelExtractionEvents.END_EXTRACTION.register(context -> {
            if (!PianoClient.PLAYER.isPlaying()) {
                context.levelState().setData(NOTE_MARKERS, null);
                return;
            }

            SimpleGizmoCollector collector = new SimpleGizmoCollector();
            try (var ignored = Gizmos.withCollector(collector)) {
                SongNote current = PianoClient.PLAYER.currentNote();
                SongNote next = PianoClient.PLAYER.nextNote();
                renderNote(current, CURRENT_STYLE);

                if (next != null && !next.sameNote(current)) {
                    renderNote(next, NEXT_STYLE);
                }

                int repeats = PianoClient.PLAYER.remainingRepeats();
                if (repeats > 1 && current != null) {
                    NoteBlockData data = PianoClient.CONFIG.noteForCurrentSong(current);
                    if (data != null) {
                        Gizmos.billboardTextOverBlock(
                                Integer.toString(repeats),
                                new BlockPos(data.x, data.y, data.z),
                                0,
                                0xFFFFFFFF,
                                1.0F
                        );
                    }
                }
            }

            context.levelState().setData(NOTE_MARKERS, collector.drainGizmos());
        });

        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            var markers = context.levelState().getData(NOTE_MARKERS);
            if (markers != null) {
                context.levelRenderer().addMainThreadGizmos(markers);
            }
        });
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
