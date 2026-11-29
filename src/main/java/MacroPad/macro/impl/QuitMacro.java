package MacroPad.macro.impl;

public class QuitMacro implements Macro {
    @Override
    public void execute() {
        System.exit(0);
    }
}
