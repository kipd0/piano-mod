package dev.kipd0.piano;

import dev.kipd0.piano.config.Song;

public class SongPlayer {
    private Song song;
    private int index;
    private boolean playing;

    public boolean play(Song song) {
        if (song == null || song.notes == null || song.notes.isEmpty()) {
            return false;
        }

        this.song = song;
        index = 0;
        playing = true;
        return true;
    }

    public void stop() {
        song = null;
        index = 0;
        playing = false;
    }

    public boolean isPlaying() {
        return playing;
    }

    public int currentNote() {
        if (!playing || song == null || index < 0 || index >= song.notes.size()) {
            return -1;
        }
        return song.notes.get(index).noteBlock;
    }

    public int nextNote() {
        if (!playing || song == null || index + 1 >= song.notes.size()) {
            return -1;
        }
        return song.notes.get(index + 1).noteBlock;
    }

    public int remainingRepeats() {
        int note = currentNote();
        if (note < 0 || song == null) {
            return 0;
        }

        int count = 1;
        for (int i = index + 1; i < song.notes.size(); i++) {
            if (song.notes.get(i).noteBlock != note) {
                break;
            }
            count++;
        }
        return count;
    }

    public void acceptNote(int note) {
        if (!playing || note != currentNote()) {
            return;
        }

        index++;
        if (song == null || index >= song.notes.size()) {
            stop();
        }
    }
}
