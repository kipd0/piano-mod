package dev.kipd0.piano.screen;

import dev.kipd0.piano.PianoClient;
import dev.kipd0.piano.config.NoteBlockData;
import dev.kipd0.piano.config.NoteBlockLayout;
import dev.kipd0.piano.config.SongNote;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LayoutScreen extends Screen {
    private static final int BOX_WIDTH =
            100;

    private static final int BOX_HEIGHT =
            20;

    private static final int GAP =
            6;

    private final Map<String, Button> layoutButtons =
            new LinkedHashMap<>();

    private EditBox nameBox;

    private String message =
            "Look at a note block in the world and press B to assign it.";

    private int assignmentsTop;

    public LayoutScreen() {
        super(
                Component.literal(
                        "Piano Layouts"
                )
        );
    }

    @Override
    protected void init() {
        layoutButtons.clear();

        int center =
                width / 2;

        int panelWidth =
                Math.min(
                        600,
                        width - 40
                );

        int left =
                center - panelWidth / 2;

        int gridTop =
                36;

        List<String> names =
                PianoClient.CONFIG
                        .layoutNames();

        int columns =
                gridColumns(
                        panelWidth
                );

        for (
                int i = 0;
                i < names.size();
                i++
        ) {
            String name =
                    names.get(i);

            int x =
                    left
                            + (i % columns)
                            * (BOX_WIDTH + GAP);

            int y =
                    gridTop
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

            layoutButtons.put(
                    name,
                    button
            );

            addRenderableWidget(
                    button
            );
        }

        int plusIndex =
                names.size();

        int plusX =
                left
                        + (plusIndex % columns)
                        * (BOX_WIDTH + GAP);

        int plusY =
                gridTop
                        + (plusIndex / columns)
                        * (BOX_HEIGHT + GAP);

        addRenderableWidget(
                Button.builder(
                                Component.literal("+"),
                                button ->
                                        createLayout()
                        )
                        .bounds(
                                plusX,
                                plusY,
                                BOX_WIDTH,
                                BOX_HEIGHT
                        )
                        .build()
        );

        int rows =
                (plusIndex / columns) + 1;

        int controlsTop =
                gridTop
                        + rows
                        * (BOX_HEIGHT + GAP)
                        + 8;

        nameBox =
                new EditBox(
                        font,
                        left,
                        controlsTop,
                        panelWidth - 190,
                        20,
                        Component.literal(
                                "Layout name"
                        )
                );

        nameBox.setMaxLength(80);

        addRenderableWidget(
                nameBox
        );

        syncName();

        addRenderableWidget(
                Button.builder(
                                Component.literal(
                                        "Rename"
                                ),
                                button ->
                                        renameLayout()
                        )
                        .bounds(
                                left + panelWidth - 180,
                                controlsTop,
                                65,
                                20
                        )
                        .build()
        );

        addRenderableWidget(
                Button.builder(
                                Component.literal(
                                        "Clear"
                                ),
                                button ->
                                        clearLayout()
                        )
                        .bounds(
                                left + panelWidth - 110,
                                controlsTop,
                                50,
                                20
                        )
                        .build()
        );

        addRenderableWidget(
                Button.builder(
                                Component.literal(
                                        "Delete"
                                ),
                                button ->
                                        deleteLayout()
                        )
                        .bounds(
                                left + panelWidth - 55,
                                controlsTop,
                                55,
                                20
                        )
                        .build()
        );

        assignmentsTop =
                controlsTop + 54;

        addRenderableWidget(
                Button.builder(
                                Component.literal(
                                        "Song Editor"
                                ),
                                button ->
                                        Minecraft
                                                .getInstance()
                                                .setScreen(
                                                        new SongScreen()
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
                                Component.literal(
                                        "Done"
                                ),
                                button ->
                                        onClose()
                        )
                        .bounds(
                                center + 5,
                                height - 32,
                                100,
                                20
                        )
                        .build()
        );
    }

    private void selectLayout(
            String name
    ) {
        if (PianoClient.CONFIG
                .selectLayout(name)) {

            syncName();
            refreshLayoutButtons();

            message =
                    "Selected layout: "
                            + name;
        }
    }

    private void createLayout() {
        String name =
                nextAvailableName(
                        "New Layout",
                        PianoClient.CONFIG
                                .layoutNames()
                );

        if (PianoClient.CONFIG
                .createLayout(name)) {

            message =
                    "Created "
                            + name
                            + ". Rename it below if you want.";

            rebuildWidgets();
        }
    }

    private void renameLayout() {
        String oldName =
                PianoClient.CONFIG
                        .currentLayoutName();

        if (PianoClient.CONFIG
                .renameCurrentLayout(
                        nameBox.getValue()
                )) {

            message =
                    "Renamed "
                            + oldName
                            + " to "
                            + PianoClient.CONFIG
                            .currentLayoutName();

            rebuildWidgets();

        } else {
            message =
                    "That layout name is empty or already in use.";
        }
    }

    private void clearLayout() {
        PianoClient.CONFIG
                .clearCurrentLayout();

        message =
                "Cleared all assignments from "
                        + PianoClient.CONFIG
                        .currentLayoutName();
    }

    private void deleteLayout() {
        String deleted =
                PianoClient.CONFIG
                        .currentLayoutName();

        if (PianoClient.CONFIG
                .deleteCurrentLayout()) {

            message =
                    "Deleted layout: "
                            + deleted;

            rebuildWidgets();

        } else {
            message =
                    "You must keep at least one layout.";
        }
    }

    private void syncName() {
        if (nameBox != null) {
            nameBox.setValue(
                    PianoClient.CONFIG
                            .currentLayoutName()
            );
        }
    }

    private void refreshLayoutButtons() {
        String selected =
                PianoClient.CONFIG
                        .currentLayoutName();

        for (
                Map.Entry<String, Button> entry
                        : layoutButtons.entrySet()
        ) {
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

    private String layoutLabel(
            String name
    ) {
        return name.equals(
                PianoClient.CONFIG
                        .currentLayoutName()
        )
                ? "[ " + name + " ]"
                : name;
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

        int center =
                width / 2;

        int panelWidth =
                Math.min(
                        600,
                        width - 40
                );

        int left =
                center - panelWidth / 2;

        graphics.drawCenteredString(
                font,
                "Piano Layouts",
                center,
                15,
                0xFFFFFF
        );

        graphics.drawCenteredString(
                font,
                message,
                center,
                assignmentsTop - 32,
                0xDDDDDD
        );

        NoteBlockLayout layout =
                PianoClient.CONFIG
                        .currentLayout();

        if (layout != null) {
            graphics.drawString(
                    font,
                    "Assigned note blocks",
                    left,
                    assignmentsTop - 12,
                    0xAAAAAA,
                    false
            );

            drawAssignments(
                    graphics,
                    layout,
                    left,
                    assignmentsTop,
                    panelWidth
            );
        }

        super.render(
                graphics,
                mouseX,
                mouseY,
                delta
        );
    }

    private void drawAssignments(
            GuiGraphics graphics,
            NoteBlockLayout layout,
            int left,
            int top,
            int panelWidth
    ) {
        List<Map.Entry<String, NoteBlockData>> entries =
                new ArrayList<>(
                        layout.noteBlocks
                                .entrySet()
                );

        entries.sort(
                Comparator
                        .comparingInt(
                                (
                                        Map.Entry<String, NoteBlockData> entry
                                ) ->
                                        SongNote.noteFromKey(
                                                entry.getKey()
                                        )
                        )
                        .thenComparing(
                                entry ->
                                        SongNote.instrumentFromKey(
                                                entry.getKey()
                                        )
                        )
        );

        int maxRows =
                Math.max(
                        1,
                        (height - top - 50) / 13
                );

        int visible =
                Math.min(
                        entries.size(),
                        maxRows * 2
                );

        int columnWidth =
                panelWidth / 2;

        for (
                int i = 0;
                i < visible;
                i++
        ) {
            Map.Entry<String, NoteBlockData> entry =
                    entries.get(i);

            int column =
                    i / maxRows;

            int row =
                    i % maxRows;

            int x =
                    left
                            + column
                            * columnWidth;

            int y =
                    top
                            + row
                            * 13;

            NoteBlockData data =
                    entry.getValue();

            String token =
                    SongNote.tokenFromKey(
                            entry.getKey()
                    );

            String instrument =
                    prettyInstrument(
                            data.instrument
                    );

            String text =
                    token
                            + "  "
                            + instrument
                            + "  ["
                            + data.x
                            + ", "
                            + data.y
                            + ", "
                            + data.z
                            + "]";

            graphics.drawString(
                    font,
                    text,
                    x,
                    y,
                    0x55FF55,
                    false
            );
        }

        if (visible < entries.size()) {
            graphics.drawString(
                    font,
                    "+ "
                            + (entries.size() - visible)
                            + " more",
                    left,
                    top + maxRows * 13,
                    0x888888,
                    false
            );
        }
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

        int number =
                2;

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

    private static String prettyInstrument(
            String instrument
    ) {
        if (instrument == null
                || instrument.isBlank()) {
            return "harp";
        }

        return instrument.replace(
                '_',
                ' '
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
