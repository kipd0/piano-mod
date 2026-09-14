package dev.kipd0.piano.screen;

import dev.kipd0.piano.PianoClient;
import dev.kipd0.piano.config.Song;
import dev.kipd0.piano.config.SongNote;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SongScreen extends Screen {
    private static final int BOX_WIDTH = 100;
    private static final int BOX_HEIGHT = 20;
    private static final int GAP = 6;

    private final Map<String, Button> songButtons =
            new LinkedHashMap<>();

    private final Map<String, Button> layoutButtons =
            new LinkedHashMap<>();

    private EditBox nameBox;
    private EditBox sequenceBox;

    private String message =
            "Harp uses only the number. Other instruments use a 2-letter code.";

    private int sequenceTop;

    public SongScreen() {
        super(Component.literal("Song Editor"));
    }

    @Override
    protected void init() {
        songButtons.clear();
        layoutButtons.clear();

        int center = width / 2;
        int panelWidth = Math.min(600, width - 40);
        int left = center - panelWidth / 2;
        int columns = gridColumns(panelWidth);

        int songGridTop = 36;

        List<String> songs =
                PianoClient.CONFIG.songNames();

        for (int i = 0; i < songs.size(); i++) {
            String name = songs.get(i);

            int x =
                    left
                            + (i % columns)
                            * (BOX_WIDTH + GAP);

            int y =
                    songGridTop
                            + (i / columns)
                            * (BOX_HEIGHT + GAP);

            Button button =
                    Button.builder(
                                    Component.literal(
                                            songLabel(name)
                                    ),
                                    pressed ->
                                            selectSong(name)
                            )
                            .bounds(
                                    x,
                                    y,
                                    BOX_WIDTH,
                                    BOX_HEIGHT
                            )
                            .build();

            songButtons.put(name, button);
            addRenderableWidget(button);
        }

        int plusIndex = songs.size();

        int plusX =
                left
                        + (plusIndex % columns)
                        * (BOX_WIDTH + GAP);

        int plusY =
                songGridTop
                        + (plusIndex / columns)
                        * (BOX_HEIGHT + GAP);

        addRenderableWidget(
                Button.builder(
                                Component.literal("+"),
                                button -> createSong()
                        )
                        .bounds(
                                plusX,
                                plusY,
                                BOX_WIDTH,
                                BOX_HEIGHT
                        )
                        .build()
        );

        int songRows =
                (plusIndex / columns) + 1;

        int nameTop =
                songGridTop
                        + songRows
                        * (BOX_HEIGHT + GAP)
                        + 8;

        nameBox =
                new EditBox(
                        font,
                        left,
                        nameTop,
                        panelWidth - 135,
                        20,
                        Component.literal("Song name")
                );

        nameBox.setMaxLength(80);

        addRenderableWidget(nameBox);

        addRenderableWidget(
                Button.builder(
                                Component.literal("Rename"),
                                button -> renameSong()
                        )
                        .bounds(
                                left + panelWidth - 125,
                                nameTop,
                                65,
                                20
                        )
                        .build()
        );

        addRenderableWidget(
                Button.builder(
                                Component.literal("Delete"),
                                button -> deleteSong()
                        )
                        .bounds(
                                left + panelWidth - 55,
                                nameTop,
                                55,
                                20
                        )
                        .build()
        );

        int layoutLabelY =
                nameTop + 36;

        int layoutGridTop =
                layoutLabelY + 14;

        List<String> layouts =
                PianoClient.CONFIG.layoutNames();

        for (int i = 0; i < layouts.size(); i++) {
            String name = layouts.get(i);

            int x =
                    left
                            + (i % columns)
                            * (BOX_WIDTH + GAP);

            int y =
                    layoutGridTop
                            + (i / columns)
                            * (BOX_HEIGHT + GAP);

            Button button =
                    Button.builder(
                                    Component.literal(
                                            layoutLabel(name)
                                    ),
                                    pressed ->
                                            selectLayout(name)
                            )
                            .bounds(
                                    x,
                                    y,
                                    BOX_WIDTH,
                                    BOX_HEIGHT
                            )
                            .build();

            layoutButtons.put(name, button);
            addRenderableWidget(button);
        }

        int layoutRows =
                Math.max(
                        1,
                        (
                                layouts.size()
                                        + columns
                                        - 1
                        ) / columns
                );

        sequenceTop =
                layoutGridTop
                        + layoutRows
                        * (BOX_HEIGHT + GAP)
                        + 20;

        sequenceBox =
                new EditBox(
                        font,
                        left,
                        sequenceTop,
                        panelWidth - 95,
                        20,
                        Component.literal(
                                "Song sequence"
                        )
                );

        sequenceBox.setMaxLength(32767);

        sequenceBox.setHint(
                Component.literal(
                        "Example: 4, 6BE, 7, 9BS, 6FL"
                )
        );

        addRenderableWidget(sequenceBox);

        addRenderableWidget(
                Button.builder(
                                Component.literal("Save"),
                                button -> saveSequence()
                        )
                        .bounds(
                                left + panelWidth - 85,
                                sequenceTop,
                                85,
                                20
                        )
                        .build()
        );

        addRenderableWidget(
                Button.builder(
                                Component.literal(
                                        "Layout Editor"
                                ),
                                button ->
                                        Minecraft
                                                .getInstance()
                                                .setScreen(
                                                        new LayoutScreen()
                                                )
                        )
                        .bounds(
                                center - 105,
                                height - 32,
                                100,
                                20
                        )
                        .build()
        );

        addRenderableWidget(
                Button.builder(
                                Component.literal("Done"),
                                button -> onClose()
                        )
                        .bounds(
                                center + 5,
                                height - 32,
                                100,
                                20
                        )
                        .build()
        );

        syncEditors();
    }

    private void selectSong(String name) {
        PianoClient.PLAYER.stop();

        PianoClient.CONFIG.selectSong(name);

        syncEditors();
        refreshSongButtons();
        refreshLayoutButtons();

        message =
                "Selected song: " + name;
    }

    private void createSong() {
        String name =
                nextAvailableName(
                        "New Song",
                        PianoClient.CONFIG.songNames()
                );

        if (PianoClient.CONFIG.createSong(name)) {
            PianoClient.PLAYER.stop();

            message =
                    "Created "
                            + name
                            + ". Rename it below if you want.";

            rebuildWidgets();
        }
    }

    private void renameSong() {
        String oldName =
                PianoClient.CONFIG.currentSongName();

        String sequence =
                sequenceBox == null
                        ? ""
                        : sequenceBox.getValue();

        if (PianoClient.CONFIG.renameCurrentSong(
                nameBox.getValue()
        )) {
            message =
                    "Renamed "
                            + oldName
                            + " to "
                            + PianoClient.CONFIG.currentSongName();

            rebuildWidgets();

            if (sequenceBox != null) {
                sequenceBox.setValue(sequence);
            }

        } else {
            message =
                    "That song name is empty or already in use.";
        }
    }

    private void deleteSong() {
        String deleted =
                PianoClient.CONFIG.currentSongName();

        PianoClient.PLAYER.stop();

        PianoClient.CONFIG.deleteCurrentSong();

        message =
                "Deleted song: " + deleted;

        rebuildWidgets();
    }

    private void selectLayout(String name) {
        if (PianoClient.CONFIG
                .setCurrentSongLayout(name)) {

            refreshLayoutButtons();

            message =
                    "Linked layout: " + name;
        }
    }

    private void saveSequence() {
        List<SongNote> notes =
                parseSequence(
                        sequenceBox.getValue()
                );

        if (notes == null) {
            return;
        }

        PianoClient.CONFIG
                .replaceCurrentSongNotes(notes);

        PianoClient.PLAYER.stop();

        sequenceBox.setValue(
                formatSequence(
                        PianoClient.CONFIG.currentSong()
                )
        );

        message =
                "Saved "
                        + notes.size()
                        + " notes.";
    }

    private void syncEditors() {
        Song song =
                PianoClient.CONFIG.currentSong();

        if (song == null) {
            return;
        }

        if (nameBox != null) {
            nameBox.setValue(song.name);
        }

        if (sequenceBox != null) {
            sequenceBox.setValue(
                    formatSequence(song)
            );
        }
    }

    private void refreshSongButtons() {
        String selected =
                PianoClient.CONFIG.currentSongName();

        for (Map.Entry<String, Button> entry
                : songButtons.entrySet()) {

            String name =
                    entry.getKey();

            entry.getValue()
                    .setMessage(
                            Component.literal(
                                    name.equals(selected)
                                            ? "[ " + name + " ]"
                                            : name
                            )
                    );
        }
    }

    private void refreshLayoutButtons() {
        Song song =
                PianoClient.CONFIG.currentSong();

        String selected =
                song == null
                        ? ""
                        : song.layout;

        for (Map.Entry<String, Button> entry
                : layoutButtons.entrySet()) {

            String name =
                    entry.getKey();

            entry.getValue()
                    .setMessage(
                            Component.literal(
                                    name.equals(selected)
                                            ? "[ " + name + " ]"
                                            : name
                            )
                    );
        }
    }

    private String songLabel(String name) {
        return name.equals(
                PianoClient.CONFIG.currentSongName()
        )
                ? "[ " + name + " ]"
                : name;
    }

    private String layoutLabel(String name) {
        Song song =
                PianoClient.CONFIG.currentSong();

        return song != null
                && name.equals(song.layout)
                ? "[ " + name + " ]"
                : name;
    }

    private List<SongNote> parseSequence(
            String raw
    ) {
        List<SongNote> notes =
                new ArrayList<>();

        String trimmed =
                raw.trim();

        if (trimmed.isEmpty()) {
            return notes;
        }

        String[] values =
                trimmed.split(",");

        for (String value : values) {
            try {
                notes.add(
                        SongNote.parseToken(value)
                );

            } catch (IllegalArgumentException exception) {
                message =
                        exception.getMessage();

                return null;
            }
        }

        return notes;
    }

    private static String formatSequence(
            Song song
    ) {
        if (song == null
                || song.notes == null) {
            return "";
        }

        return song.notes
                .stream()
                .map(SongNote::token)
                .collect(
                        Collectors.joining(", ")
                );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        renderBackground(
                graphics,
                mouseX,
                mouseY,
                delta
        );

        int center = width / 2;
        int panelWidth =
                Math.min(600, width - 40);

        int left =
                center - panelWidth / 2;

        Song song =
                PianoClient.CONFIG.currentSong();

        graphics.drawCenteredString(
                font,
                "Song Editor",
                center,
                15,
                0xFFFFFF
        );

        graphics.drawString(
                font,
                "Song name",
                left,
                nameBox.getY() - 11,
                0xAAAAAA,
                false
        );

        int layoutLabelY =
                nameBox.getY() + 36;

        graphics.drawString(
                font,
                "Layout for this song",
                left,
                layoutLabelY,
                0xAAAAAA,
                false
        );

        graphics.drawString(
                font,
                "Sequence",
                left,
                sequenceTop - 11,
                0xAAAAAA,
                false
        );

        graphics.drawString(
                font,
                "Harp: 5    Bell: 5BE    Bass: 5BS    Flute: 5FL",
                left,
                sequenceTop + 27,
                0x888888,
                false
        );

        graphics.drawString(
                font,
                "More codes: BD SN HT GU CH XY IX CB DI BT BJ PL",
                left,
                sequenceTop + 40,
                0x888888,
                false
        );

        if (song != null) {
            graphics.drawString(
                    font,
                    "Notes: "
                            + song.notes.size(),
                    left,
                    sequenceTop + 57,
                    0xAAAAAA,
                    false
            );
        }

        graphics.drawCenteredString(
                font,
                message,
                center,
                sequenceTop + 76,
                0xDDDDDD
        );

        graphics.drawCenteredString(
                font,
                "Press P in the world to play or stop the selected song.",
                center,
                sequenceTop + 94,
                0x777777
        );

        super.render(
                graphics,
                mouseX,
                mouseY,
                delta
        );
    }

    private int gridColumns(
            int panelWidth
    ) {
        return Math.max(
                1,
                panelWidth
                        / (BOX_WIDTH + GAP)
        );
    }

    private static String nextAvailableName(
            String base,
            List<String> existing
    ) {
        if (!existing.contains(base)) {
            return base;
        }

        int number = 2;

        while (
                existing.contains(
                        base + " " + number
                )
        ) {
            number++;
        }

        return base
                + " "
                + number;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
