package MacroPad.gui;

import MacroPad.macro.MacroFactory;
import MacroPad.macro.MacroManager;
import MacroPad.macro.Overlay.CounterManager;
import MacroPad.macro.Overlay.CounterOverlay;
import MacroPad.macro.config.AudioConfig;
import MacroPad.macro.config.GifConfig;
import MacroPad.midi.PageManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.w3c.dom.css.Counter;

public class MacroPadApp extends Application {

    private static MacroManager macroManager;
    private static MacroFactory macroFactory;
    private static PageManager pageManager;
    private static CounterManager counterManager;

    public static void setDependencies(MacroManager macroManager,MacroFactory macroFactory, PageManager pageManager, CounterManager counterManager) {
        MacroPadApp.macroManager = macroManager;
        MacroPadApp.macroFactory = macroFactory;
        MacroPadApp.pageManager = pageManager;
        MacroPadApp.counterManager = counterManager;
    }

    @Override
    public void start(Stage stage) {
        ButtonConfigManager configManager = new ButtonConfigManager();
        configManager.setConfig(0, 7, 0, new ButtonConfig("Kick",  new AudioConfig("techno-kick.wav", true)));
        configManager.setConfig(0, 4, 0, new ButtonConfig("Snare", new AudioConfig("hard-snare.wav", true)));
        configManager.setConfig(0, 7, 1, new ButtonConfig("Kick 2", new AudioConfig("techno-kick-coarse.wav", true)));
        configManager.setConfig(0, 0, 1, new ButtonConfig("Explosion", new GifConfig("explosion.gif", 100, 100)));
        macroManager.rebuild(configManager, macroFactory, counterManager);

        ButtonSettingsPanel settingsPanel = new ButtonSettingsPanel(macroManager, macroFactory, configManager, counterManager);
        LaunchpadGrid launchpadGrid = new LaunchpadGrid(macroManager, pageManager, settingsPanel);
        SidebarPanel sidebar = new SidebarPanel();

        settingsPanel.setMinWidth(320);
        settingsPanel.setPrefWidth(320);
        settingsPanel.setMaxWidth(320);

        StackPane launchpadFrame = new StackPane(launchpadGrid);
        launchpadFrame.setAlignment(Pos.CENTER);
        launchpadFrame.getStyleClass().add("launchpad-frame");
        launchpadFrame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        launchpadFrame.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        HBox threePillars = new HBox(100);
        threePillars.setPadding(Insets.EMPTY);
        threePillars.setAlignment(Pos.CENTER);
        threePillars.setFillHeight(true);

        HBox.setHgrow(sidebar, Priority.ALWAYS);
        HBox.setHgrow(launchpadFrame, Priority.NEVER);
        HBox.setHgrow(settingsPanel, Priority.ALWAYS);
        sidebar.setMaxWidth(Double.MAX_VALUE);
        settingsPanel.setMaxWidth(Double.MAX_VALUE);

        threePillars.getChildren().addAll(sidebar, launchpadFrame, settingsPanel);

        BorderPane root = new BorderPane();
        root.setCenter(threePillars);
        root.setPadding(Insets.EMPTY);

        VBox mainLayout = new VBox(root);
        VBox.setVgrow(root, Priority.ALWAYS);
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        sidebar.prefHeightProperty().bind(root.heightProperty());
        settingsPanel.prefHeightProperty().bind(root.heightProperty());

        Scene scene = new Scene(mainLayout);
        scene.getStylesheets().add(getClass().getResource("/macropad.css").toExternalForm());

        stage.setTitle("MacroPad");
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }
}