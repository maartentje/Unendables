package be.maarten.unendables;

/** Row and scrollbar calculations shared by the controller menu and screen. */
public final class ModuleControllerViewport {
    public static final int COLUMNS = 9;
    public static final int VISIBLE_ROWS = 4;
    public static final int CAPACITY = 90;
    public static final int TRACK_HEIGHT = 72;

    private ModuleControllerViewport() {}

    public static int rows(int revealed) { return (Math.clamp(revealed, 1, CAPACITY) + COLUMNS - 1) / COLUMNS; }
    public static int maxScroll(int revealed) { return Math.max(0, rows(revealed) - VISIBLE_ROWS); }
    public static int clampRow(int row, int revealed) { return Math.clamp(row, 0, maxScroll(revealed)); }
    public static int firstSlot(int row, int revealed) { return clampRow(row, revealed) * COLUMNS; }
    public static int thumbHeight(int revealed) { return Math.min(TRACK_HEIGHT, Math.max(12, TRACK_HEIGHT * VISIBLE_ROWS / rows(revealed))); }
    public static int thumbOffset(int row, int revealed) {
        int max = maxScroll(revealed);
        return max == 0 ? 0 : (TRACK_HEIGHT - thumbHeight(revealed)) * clampRow(row, revealed) / max;
    }
}
