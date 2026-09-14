package dev.kipd0.piano;

import dev.kipd0.piano.config.Song;
import dev.kipd0.piano.config.SongNote;

public class SongPlayer {
    private Song song;
    private int index;
    private boolean playing;

    public boolean play(Song song) {
        if (song == null
                || song.notes == null
                || song.notes.isEmpty()) {
            return false;
        }

        this.song =
                song;

        index =
                0;

        playing =
                true;

        return true;
    }

    public void stop() {
        song =
                null;

        index =
                0;

        playing =
                false;
    }

    public boolean isPlaying() {
        return playing;
    }

    public SongNote currentNote() {
        if (!playing
                || song == null
                || index < 0
                || index >= song.notes.size()) {
            return null;
        }

        return song.notes.get(index);
    }

    public SongNote nextNote() {
        if (!playing
                || song == null
                || index + 1 >= song.notes.size()) {
            return null;
        }

        return song.notes.get(
                index + 1
        );
    }

    public int remainingRepeats() {
        SongNote current =
                currentNote();

        if (current == null
                || song == null) {
            return 0;
        }

        int count =
                1;

        for (
                int i = index + 1;
                i < song.notes.size();
                i++
        ) {
            if (!current.sameNote(
                    song.notes.get(i)
            )) {
                break;
            }

            count++;
        }

        return count;
    }

    public void acceptCurrentNote() {
        if (!playing) {
            return;
        }

        index++;

        if (song == null
                || index >= song.notes.size()) {
            stop();
        }
    }
}
