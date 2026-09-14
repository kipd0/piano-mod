package dev.kipd0.piano.config;

public class NoteBlockData {
    public int x;
    public int y;
    public int z;
    public String instrument;

    public NoteBlockData() {
    }

    public NoteBlockData(int x, int y, int z, String instrument) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.instrument = instrument;
    }

    public boolean samePosition(NoteBlockData other) {
        return other != null && x == other.x && y == other.y && z == other.z;
    }
}
