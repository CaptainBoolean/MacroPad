package MacroPad.gui;

import MacroPad.gui.ButtonConfig.ButtonRef;

public class ButtonConfigManager {

    private static final int SIZE = 8;

    private final ButtonConfig[][][] configs = new ButtonConfig[SIZE][SIZE][SIZE];

    private int selectedPage = -1;
    private int selectedRow = -1;
    private int selectedCol = -1;

    public ButtonConfigManager() {
        for (int page = 0; page < SIZE; page++) {
            for (int row = 0; row < SIZE; row++) {
                for (int col = 0; col < SIZE; col++) {
                    configs[page][row][col] = new ButtonConfig();
                }
            }
        }
    }

    // Select

    public void selectButton(int page, int row, int col) {
        selectedPage = page;
        selectedRow = row;
        selectedCol = col;
    }

    public boolean hasSelection() {
        return selectedPage != -1 && selectedRow != -1 && selectedCol != -1;
    }

    public int getSelectedPage() { return selectedPage; }
    public int getSelectedRow()  { return selectedRow; }
    public int getSelectedCol()  { return selectedCol; }

    public ButtonConfig getSelected() {
        return hasSelection()
                ? configs[selectedPage][selectedRow][selectedCol]
                : new ButtonConfig();
    }

    // Getter/Setter

    public String getSelectedName() { return getSelected().name; }

    public void saveSelectedName(String name) {
        if (hasSelection()) getSelected().name = name;
    }

    public String getSelectedMacroType() { return getSelected().macroType; }

    public void saveSelectedMacroType(String type) {
        if (hasSelection()) getSelected().macroType = type;
    }

    public boolean getSelectedAllowOverlap() { return getSelected().allowOverlap; }

    public void saveSelectedAllowOverlap(boolean allowOverlap) {
        if (hasSelection()) getSelected().allowOverlap = allowOverlap;
    }

    public double getSelectedCounterX() { return getSelected().counterPosX; }
    public double getSelectedCounterY() { return getSelected().counterPosY; }

    public void saveSelectedCounterPosition(double x, double y) {
        if (hasSelection()) {
            getSelected().counterPosX = x;
            getSelected().counterPosY = y;
        }
    }

    public double getSelectedGifX() { return getSelected().gifPosX; }
    public double getSelectedGifY() { return getSelected().gifPosY; }

    public void saveSelectedGifPosition(double x, double y) {
        if (hasSelection()) {
            getSelected().gifPosX = x;
            getSelected().gifPosY = y;
        }
    }

    // Counter-Buttons (Increase / Decrease / Reset)

    public ButtonRef getSelectedCounterIncrease() { return getSelected().counterIncreasePos; }
    public ButtonRef getSelectedCounterDecrease() { return getSelected().counterDecreasePos; }
    public ButtonRef getSelectedCounterReset()    { return getSelected().counterResetPos; }

    public void saveSelectedCounterIncrease(int page, int row, int col) {
        if (hasSelection()) getSelected().counterIncreasePos = new ButtonRef(page, row, col);
    }

    public void saveSelectedCounterDecrease(int page, int row, int col) {
        if (hasSelection()) getSelected().counterDecreasePos = new ButtonRef(page, row, col);
    }

    public void saveSelectedCounterReset(int page, int row, int col) {
        if (hasSelection()) getSelected().counterResetPos = new ButtonRef(page, row, col);
    }
}
