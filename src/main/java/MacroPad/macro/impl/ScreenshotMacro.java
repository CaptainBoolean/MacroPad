package MacroPad.macro.impl;

public class ScreenshotMacro implements Macro {

    @Override
    public void execute() {
        try {
            new ProcessBuilder("explorer.exe", "ms-screenclip:").start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
