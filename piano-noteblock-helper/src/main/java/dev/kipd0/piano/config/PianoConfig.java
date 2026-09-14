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
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String DEFAULT_LAYOUT = "Default";
    private static final String DEFAULT_SONG = "My Song";

    // Kept for migration from the first version of the mod.
    private Map<Integer, NoteBlockData> noteBlocks = new HashMap<>();

    private Map<String, NoteBlockLayout> layouts = new HashMap<>();
    private String currentLayout = DEFAULT_LAYOUT;

    private Map<String, Song> songs = new HashMap<>();
    private String currentSong = DEFAULT_SONG;

    public static PianoConfig load() {
        Path path = configPath();
        PianoConfig config = null;

        if (Files.exists(path)) {
            try {
                config = GSON.fromJson(Files.readString(path), PianoConfig.class);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }

        if (config == null) {
            config = new PianoConfig();
        }

        config.repair();
        config.save();
        return config;
    }

    public void save() {
        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this));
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
        Song song = currentSong();
        if (song == null) {
            return currentLayout();
        }

        NoteBlockLayout layout = layouts.get(song.layout);
        return layout != null ? layout : currentLayout();
    }

    public List<String> layoutNames() {
        return sortedNames(layouts);
    }

    public List<String> songNames() {
        return sortedNames(songs);
    }

    public void cycleLayout(int direction) {
        List<String> names = layoutNames();
        if (names.isEmpty()) {
            return;
        }

        currentLayout = cycleName(names, currentLayout, direction);
        save();
    }

    public boolean createLayout(String requestedName) {
        String name = cleanName(requestedName);
        if (name == null || layouts.containsKey(name)) {
            return false;
        }

        layouts.put(name, new NoteBlockLayout(name));
        currentLayout = name;
        save();
        return true;
    }

    public boolean renameCurrentLayout(String requestedName) {
        String newName = cleanName(requestedName);
        if (newName == null) {
            return false;
        }

        if (newName.equals(currentLayout)) {
            return true;
        }

        if (layouts.containsKey(newName)) {
            return false;
        }

        String oldName = currentLayout;
        NoteBlockLayout layout = layouts.remove(oldName);
        if (layout == null) {
            return false;
        }

        layout.name = newName;
        layouts.put(newName, layout);
        currentLayout = newName;

        for (Song song : songs.values()) {
            if (oldName.equals(song.layout)) {
                song.layout = newName;
            }
        }

        save();
        return true;
    }

    public boolean deleteCurrentLayout() {
        if (layouts.size() <= 1) {
            return false;
        }

        String deleted = currentLayout;
        layouts.remove(deleted);
        currentLayout = layoutNames().get(0);

        for (Song song : songs.values()) {
            if (deleted.equals(song.layout)) {
                song.layout = currentLayout;
            }
        }

        save();
        return true;
    }

    public void clearCurrentLayout() {
        NoteBlockLayout layout = currentLayout();
        if (layout != null) {
            layout.noteBlocks.clear();
            save();
        }
    }

    public NoteBlockData assignNote(int note, NoteBlockData data) {
        NoteBlockLayout layout = currentLayout();
        if (layout == null || note < 0 || note > 24 || data == null) {
            return null;
        }

        layout.noteBlocks.entrySet().removeIf(entry ->
                entry.getKey() != note && entry.getValue() != null && entry.getValue().samePosition(data));

        NoteBlockData previous = layout.noteBlocks.put(note, data);
        save();
        return previous;
    }

    public NoteBlockData noteForCurrentLayout(int note) {
        NoteBlockLayout layout = currentLayout();
        return layout == null ? null : layout.noteBlocks.get(note);
    }

    public NoteBlockData noteForCurrentSong(int note) {
        NoteBlockLayout layout = currentSongLayout();
        return layout == null ? null : layout.noteBlocks.get(note);
    }

    public void cycleSong(int direction) {
        List<String> names = songNames();
        if (names.isEmpty()) {
            return;
        }

        selectSong(cycleName(names, currentSong, direction));
    }

    public void selectSong(String name) {
        Song song = songs.get(name);
        if (song == null) {
            return;
        }

        currentSong = name;
        if (song.layout != null && layouts.containsKey(song.layout)) {
            currentLayout = song.layout;
        }
        save();
    }

    public boolean createSong(String requestedName) {
        String name = cleanName(requestedName);
        if (name == null || songs.containsKey(name)) {
            return false;
        }

        Song song = new Song(name, currentLayout);
        songs.put(name, song);
        currentSong = name;
        save();
        return true;
    }

    public boolean renameCurrentSong(String requestedName) {
        String newName = cleanName(requestedName);
        if (newName == null) {
            return false;
        }

        if (newName.equals(currentSong)) {
            return true;
        }

        if (songs.containsKey(newName)) {
            return false;
        }

        Song song = songs.remove(currentSong);
        if (song == null) {
            return false;
        }

        song.name = newName;
        songs.put(newName, song);
        currentSong = newName;
        save();
        return true;
    }

    public boolean deleteCurrentSong() {
        if (songs.size() == 1) {
            Song replacement = new Song(DEFAULT_SONG, currentLayout);
            songs.clear();
            songs.put(DEFAULT_SONG, replacement);
            currentSong = DEFAULT_SONG;
            save();
            return true;
        }

        songs.remove(currentSong);
        currentSong = songNames().get(0);
        activateCurrentSongLayout();
        save();
        return true;
    }

    public void replaceCurrentSongNotes(List<Integer> notes) {
        Song song = currentSong();
        if (song == null) {
            return;
        }

        song.notes.clear();
        for (int note : notes) {
            song.notes.add(new SongNote(note));
        }
        save();
    }

    public void cycleCurrentSongLayout(int direction) {
        Song song = currentSong();
        List<String> names = layoutNames();
        if (song == null || names.isEmpty()) {
            return;
        }

        song.layout = cycleName(names, song.layout, direction);
        currentLayout = song.layout;
        save();
    }

    public void activateCurrentSongLayout() {
        Song song = currentSong();
        if (song != null && song.layout != null && layouts.containsKey(song.layout)) {
            currentLayout = song.layout;
        }
    }

    private void repair() {
        if (noteBlocks == null) {
            noteBlocks = new HashMap<>();
        }
        if (layouts == null) {
            layouts = new HashMap<>();
        }
        if (songs == null) {
            songs = new HashMap<>();
        }

        if (layouts.isEmpty()) {
            NoteBlockLayout layout = new NoteBlockLayout(DEFAULT_LAYOUT);
            layout.noteBlocks.putAll(noteBlocks);
            layouts.put(DEFAULT_LAYOUT, layout);
        }
        noteBlocks.clear();

        for (Map.Entry<String, NoteBlockLayout> entry : new ArrayList<>(layouts.entrySet())) {
            NoteBlockLayout layout = entry.getValue();
            if (layout == null) {
                layout = new NoteBlockLayout(entry.getKey());
                entry.setValue(layout);
            }
            if (layout.name == null || layout.name.isBlank()) {
                layout.name = entry.getKey();
            }
            if (layout.noteBlocks == null) {
                layout.noteBlocks = new HashMap<>();
            }
        }

        if (currentLayout == null || !layouts.containsKey(currentLayout)) {
            currentLayout = layoutNames().get(0);
        }

        if (songs.isEmpty()) {
            songs.put(DEFAULT_SONG, new Song(DEFAULT_SONG, currentLayout));
        }

        for (Map.Entry<String, Song> entry : new ArrayList<>(songs.entrySet())) {
            Song song = entry.getValue();
            if (song == null) {
                song = new Song(entry.getKey(), currentLayout);
                entry.setValue(song);
            }
            if (song.name == null || song.name.isBlank()) {
                song.name = entry.getKey();
            }
            if (song.notes == null) {
                song.notes = new ArrayList<>();
            }
            if (song.layout == null || !layouts.containsKey(song.layout)) {
                song.layout = currentLayout;
            }
        }

        if (currentSong == null || !songs.containsKey(currentSong)) {
            currentSong = songNames().get(0);
        }

        activateCurrentSongLayout();
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("piano.json");
    }

    private static String cleanName(String value) {
        if (value == null) {
            return null;
        }
        String cleaned = value.trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static <T> List<String> sortedNames(Map<String, T> map) {
        List<String> names = new ArrayList<>(map.keySet());
        names.sort(Comparator.comparing(String::toLowerCase));
        return names;
    }

    private static String cycleName(List<String> names, String current, int direction) {
        int index = names.indexOf(current);
        if (index < 0) {
            index = 0;
        }
        int next = Math.floorMod(index + direction, names.size());
        return names.get(next);
    }
}
