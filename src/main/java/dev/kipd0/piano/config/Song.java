package dev.kipd0.piano.config;

import java.util.ArrayList;
import java.util.List;

public class Song {
    public String name;
    public String layout;
    public List<SongNote> notes = new ArrayList<>();

    public Song() {
    }

    public Song(String name, String layout) {
        this.name = name;
        this.layout = layout;
    }
}
