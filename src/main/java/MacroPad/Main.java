package MacroPad;

import MacroPad.gui.MacroPadApp;
import MacroPad.macro.MacroFactory;
import MacroPad.macro.MacroManager;
import MacroPad.macro.Overlay.CounterManager;
import MacroPad.macro.Overlay.CounterOverlay;
import MacroPad.macro.impl.AudioMacro;
import MacroPad.macro.impl.GifMacro;
import MacroPad.midi.DeviceManager;
import MacroPad.midi.PageManager;
import javafx.application.Application;

public class Main {

    public static void main(String[] args) {

        MacroManager macroManager = new MacroManager();
        PageManager pageManager = new PageManager();
        CounterManager counterManager = new CounterManager();
        MacroFactory macroFactory = new MacroFactory(counterManager);

        MacroPadApp.setDependencies(macroManager, macroFactory, pageManager, counterManager);

        Thread midiThread = new Thread(() -> DeviceManager.start(macroManager, pageManager), "Launchpad-MIDI");

        midiThread.setDaemon(true);
        midiThread.start();

        Application.launch(MacroPadApp.class, args);
    }
}
