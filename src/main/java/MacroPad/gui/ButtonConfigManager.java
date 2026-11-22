
package MacroPad.gui;

public class ButtonConfigManager {

    private final String[][][] buttonNames = new String[8][8][8];
    private final String[][][] buttonMacroTypes = new String[8][8][8];
    private final boolean[][][] allowOverlapSettings = new boolean[8][8][8];


    // Counter
    private final double[][][] counterXPositions = new double[8][8][8];
    private final double[][][] counterYPositions = new double[8][8][8];

    private final int[][][] counterIncreasePage = new int[8][8][8];
    private final int[][][] counterIncreaseRow = new int[8][8][8];
    private final int[][][] counterIncreaseCol = new int[8][8][8];

    private final int[][][] counterDecreasePage = new int[8][8][8];
    private final int[][][] counterDecreaseRow = new int[8][8][8];
    private final int[][][] counterDecreaseCol = new int[8][8][8];

    private final int[][][] counterResetPage = new int[8][8][8];
    private final int[][][] counterResetRow = new int[8][8][8];
   private final int[][][] counterResetCol = new int[8][8][8];

    private int selectedPage = -1;
    private int selectedRow = -1;
    private int selectedCol = -1;

    public ButtonConfigManager() {
        for (int page = 0; page < 8; page++) {
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    counterXPositions[page][row][col] = 100;
                    counterYPositions[page][row][col] = 100;

                    counterIncreasePage[page][row][col] = -1;
                    counterIncreaseRow[page][row][col] = -1;
                    counterIncreaseCol[page][row][col] = -1;

                    counterDecreasePage[page][row][col] = -1;
                    counterDecreaseRow[page][row][col] = -1;
                    counterDecreaseCol[page][row][col] = -1;
                    counterResetPage[page][row][col] = -1;
                    counterResetRow[page][row][col] = -1;
                    counterResetCol[page][row][col] = -1;

                }
            }
        }
    }

    public void selectButton(int page, int row, int col) {
        selectedPage = page;
        selectedRow = row;
        selectedCol = col;
    }

    public boolean hasSelection() {
        return selectedPage != -1 && selectedRow != -1 && selectedCol != -1;
    }

    public String getSelectedName() {
        if (!hasSelection()) {
            return "";
        }

        String name = buttonNames[selectedPage][selectedRow][selectedCol];
        return name == null ? "" : name;
    }

    public void saveSelectedName(String name) {
        if (hasSelection()) {
            buttonNames[selectedPage][selectedRow][selectedCol] = name;
        }
    }

    public String getSelectedMacroType() {
        if (!hasSelection()) {
            return "None";
        }

        String type = buttonMacroTypes[selectedPage][selectedRow][selectedCol];
        return type == null ? "None" : type;
    }

    public void saveSelectedMacroType(String type) {
        if (hasSelection()) {
            buttonMacroTypes[selectedPage][selectedRow][selectedCol] = type;
        }
    }

    public boolean getSelectedAllowOverlap() {
        if (!hasSelection()) {
            return false;
        }

        return allowOverlapSettings[selectedPage][selectedRow][selectedCol];
    }

    public void saveSelectedAllowOverlap(boolean allowOverlap) {
        if (hasSelection()) {
            allowOverlapSettings[selectedPage][selectedRow][selectedCol] = allowOverlap;
        }
    }

    // Counter-Position

    public double getSelectedCounterX() {
        if (!hasSelection()) return 100;

        return counterXPositions[selectedPage][selectedRow][selectedCol];
    }

    public double getSelectedCounterY() {
        if (!hasSelection()) return 100;

        return counterYPositions[selectedPage][selectedRow][selectedCol];
    }

    public void saveSelectedCounterPosition(double x, double y) {
        if (hasSelection()) {
            counterXPositions[selectedPage][selectedRow][selectedCol] = x;
            counterYPositions[selectedPage][selectedRow][selectedCol] = y;
        }
    }

    public int getSelectedPage() {
        return selectedPage;
    }

    public int getSelectedRow() {
        return selectedRow;
    }

    public int getSelectedCol() {
        return selectedCol;
    }

    // --- Counter Increase ---
    public int getSelectedCounterIncreasePage() {
        return hasSelection() ? counterIncreasePage[selectedPage][selectedRow][selectedCol] : -1;
    }
    public int getSelectedCounterIncreaseRow() {
        return hasSelection() ? counterIncreaseRow[selectedPage][selectedRow][selectedCol] : -1;
    }
    public int getSelectedCounterIncreaseCol() {
        return hasSelection() ? counterIncreaseCol[selectedPage][selectedRow][selectedCol] : -1;
    }
    public void saveSelectedCounterIncrease(int page, int row, int col) {
        if (hasSelection()) {
            counterIncreasePage[selectedPage][selectedRow][selectedCol] = page;
            counterIncreaseRow[selectedPage][selectedRow][selectedCol] = row;
            counterIncreaseCol[selectedPage][selectedRow][selectedCol] = col;
        }
    }

    // --- Counter Decrease ---
    public int getSelectedCounterDecreasePage() {
        return hasSelection() ? counterDecreasePage[selectedPage][selectedRow][selectedCol] : -1;
    }
    public int getSelectedCounterDecreaseRow() {
        return hasSelection() ? counterDecreaseRow[selectedPage][selectedRow][selectedCol] : -1;
    }
    public int getSelectedCounterDecreaseCol() {
        return hasSelection() ? counterDecreaseCol[selectedPage][selectedRow][selectedCol] : -1;
    }
    public void saveSelectedCounterDecrease(int page, int row, int col) {
        if (hasSelection()) {
            counterDecreasePage[selectedPage][selectedRow][selectedCol] = page;
            counterDecreaseRow[selectedPage][selectedRow][selectedCol] = row;
            counterDecreaseCol[selectedPage][selectedRow][selectedCol] = col;
        }
    }

    // --- Counter Reset ---
    public int getSelectedCounterResetPage() {
        return hasSelection() ? counterResetPage[selectedPage][selectedRow][selectedCol] : -1;
    }
    public int getSelectedCounterResetRow() {
        return hasSelection() ? counterResetRow[selectedPage][selectedRow][selectedCol] : -1;
    }
    public int getSelectedCounterResetCol() {
        return hasSelection() ? counterResetCol[selectedPage][selectedRow][selectedCol] : -1;
    }
    public void saveSelectedCounterReset(int page, int row, int col) {
        if (hasSelection()) {
            counterResetPage[selectedPage][selectedRow][selectedCol] = page;
            counterResetRow[selectedPage][selectedRow][selectedCol] = row;
            counterResetCol[selectedPage][selectedRow][selectedCol] = col;
        }
    }


}
