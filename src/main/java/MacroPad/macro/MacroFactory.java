package MacroPad.macro;

import MacroPad.macro.Overlay.CounterManager;
import MacroPad.macro.config.AudioConfig;
import MacroPad.macro.config.CounterConfig;
import MacroPad.macro.config.GifConfig;
import MacroPad.macro.config.MacroConfig;
import MacroPad.macro.impl.AudioMacro;
import MacroPad.macro.impl.CounterMacro;
import MacroPad.macro.impl.GifMacro;
import MacroPad.macro.impl.Macro;

public class MacroFactory {

    private final CounterManager counterManager;

    public MacroFactory(CounterManager counterManager) {
        this.counterManager = counterManager;
    }

    public Macro create(MacroConfig config) {

        return switch (config) {

            case AudioConfig audio -> new AudioMacro(audio.filePath(), audio.allowOverlap());

            case GifConfig gif -> new GifMacro(gif.path(), gif.posX(), gif.posY());

            case CounterConfig counter -> new CounterMacro(counterManager, counter.name(), CounterMacro.Action.TOGGLE);

            default -> throw new IllegalStateException("Unexpected value: " + config);
        };
    }
}
