package MacroPad.gui;

import java.awt.*;

public class ButtonConfig {
    /**
     * Alle Einstellungen EINES Buttons.
     */

    public record ButtonRef(int page, int row, int col) {
        public static final ButtonRef NONE = new ButtonRef(-1, -1, -1);

        private static final int GRID_SIZE = 8;

        public boolean isValid() {
            return inRange(page) && inRange(row) && inRange(col);
        }

        private static boolean inRange(int value){
            return value >= 0 && value <= GRID_SIZE;
        }
    }

    public String name = "";
    public String macroType = "None";

    // Audio
    public boolean allowOverlap = false;

    // Counter
    public double counterPosX = 100;
    public double counterPosY = 100;
    public ButtonRef counterIncreasePos = ButtonRef.NONE;
    public ButtonRef counterDecreasePos = ButtonRef.NONE;
    public ButtonRef counterResetPos = ButtonRef.NONE;

    // Gif
    public double gifPosX = 100;
    public double gifPosY = 100;
}
