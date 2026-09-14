package dev.kipd0.piano.config;

import java.util.Locale;

public class SongNote {
    public static final String DEFAULT_INSTRUMENT = "harp";

    public int noteBlock;
    public String instrument = DEFAULT_INSTRUMENT;

    public SongNote() {
    }

    public SongNote(int noteBlock) {
        this(noteBlock, DEFAULT_INSTRUMENT);
    }

    public SongNote(int noteBlock, String instrument) {
        this.noteBlock = noteBlock;
        this.instrument = normalizeInstrument(instrument);
    }

    public boolean sameNote(SongNote other) {
        return other != null
                && noteBlock == other.noteBlock
                && normalizeInstrument(instrument)
                .equals(normalizeInstrument(other.instrument));
    }

    public String key() {
        return key(noteBlock, instrument);
    }

    public String token() {
        return token(noteBlock, instrument);
    }

    public static String key(int note, String instrument) {
        return note + "|" + normalizeInstrument(instrument);
    }

    public static int noteFromKey(String key) {
        if (key == null) {
            return -1;
        }

        int separator = key.indexOf('|');
        String number = separator >= 0
                ? key.substring(0, separator)
                : key;

        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    public static String instrumentFromKey(String key) {
        if (key == null) {
            return DEFAULT_INSTRUMENT;
        }

        int separator = key.indexOf('|');

        if (separator < 0 || separator + 1 >= key.length()) {
            return DEFAULT_INSTRUMENT;
        }

        return normalizeInstrument(
                key.substring(separator + 1)
        );
    }

    public static String tokenFromKey(String key) {
        return token(
                noteFromKey(key),
                instrumentFromKey(key)
        );
    }

    public static String token(int note, String instrument) {
        String normalized =
                normalizeInstrument(instrument);

        if (DEFAULT_INSTRUMENT.equals(normalized)) {
            return Integer.toString(note);
        }

        String code =
                codeForInstrument(normalized);

        return code == null
                ? Integer.toString(note)
                : note + code;
    }

    public static SongNote parseToken(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException(
                    "Empty note"
            );
        }

        String value =
                raw.replaceAll("\\s+", "")
                        .toUpperCase(Locale.ROOT);

        if (value.isEmpty()) {
            throw new IllegalArgumentException(
                    "Empty note"
            );
        }

        int numberEnd = 0;

        while (numberEnd < value.length()
                && Character.isDigit(
                value.charAt(numberEnd)
        )) {
            numberEnd++;
        }

        if (numberEnd == 0) {
            throw new IllegalArgumentException(
                    "Invalid note: " + raw.trim()
            );
        }

        int note;

        try {
            note =
                    Integer.parseInt(
                            value.substring(0, numberEnd)
                    );
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid note: " + raw.trim()
            );
        }

        if (note < 0 || note > 24) {
            throw new IllegalArgumentException(
                    "Note must be 0-24: " + raw.trim()
            );
        }

        String code =
                value.substring(numberEnd);

        if (code.isEmpty()) {
            return new SongNote(
                    note,
                    DEFAULT_INSTRUMENT
            );
        }

        if (code.length() != 2) {
            throw new IllegalArgumentException(
                    "Use a 2-letter instrument code: "
                            + raw.trim()
            );
        }

        String instrument =
                instrumentForCode(code);

        if (instrument == null) {
            throw new IllegalArgumentException(
                    "Unknown instrument code: " + code
            );
        }

        return new SongNote(
                note,
                instrument
        );
    }

    public static String normalizeInstrument(
            String instrument
    ) {
        if (instrument == null || instrument.isBlank()) {
            return DEFAULT_INSTRUMENT;
        }

        return instrument
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    public static String codeForInstrument(
            String instrument
    ) {
        return switch (normalizeInstrument(instrument)) {
            case "harp" -> "HA";
            case "basedrum" -> "BD";
            case "snare" -> "SN";
            case "hat" -> "HT";
            case "bass" -> "BS";
            case "flute" -> "FL";
            case "bell" -> "BE";
            case "guitar" -> "GU";
            case "chime" -> "CH";
            case "xylophone" -> "XY";
            case "iron_xylophone" -> "IX";
            case "cow_bell" -> "CB";
            case "didgeridoo" -> "DI";
            case "bit" -> "BT";
            case "banjo" -> "BJ";
            case "pling" -> "PL";

            case "zombie" -> "ZO";
            case "skeleton" -> "SK";
            case "creeper" -> "CR";
            case "dragon" -> "DR";
            case "wither_skeleton" -> "WS";
            case "piglin" -> "PI";
            case "custom_head" -> "CU";

            default -> null;
        };
    }

    public static String instrumentForCode(
            String code
    ) {
        if (code == null) {
            return null;
        }

        return switch (
                code.trim()
                        .toUpperCase(Locale.ROOT)
        ) {
            case "HA" -> "harp";
            case "BD" -> "basedrum";
            case "SN" -> "snare";
            case "HT" -> "hat";
            case "BS" -> "bass";
            case "FL" -> "flute";
            case "BE" -> "bell";
            case "GU" -> "guitar";
            case "CH" -> "chime";
            case "XY" -> "xylophone";
            case "IX" -> "iron_xylophone";
            case "CB" -> "cow_bell";
            case "DI" -> "didgeridoo";
            case "BT" -> "bit";
            case "BJ" -> "banjo";
            case "PL" -> "pling";

            case "ZO" -> "zombie";
            case "SK" -> "skeleton";
            case "CR" -> "creeper";
            case "DR" -> "dragon";
            case "WS" -> "wither_skeleton";
            case "PI" -> "piglin";
            case "CU" -> "custom_head";

            default -> null;
        };
    }
}
