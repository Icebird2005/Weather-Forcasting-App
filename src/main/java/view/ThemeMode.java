package view;

/**
 * How the window decides between its light and its dark look.
 */
enum ThemeMode {
    /** Follow the dark or light setting of the operating system. */
    SYSTEM("System"),
    /** Follow the clock: light by day, dark by night. */
    TIME("Day/Night"),
    /** Always light. */
    LIGHT("Light"),
    /** Always dark. */
    DARK("Dark");

    private final String label;

    ThemeMode(String label) {
        this.label = label;
    }

    String getLabel() {
        return this.label;
    }

    /**
     * The mode that the switch moves to when it is clicked.
     * @return the next mode, starting over after the last one
     */
    ThemeMode next() {
        final ThemeMode[] all = values();
        return all[(this.ordinal() + 1) % all.length];
    }
}
