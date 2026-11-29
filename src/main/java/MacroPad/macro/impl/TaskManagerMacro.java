package MacroPad.macro.impl;

public class TaskManagerMacro implements Macro {

    @Override
    public void execute() {
        try {
            new ProcessBuilder("taskmgr.exe").start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
