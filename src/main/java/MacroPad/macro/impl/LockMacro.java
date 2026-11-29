package MacroPad.macro.impl;

public class LockMacro implements Macro {

    @Override
    public void execute() {
        try {
            new ProcessBuilder("rundll32.exe", "user32.dll,LockWorkStation").start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
