package dev.kipd0.piano.screen;

import dev.kipd0.piano.PianoClient;
import dev.kipd0.piano.config.Song;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SongScreen extends Screen {
    private EditBox nameBox;
    private EditBox sequenceBox;
    private String message = "Edit the sequence as comma-separated note numbers from 0 to 24.";

    public SongScreen() {
        super(Component.literal("Song Editor"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int panelWidth = Math.min(520, width - 40);
        int left = center - panelWidth / 2;

        addRenderableWidget(Button.builder(Component.literal("< Song"), button -> {
            PianoClient.PLAYER.stop();
            PianoClient.CONFIG.cycleSong(-1);
            loadSong();
        }).bounds(left, 36, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Song >"), button -> {
            PianoClient.PLAYER.stop();
            PianoClient.CONFIG.cycleSong(1);
            loadSong();
        }).bounds(left + panelWidth - 90, 36, 90, 20).build());

        nameBox = new EditBox(font, left, 74, panelWidth - 190, 20, Component.literal("Song name"));
        nameBox.setMaxLength(80);
        addRenderableWidget(nameBox);

        addRenderableWidget(Button.builder(Component.literal("New"), button -> newSong())
                .bounds(left + panelWidth - 180, 74, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Save"), button -> saveSong())
                .bounds(left + panelWidth - 125, 74, 55, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Delete"), button -> deleteSong())
                .bounds(left + panelWidth - 65, 74, 65, 20).build());

        addRenderableWidget(Button.builder(Component.literal("< Layout"), button -> {
            PianoClient.CONFIG.cycleCurrentSongLayout(-1);
            message = "Linked layout: " + PianoClient.CONFIG.currentSong().layout;
        }).bounds(left, 116, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Layout >"), button -> {
            PianoClient.CONFIG.cycleCurrentSongLayout(1);
            message = "Linked layout: " + PianoClient.CONFIG.currentSong().layout;
        }).bounds(left + panelWidth - 90, 116, 90, 20).build());

        sequenceBox = new EditBox(font, left, 164, panelWidth, 20, Component.literal("Song sequence"));
        sequenceBox.setMaxLength(32767);
        sequenceBox.setHint(Component.literal("Example: 4, 6, 7, 9, 6, 6, 4"));
        addRenderableWidget(sequenceBox);

        addRenderableWidget(Button.builder(Component.literal("Layout Editor"), button ->
                Minecraft.getInstance().setScreen(new LayoutScreen()))
                .bounds(center - 105, height - 32, 100, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center + 5, height - 32, 100, 20).build());

        loadSong();
    }

    private void loadSong() {
        Song song = PianoClient.CONFIG.currentSong();
        if (song == null || nameBox == null || sequenceBox == null) {
            return;
        }

        nameBox.setValue(song.name);
        sequenceBox.setValue(formatSequence(song));
        message = "Loaded " + song.name;
    }

    private void newSong() {
        String name = nameBox.getValue().trim();
        if (PianoClient.CONFIG.createSong(name)) {
            PianoClient.PLAYER.stop();
            loadSong();
            message = "Created song: " + PianoClient.CONFIG.currentSongName();
        } else {
            message = "Enter a new, unique song name.";
        }
    }

    private void saveSong() {
        List<Integer> notes = parseSequence(sequenceBox.getValue());
        if (notes == null) {
            return;
        }

        String requestedName = nameBox.getValue().trim();
        if (!PianoClient.CONFIG.renameCurrentSong(requestedName)) {
            message = "That song name is empty or already in use.";
            return;
        }

        PianoClient.CONFIG.replaceCurrentSongNotes(notes);
        PianoClient.PLAYER.stop();
        loadSong();
        message = "Saved " + PianoClient.CONFIG.currentSongName() + " with " + notes.size() + " notes.";
    }

    private void deleteSong() {
        String deleted = PianoClient.CONFIG.currentSongName();
        PianoClient.PLAYER.stop();
        PianoClient.CONFIG.deleteCurrentSong();
        loadSong();
        message = "Deleted song: " + deleted;
    }

    private List<Integer> parseSequence(String raw) {
        List<Integer> notes = new ArrayList<>();
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return notes;
        }

        String[] values = trimmed.split("[,\\s]+");
        for (String value : values) {
            try {
                int note = Integer.parseInt(value);
                if (note < 0 || note > 24) {
                    message = "Every note must be between 0 and 24. Invalid value: " + value;
                    return null;
                }
                notes.add(note);
            } catch (NumberFormatException exception) {
                message = "Invalid note: " + value;
                return null;
            }
        }
        return notes;
    }

    private static String formatSequence(Song song) {
        return song.notes.stream()
                .map(note -> Integer.toString(note.noteBlock))
                .collect(Collectors.joining(", "));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);

        int center = width / 2;
        int panelWidth = Math.min(520, width - 40);
        int left = center - panelWidth / 2;
        Song song = PianoClient.CONFIG.currentSong();

        graphics.drawCenteredString(font, "Song Editor", center, 15, 0xFFFFFF);
        graphics.drawCenteredString(font, "Selected: " + PianoClient.CONFIG.currentSongName(), center, 42, 0xFFFF55);

        graphics.drawString(font, "Song name", left, 62, 0xAAAAAA, false);
        graphics.drawCenteredString(font,
                "Linked layout: " + (song == null ? "-" : song.layout),
                center,
                121,
                0x55FF55
        );

        graphics.drawString(font, "Sequence", left, 151, 0xAAAAAA, false);
        if (song != null) {
            graphics.drawString(font, "Notes: " + song.notes.size(), left, 196, 0xAAAAAA, false);
        }
        graphics.drawCenteredString(font, message, center, 218, 0xDDDDDD);
        graphics.drawCenteredString(font, "Press P in the world to play or stop the selected song.", center, 238, 0x888888);

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
