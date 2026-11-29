package MacroPad.macro.config;

public record ButtonRef(int page, int row, int col) {

    public static final ButtonRef NONE = new ButtonRef(-1, -1, -1);
    private static final int GRID_SIZE = 8;

    public boolean isValid() {
        return inRange(page) && inRange(row) && inRange(col);
    }

    private static boolean inRange(int value) {
        return value >= 0 && value < GRID_SIZE;
    }
}
