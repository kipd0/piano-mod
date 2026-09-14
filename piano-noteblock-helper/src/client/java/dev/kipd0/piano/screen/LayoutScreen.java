package dev.kipd0.piano.screen;

import dev.kipd0.piano.PianoClient;
import dev.kipd0.piano.config.NoteBlockData;
import dev.kipd0.piano.config.NoteBlockLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LayoutScreen extends Screen {
    private EditBox nameBox;
    private String message = "Look at a note block in the world and press B to assign it.";

    public LayoutScreen() {
        super(Component.literal("Piano Layouts"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int panelWidth = Math.min(520, width - 40);
        int left = center - panelWidth / 2;

        addRenderableWidget(Button.builder(Component.literal("< Layout"), button -> {
            PianoClient.CONFIG.cycleLayout(-1);
            syncName();
        }).bounds(left, 36, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Layout >"), button -> {
            PianoClient.CONFIG.cycleLayout(1);
            syncName();
        }).bounds(left + panelWidth - 90, 36, 90, 20).build());

        nameBox = new EditBox(font, left, 72, panelWidth - 255, 20, Component.literal("Layout name"));
        nameBox.setMaxLength(80);
        addRenderableWidget(nameBox);
        syncName();

        addRenderableWidget(Button.builder(Component.literal("New"), button -> createLayout())
                .bounds(left + panelWidth - 245, 72, 55, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Rename"), button -> renameLayout())
                .bounds(left + panelWidth - 185, 72, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Clear"), button -> clearLayout())
                .bounds(left + panelWidth - 110, 72, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Delete"), button -> deleteLayout())
                .bounds(left + panelWidth - 55, 72, 55, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Song Editor"), button ->
                Minecraft.getInstance().setScreen(new SongScreen()))
                .bounds(center - 105, height - 32, 100, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center + 5, height - 32, 100, 20).build());
    }

    private void createLayout() {
        String name = nameBox.getValue();
        if (PianoClient.CONFIG.createLayout(name)) {
            message = "Created layout: " + PianoClient.CONFIG.currentLayoutName();
            syncName();
        } else {
            message = "Enter a new, unique layout name.";
        }
    }

    private void renameLayout() {
        String oldName = PianoClient.CONFIG.currentLayoutName();
        if (PianoClient.CONFIG.renameCurrentLayout(nameBox.getValue())) {
            message = "Renamed " + oldName + " to " + PianoClient.CONFIG.currentLayoutName();
            syncName();
        } else {
            message = "That layout name is empty or already in use.";
        }
    }

    private void clearLayout() {
        PianoClient.CONFIG.clearCurrentLayout();
        message = "Cleared all assignments from " + PianoClient.CONFIG.currentLayoutName();
    }

    private void deleteLayout() {
        String deleted = PianoClient.CONFIG.currentLayoutName();
        if (PianoClient.CONFIG.deleteCurrentLayout()) {
            message = "Deleted layout: " + deleted;
            syncName();
        } else {
            message = "You must keep at least one layout.";
        }
    }

    private void syncName() {
        if (nameBox != null) {
            nameBox.setValue(PianoClient.CONFIG.currentLayoutName());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);

        int center = width / 2;
        int panelWidth = Math.min(520, width - 40);
        int left = center - panelWidth / 2;

        graphics.drawCenteredString(font, "Piano Layouts", center, 15, 0xFFFFFF);
        graphics.drawCenteredString(font, "Selected: " + PianoClient.CONFIG.currentLayoutName(), center, 42, 0xFFFF55);

        NoteBlockLayout layout = PianoClient.CONFIG.currentLayout();
        int assigned = layout == null ? 0 : layout.noteBlocks.size();
        graphics.drawCenteredString(font, "Assigned " + assigned + " / 25 notes", center, 103, 0xAAAAAA);
        graphics.drawCenteredString(font, message, center, 119, 0xDDDDDD);

        if (layout != null) {
            drawAssignments(graphics, layout, left, 145, panelWidth);
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawAssignments(GuiGraphics graphics, NoteBlockLayout layout, int left, int top, int panelWidth) {
        int columnWidth = panelWidth / 2;

        for (int note = 0; note <= 24; note++) {
            int column = note < 13 ? 0 : 1;
            int row = column == 0 ? note : note - 13;
            int x = left + column * columnWidth;
            int y = top + row * 13;

            NoteBlockData data = layout.noteBlocks.get(note);
            String text;
            int color;

            if (data == null) {
                text = String.format("%2d  -  missing", note);
                color = 0x777777;
            } else {
                String instrument = data.instrument == null || data.instrument.isBlank()
                        ? "unknown"
                        : data.instrument.replace('_', ' ');
                text = String.format("%2d  +  %s  [%d, %d, %d]", note, instrument, data.x, data.y, data.z);
                color = 0x55FF55;
            }

            graphics.drawString(font, text, x, y, color, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
