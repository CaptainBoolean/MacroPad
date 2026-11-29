package MacroPad.macro.config;

public record CounterConfig(String name, double posX, double posY, ButtonRef increaseButton, ButtonRef decreaseButton, ButtonRef resetButton) implements MacroConfig{

}
