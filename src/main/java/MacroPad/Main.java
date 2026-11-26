package MacroPad;

import MacroPad.gui.MacroPadApp;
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

        macroManager.setMacro(0, 7, 0, new AudioMacro("techno-kick.wav", true));
        macroManager.setMacro(0, 4, 0, new AudioMacro("hard-snare.wav", true));
        macroManager.setMacro(0, 7, 1, new AudioMacro("techno-kick-coarse.wav", true));
        macroManager.setMacro(0, 0, 1, new GifMacro("explosion.gif", 100, 100));

        MacroPadApp.setDependencies(macroManager, pageManager, counterManager);

        Thread midiThread = new Thread(() -> DeviceManager.start(macroManager, pageManager), "Launchpad-MIDI");

        midiThread.setDaemon(true);
        midiThread.start();

        Application.launch(MacroPadApp.class, args);
    }
}
