package MacroPad.gui;

import MacroPad.macro.config.MacroConfig;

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
                    configs[page][row][col] = new ButtonConfig("", null);
                }
            }
        }
    }

    // Selection

    public void selectButton(int page, int row, int col) {
        selectedPage = page;
        selectedRow = row;
        selectedCol = col;
    }

    public boolean hasSelection() {
        return selectedPage != -1 && selectedRow != -1 && selectedCol != -1;
    }

    public int getSelectedPage() { return selectedPage; }
    public int getSelectedRow() { return selectedRow; }
    public int getSelectedCol() { return selectedCol; }

    // Configuration

    public void setConfig(int page, int row, int col, ButtonConfig config) {
        configs[page][row][col] = config;
    }

    public ButtonConfig get(int page, int row, int col){
        return configs[page][row][col];
    }

    public ButtonConfig getSelected() {
        if (!hasSelection()) {
            return null;
        }

        return configs[selectedPage][selectedRow][selectedCol];
    }

    public void saveSelected(ButtonConfig config) {
        if (!hasSelection()) {
            return;
        }

        configs[selectedPage][selectedRow][selectedCol] = config;
    }

    public String getSelectedName() {
        ButtonConfig config = getSelected();
        return config != null ? config.name() : "";
    }

    public MacroConfig getSelectedMacroConfig() {
        ButtonConfig config = getSelected();
        return config != null ? config.macroConfig() : null;
    }

    public int size() {
        return SIZE;
    }
}