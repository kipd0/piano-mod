package dev.kipd0.piano.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PianoConfig {
    private static final Gson GSON =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

    private static final String DEFAULT_LAYOUT =
            "Default";

    private static final String DEFAULT_SONG =
            "My Song";

    private Map<Integer, NoteBlockData> noteBlocks =
            new HashMap<>();

    private Map<String, NoteBlockLayout> layouts =
            new HashMap<>();

    private String currentLayout =
            DEFAULT_LAYOUT;

    private Map<String, Song> songs =
            new HashMap<>();

    private String currentSong =
            DEFAULT_SONG;

    public static PianoConfig load() {
        Path path =
                configPath();

        PianoConfig config =
                null;

        if (Files.exists(path)) {
            try {
                config =
                        GSON.fromJson(
                                Files.readString(path),
                                PianoConfig.class
                        );
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }

        if (config == null) {
            config =
                    new PianoConfig();
        }

        config.repair();
        config.save();

        return config;
    }

    public void save() {
        try {
            Path path =
                    configPath();

            Files.createDirectories(
                    path.getParent()
            );

            Files.writeString(
                    path,
                    GSON.toJson(this)
            );

        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public String currentLayoutName() {
        return currentLayout;
    }

    public String currentSongName() {
        return currentSong;
    }

    public NoteBlockLayout currentLayout() {
        return layouts.get(currentLayout);
    }

    public Song currentSong() {
        return songs.get(currentSong);
    }

    public NoteBlockLayout currentSongLayout() {
        Song song =
                currentSong();

        if (song == null) {
            return currentLayout();
        }

        NoteBlockLayout layout =
                layouts.get(song.layout);

        return layout != null
                ? layout
                : currentLayout();
    }

    public List<String> layoutNames() {
        return sortedNames(layouts);
    }

    public List<String> songNames() {
        return sortedNames(songs);
    }

    public boolean selectLayout(
            String name
    ) {
        if (name == null
                || !layouts.containsKey(name)) {
            return false;
        }

        currentLayout =
                name;

        save();

        return true;
    }

    public boolean createLayout(
            String requestedName
    ) {
        String name =
                cleanName(requestedName);

        if (name == null
                || layouts.containsKey(name)) {
            return false;
        }

        layouts.put(
                name,
                new NoteBlockLayout(name)
        );

        currentLayout =
                name;

        save();

        return true;
    }

    public boolean renameCurrentLayout(
            String requestedName
    ) {
        String newName =
                cleanName(requestedName);

        if (newName == null) {
            return false;
        }

        if (newName.equals(currentLayout)) {
            return true;
        }

        if (layouts.containsKey(newName)) {
            return false;
        }

        String oldName =
                currentLayout;

        NoteBlockLayout layout =
                layouts.remove(oldName);

        if (layout == null) {
            return false;
        }

        layout.name =
                newName;

        layouts.put(
                newName,
                layout
        );

        currentLayout =
                newName;

        for (Song song : songs.values()) {
            if (oldName.equals(song.layout)) {
                song.layout =
                        newName;
            }
        }

        save();

        return true;
    }

    public boolean deleteCurrentLayout() {
        if (layouts.size() <= 1) {
            return false;
        }

        String deleted =
                currentLayout;

        layouts.remove(deleted);

        currentLayout =
                layoutNames().get(0);

        for (Song song : songs.values()) {
            if (deleted.equals(song.layout)) {
                song.layout =
                        currentLayout;
            }
        }

        save();

        return true;
    }

    public void clearCurrentLayout() {
        NoteBlockLayout layout =
                currentLayout();

        if (layout != null) {
            layout.noteBlocks.clear();
            save();
        }
    }

    public NoteBlockData assignNote(
            int note,
            NoteBlockData data
    ) {
        NoteBlockLayout layout =
                currentLayout();

        if (layout == null
                || note < 0
                || note > 24
                || data == null) {
            return null;
        }

        data.instrument =
                SongNote.normalizeInstrument(
                        data.instrument
                );

        String key =
                SongNote.key(
                        note,
                        data.instrument
                );

        layout.noteBlocks
                .entrySet()
                .removeIf(entry ->
                        !entry.getKey().equals(key)
                                && entry.getValue() != null
                                && entry.getValue()
                                .samePosition(data)
                );

        NoteBlockData previous =
                layout.noteBlocks.put(
                        key,
                        data
                );

        save();

        return previous;
    }

    public NoteBlockData noteForCurrentLayout(
            int note,
            String instrument
    ) {
        NoteBlockLayout layout =
                currentLayout();

        if (layout == null) {
            return null;
        }

        return layout.noteBlocks.get(
                SongNote.key(
                        note,
                        instrument
                )
        );
    }

    public NoteBlockData noteForCurrentSong(
            SongNote note
    ) {
        if (note == null) {
            return null;
        }

        return noteForCurrentSong(
                note.noteBlock,
                note.instrument
        );
    }

    public NoteBlockData noteForCurrentSong(
            int note,
            String instrument
    ) {
        NoteBlockLayout layout =
                currentSongLayout();

        if (layout == null) {
            return null;
        }

        return layout.noteBlocks.get(
                SongNote.key(
                        note,
                        instrument
                )
        );
    }

    public void selectSong(
            String name
    ) {
        Song song =
                songs.get(name);

        if (song == null) {
            return;
        }

        currentSong =
                name;

        activateCurrentSongLayout();

        save();
    }

    public boolean createSong(
            String requestedName
    ) {
        String name =
                cleanName(requestedName);

        if (name == null
                || songs.containsKey(name)) {
            return false;
        }

        Song song =
                new Song(
                        name,
                        currentLayout
                );

        songs.put(
                name,
                song
        );

        currentSong =
                name;

        save();

        return true;
    }

    public boolean renameCurrentSong(
            String requestedName
    ) {
        String newName =
                cleanName(requestedName);

        if (newName == null) {
            return false;
        }

        if (newName.equals(currentSong)) {
            return true;
        }

        if (songs.containsKey(newName)) {
            return false;
        }

        Song song =
                songs.remove(currentSong);

        if (song == null) {
            return false;
        }

        song.name =
                newName;

        songs.put(
                newName,
                song
        );

        currentSong =
                newName;

        save();

        return true;
    }

    public boolean deleteCurrentSong() {
        if (songs.size() == 1) {
            Song replacement =
                    new Song(
                            DEFAULT_SONG,
                            currentLayout
                    );

            songs.clear();

            songs.put(
                    DEFAULT_SONG,
                    replacement
            );

            currentSong =
                    DEFAULT_SONG;

            save();

            return true;
        }

        songs.remove(currentSong);

        currentSong =
                songNames().get(0);

        activateCurrentSongLayout();

        save();

        return true;
    }

    public void replaceCurrentSongNotes(
            List<SongNote> notes
    ) {
        Song song =
                currentSong();

        if (song == null) {
            return;
        }

        song.notes.clear();

        for (SongNote note : notes) {
            if (note == null) {
                continue;
            }

            song.notes.add(
                    new SongNote(
                            note.noteBlock,
                            note.instrument
                    )
            );
        }

        save();
    }

    public boolean setCurrentSongLayout(
            String layoutName
    ) {
        Song song =
                currentSong();

        if (song == null
                || layoutName == null
                || !layouts.containsKey(layoutName)) {
            return false;
        }

        song.layout =
                layoutName;

        currentLayout =
                layoutName;

        save();

        return true;
    }

    public void activateCurrentSongLayout() {
        Song song =
                currentSong();

        if (song != null
                && song.layout != null
                && layouts.containsKey(song.layout)) {
            currentLayout =
                    song.layout;
        }
    }

    private void repair() {
        if (noteBlocks == null) {
            noteBlocks =
                    new HashMap<>();
        }

        if (layouts == null) {
            layouts =
                    new HashMap<>();
        }

        if (songs == null) {
            songs =
                    new HashMap<>();
        }

        if (layouts.isEmpty()) {
            NoteBlockLayout layout =
                    new NoteBlockLayout(
                            DEFAULT_LAYOUT
                    );

            for (
                    Map.Entry<Integer, NoteBlockData> entry
                            : noteBlocks.entrySet()
            ) {
                int note =
                        entry.getKey();

                NoteBlockData data =
                        entry.getValue();

                if (data == null
                        || note < 0
                        || note > 24) {
                    continue;
                }

                data.instrument =
                        SongNote.normalizeInstrument(
                                data.instrument
                        );

                layout.noteBlocks.put(
                        SongNote.key(
                                note,
                                data.instrument
                        ),
                        data
                );
            }

            layouts.put(
                    DEFAULT_LAYOUT,
                    layout
            );
        }

        noteBlocks.clear();

        for (
                Map.Entry<String, NoteBlockLayout> entry
                        : new ArrayList<>(
                        layouts.entrySet()
                )
        ) {
            NoteBlockLayout layout =
                    entry.getValue();

            if (layout == null) {
                layout =
                        new NoteBlockLayout(
                                entry.getKey()
                        );

                entry.setValue(layout);
            }

            if (layout.name == null
                    || layout.name.isBlank()) {
                layout.name =
                        entry.getKey();
            }

            if (layout.noteBlocks == null) {
                layout.noteBlocks =
                        new HashMap<>();
            }

            Map<String, NoteBlockData> repairedNotes =
                    new HashMap<>();

            for (
                    Map.Entry<String, NoteBlockData> noteEntry
                            : layout.noteBlocks.entrySet()
            ) {
                NoteBlockData data =
                        noteEntry.getValue();

                if (data == null) {
                    continue;
                }

                int note =
                        SongNote.noteFromKey(
                                noteEntry.getKey()
                        );

                if (note < 0
                        || note > 24) {
                    continue;
                }

                String keyInstrument =
                        SongNote.instrumentFromKey(
                                noteEntry.getKey()
                        );

                String instrument =
                        data.instrument == null
                                || data.instrument.isBlank()
                                ? keyInstrument
                                : data.instrument;

                data.instrument =
                        SongNote.normalizeInstrument(
                                instrument
                        );

                repairedNotes.put(
                        SongNote.key(
                                note,
                                data.instrument
                        ),
                        data
                );
            }

            layout.noteBlocks =
                    repairedNotes;
        }

        if (currentLayout == null
                || !layouts.containsKey(currentLayout)) {
            currentLayout =
                    layoutNames().get(0);
        }

        if (songs.isEmpty()) {
            songs.put(
                    DEFAULT_SONG,
                    new Song(
                            DEFAULT_SONG,
                            currentLayout
                    )
            );
        }

        for (
                Map.Entry<String, Song> entry
                        : new ArrayList<>(
                        songs.entrySet()
                )
        ) {
            Song song =
                    entry.getValue();

            if (song == null) {
                song =
                        new Song(
                                entry.getKey(),
                                currentLayout
                        );

                entry.setValue(song);
            }

            if (song.name == null
                    || song.name.isBlank()) {
                song.name =
                        entry.getKey();
            }

            if (song.notes == null) {
                song.notes =
                        new ArrayList<>();
            }

            song.notes.removeIf(
                    note ->
                            note == null
                                    || note.noteBlock < 0
                                    || note.noteBlock > 24
            );

            for (SongNote note : song.notes) {
                note.instrument =
                        SongNote.normalizeInstrument(
                                note.instrument
                        );
            }

            if (song.layout == null
                    || !layouts.containsKey(song.layout)) {
                song.layout =
                        currentLayout;
            }
        }

        if (currentSong == null
                || !songs.containsKey(currentSong)) {
            currentSong =
                    songNames().get(0);
        }

        activateCurrentSongLayout();
    }

    private static Path configPath() {
        return FabricLoader
                .getInstance()
                .getConfigDir()
                .resolve("piano.json");
    }

    private static String cleanName(
            String value
    ) {
        if (value == null) {
            return null;
        }

        String cleaned =
                value.trim();

        return cleaned.isEmpty()
                ? null
                : cleaned;
    }

    private static <T> List<String> sortedNames(
            Map<String, T> map
    ) {
        List<String> names =
                new ArrayList<>(
                        map.keySet()
                );

        names.sort(
                Comparator.comparing(
                        String::toLowerCase
                )
        );

        return names;
    }
}
