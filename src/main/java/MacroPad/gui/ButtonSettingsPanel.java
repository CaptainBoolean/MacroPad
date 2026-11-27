package MacroPad.gui;

import MacroPad.macro.Macro;
import MacroPad.macro.MacroManager;
import MacroPad.macro.Overlay.CounterManager;
import MacroPad.macro.Overlay.CounterOverlay;
import MacroPad.macro.impl.AudioMacro;
import MacroPad.macro.impl.CounterMacro;
import MacroPad.macro.impl.GifMacro;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

public class ButtonSettingsPanel extends VBox {

    private final MacroManager macroManager;
    private final ButtonConfigManager configManager;
    private final CounterManager counterManager;

    private boolean configureMode = false;

    private final Button configureButton = new Button("Button Configure Mode");
    private final Label selectedButtonLabel = new Label("No Button selected");
    private final TextField buttonNameField = new TextField();
    private final ComboBox<String> macroTypeBox = new ComboBox<>();
    private final Button saveButton = new Button("Save");
    private final Button cancelButton = new Button("Cancel");

    private final TextField audioPathField = new TextField();
    private final Button audioPathBrowseButton = new Button("Browse...");
    private final Label allowOverlapLabel = new Label("Overlapping Playback");
    private final CheckBox allowOverlapCheckBox = new CheckBox();
    private final HBox audioFileSettings = new HBox(10, audioPathField, audioPathBrowseButton);

    private final TextField gifPathField = new TextField();
    private final Button gifPathBrowseButton = new Button("Browse...");
    private final HBox gifFileSettings = new HBox(10, gifPathField, gifPathBrowseButton);
    private final Label gifLabel = new Label("GIF File");
    private final Label gifXPositionLabel = new Label("Position X");
    private final Label gifYPositionLabel = new Label("Position Y");
    private final TextField gifXPositionField = new TextField("100");
    private final TextField gifYPositionField = new TextField("100");

    private final Label counterXPositionLabel =  new Label("Position X");
    private final Label counterYPositionLabel =  new Label("Position Y");
    private final TextField counterXPositionField = new TextField("100");
    private final TextField counterYPositionField = new TextField("100");
    private final Separator counterSeparator = new Separator();

    private final Label counterIncreaseLabel = new Label("Increase Button");
    private final ButtonPicker counterIncreasePicker = new ButtonPicker();

    private final Label counterDecreaseLabel = new Label("Decrease Button");
    private final ButtonPicker counterDecreasePicker = new ButtonPicker();

    private final Label counterResetLabel = new Label("Reset Button");
    private final ButtonPicker counterResetPicker = new ButtonPicker();

    public ButtonSettingsPanel(MacroManager macroManager, ButtonConfigManager configManager, CounterManager counterManager) {

        this.macroManager = macroManager;
        this.configManager = configManager;
        this.counterManager = counterManager;

        setSpacing(10);
        setPadding(new Insets(20, 10, 20, 10));
        getStyleClass().add("settings-panel");

        setupGlobalSettings();
        setupAudioSettings();
        setupGifSettings();
        setupButtonActions();

        getChildren().addAll(
                createTitle(),
                new Separator(),
                configureButton,
                selectedButtonLabel,
                createForm(),
                createSpacer(),
                createActionButtons()
        );

        updateSettings();
    }

    // --- Button Selection ---

    public void selectButton(int page, int row, int col) {
        configManager.selectButton(page, row, col);

        selectedButtonLabel.setText("Page: " + (page + 1) + "  Row: " + (row + 1) + "  Col: " + (col + 1));

        loadSelectedName();
        macroTypeBox.setValue(configManager.getSelectedMacroType());
        loadSelectedAudioSettings();
        loadSelectedGifSettings();
        loadSelectedCounterPosition();
        loadSelectedCounterButtons();

        updateSettings();
    }

    // --- Configure Mode ---

    public boolean isConfigureMode() {
        return configureMode;
    }


    private void toggleConfigureMode() {

        if (configureMode) {
            saveConfig();
        }

        configureMode = !configureMode;

        if (!configureMode) {
            LaunchpadGrid.clearSelectedPad();
        }

        configureButton.setText(configureMode ? "Leave Configure Mode" : "Button Configure Mode");

        updateSettings();
    }

    private void saveConfig() {
        if (!configureMode || !configManager.hasSelection()) {
            return;
        }

        String macroType = macroTypeBox.getValue();

        if (macroType == null) {
            return;
        }

        int page = configManager.getSelectedPage();
        int row = configManager.getSelectedRow();
        int col = configManager.getSelectedCol();

        Macro macro = null;

        switch (macroType) {
            case "Audio" -> {
                String path = audioPathField.getText().trim();

                if (!path.isEmpty() && new File(path).isFile()) {
                    boolean allowOverlap = allowOverlapCheckBox.isSelected();
                    macro = new AudioMacro(path, allowOverlap);
                } else {
                    macro = null;
                }
            }
            case "Counter" -> {
                String counterName = buttonNameField.getText().trim();

                if (counterName.isEmpty()) {
                    return;
                }

                double x = Double.parseDouble(counterXPositionField.getText());
                double y = Double.parseDouble(counterYPositionField.getText());

                configManager.saveSelectedCounterPosition(x, y);

                CounterOverlay counter = counterManager.getOrCreateCounter(counterName);
                counter.setPosition(x, y);
                macro = new CounterMacro(counterManager, counterName, CounterMacro.Action.TOGGLE);

                ButtonConfig.ButtonRef increase = counterIncreasePicker.getRef();
                configManager.saveSelectedCounterIncrease(increase);
                bindCounterButton(increase, counterName, CounterMacro.Action.INCREMENT);

                ButtonConfig.ButtonRef decrease = counterDecreasePicker.getRef();
                configManager.saveSelectedCounterDecrease(decrease);
                bindCounterButton(decrease, counterName, CounterMacro.Action.DECREMENT);

                ButtonConfig.ButtonRef reset = counterResetPicker.getRef();
                configManager.saveSelectedCounterReset(reset);
                bindCounterButton(reset, counterName, CounterMacro.Action.RESET);

            }
            case "Gif" -> {
                String path = gifPathField.getText().trim();
                if (!path.isEmpty()) {
                    double x = Double.parseDouble(gifXPositionField.getText());
                    double y = Double.parseDouble(gifYPositionField.getText());
                    configManager.saveSelectedGifPosition(x, y);
                    macro = new GifMacro(path, x, y);
                } else {
                    macro = null;
                }
            }
            case "System", "None" -> macro = null;
            default -> {
                return;
            }
        }

        configManager.saveSelectedName(buttonNameField.getText().trim());
        configManager.saveSelectedMacroType(macroType);
        configManager.saveSelectedAllowOverlap(allowOverlapCheckBox.isSelected());

        macroManager.setMacro(page, row, col, macro);

        loadSelectedName();
    }

    private void bindCounterButton(ButtonConfig.ButtonRef ref, String counterName, CounterMacro.Action action) {
        if(!ref.isValid()) {
            return;
        }

        macroManager.setMacro(ref.page(), ref.row(), ref.col(), new CounterMacro(counterManager, counterName, action));
    }


    // --- Load Selected ---

    private void loadSelectedName() {
        buttonNameField.setText(configManager.getSelectedName());
    }

    private void loadSelectedAudioSettings() {
        Macro macro = macroManager.getMacro(
                configManager.getSelectedPage(),
                configManager.getSelectedRow(),
                configManager.getSelectedCol()
        );

        if (macro instanceof AudioMacro audioMacro) {
            audioPathField.setText(audioMacro.getFilePath());
        } else {
            audioPathField.clear();
        }

        allowOverlapCheckBox.setSelected(configManager.getSelectedAllowOverlap());
    }

    private void loadSelectedGifSettings() {
        Macro macro = macroManager.getMacro(
                configManager.getSelectedPage(),
                configManager.getSelectedRow(),
                configManager.getSelectedCol()
        );

        if (macro instanceof GifMacro gifMacro) {
            gifPathField.setText(gifMacro.getFilePath());
        } else {
            gifPathField.clear();
        }

        gifXPositionField.setText(String.valueOf(configManager.getSelectedGifX()));
        gifYPositionField.setText(String.valueOf(configManager.getSelectedGifY()));
    }

    private void loadSelectedCounterPosition() {
        counterXPositionField.setText(String.valueOf(configManager.getSelectedCounterX()));
        counterYPositionField.setText(String.valueOf(configManager.getSelectedCounterY()));
    }

    private void loadSelectedCounterButtons() {
        counterIncreasePicker.setRef(configManager.getSelectedCounterIncrease());
        counterDecreasePicker.setRef(configManager.getSelectedCounterDecrease());
        counterResetPicker.setRef(configManager.getSelectedCounterReset());
    }

    // --- Update Settings ---

    private void updateSettings() {
        updateControlStates();
        updateAudioSettings();
        updateGifSettings();
        updateCounterSettings();
    }

    private static void setVisable(boolean shown, Node... nodes) {
        for (Node node : nodes) {
            node.setVisible(shown);
            node.setManaged(shown);
        }
    }

    private void updateControlStates() {
        boolean hasSelection = configManager.hasSelection();
        boolean canEdit = configureMode && hasSelection;

        buttonNameField.setEditable(canEdit);
        buttonNameField.setDisable(!canEdit);
        macroTypeBox.setDisable(!canEdit);
        saveButton.setDisable(!canEdit);
        cancelButton.setDisable(!canEdit);
    }

    private void updateAudioSettings() {
        boolean showAudioSettings = configManager.hasSelection() && "Audio".equals(macroTypeBox.getValue());

        setVisable(showAudioSettings, audioFileSettings, allowOverlapLabel, allowOverlapCheckBox);

        boolean canEditAudio = showAudioSettings && configureMode && configManager.hasSelection();

        audioPathField.setDisable(!canEditAudio);
        audioPathBrowseButton.setDisable(!canEditAudio);
        allowOverlapCheckBox.setDisable(!canEditAudio);
    }

    private void updateGifSettings() {
        boolean showGifSettings = configManager.hasSelection() && "Gif".equals(macroTypeBox.getValue());

        setVisable(showGifSettings, gifFileSettings, gifXPositionLabel, gifXPositionField, gifYPositionLabel, gifYPositionField);

        boolean canEditGif = showGifSettings && configureMode && configManager.hasSelection();

        gifPathField.setDisable(!canEditGif);
        gifPathBrowseButton.setDisable(!canEditGif);
        gifXPositionField.setDisable(!canEditGif);
        gifYPositionField.setDisable(!canEditGif);
    }

    private void updateCounterSettings() {
        boolean showCounter = configManager.hasSelection() && "Counter".equals(macroTypeBox.getValue());

        setVisable(showCounter,
                counterXPositionLabel, counterXPositionField,
                counterYPositionLabel, counterYPositionField,
                counterSeparator,
                counterIncreaseLabel, counterIncreasePicker,
                counterDecreaseLabel, counterDecreasePicker,
                counterResetLabel, counterResetPicker);

        boolean canEditCounter = showCounter && configureMode && configManager.hasSelection();

        counterXPositionField.setDisable(!canEditCounter);
        counterYPositionField.setDisable(!canEditCounter);

        counterIncreasePicker.setDisable(!canEditCounter);
        counterDecreasePicker.setDisable(!canEditCounter);
        counterResetPicker.setDisable(!canEditCounter);
    }

    // --- Create Settings Panel ---

    private Label createTitle() {
        Label title = new Label("Button Settings");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");

        selectedButtonLabel.setStyle("-fx-text-fill: white;");

        return title;
    }

    private void setupGlobalSettings() {
        buttonNameField.setPromptText("Button Name");
        buttonNameField.setEditable(false);
        buttonNameField.setDisable(true);
        buttonNameField.setMaxWidth(Double.MAX_VALUE);

        macroTypeBox.getItems().addAll("None", "Audio", "Counter", "Gif", "System");
        macroTypeBox.setValue("None");
        macroTypeBox.setDisable(true);
        macroTypeBox.setMaxWidth(Double.MAX_VALUE);
    }

    private void setupAudioSettings() {
        audioPathField.setPromptText("Select Audio Path");
        audioPathField.setEditable(false);
        audioPathField.setMaxWidth(Double.MAX_VALUE);

        audioFileSettings.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(audioPathField, Priority.ALWAYS);
        GridPane.setHgrow(audioFileSettings, Priority.ALWAYS);

        audioPathBrowseButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Audio Path");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav")
            );

            Window window = getScene() != null
                    ? getScene().getWindow()
                    : null;

            File selectedFile = fileChooser.showOpenDialog(window);

            if (selectedFile != null) {
                audioPathField.setText(selectedFile.getAbsolutePath());
            }
        });
    }

    private void setupGifSettings() {
        gifPathField.setPromptText("Select GIF Path");
        gifPathField.setEditable(false);
        gifPathField.setMaxWidth(Double.MAX_VALUE);

        gifFileSettings.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(gifPathField, Priority.ALWAYS);
        GridPane.setHgrow(gifFileSettings, Priority.ALWAYS);

        gifPathBrowseButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select GIF Path");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("GIF Files", "*.gif")
            );

            Window window = getScene() != null
                    ? getScene().getWindow()
                    : null;

            File selectedFile = fileChooser.showOpenDialog(window);

            if (selectedFile != null) {
                gifPathField.setText(selectedFile.getAbsolutePath());
            }
        });
    }

    private void setupButtonActions() {
        saveButton.setDisable(true);
        cancelButton.setDisable(true);

        configureButton.setOnAction(e -> toggleConfigureMode());
        saveButton.setOnAction(e -> saveConfig());
        cancelButton.setOnAction(e -> loadSelectedName());
        macroTypeBox.setOnAction(e -> {
            updateAudioSettings();
            updateGifSettings();
            updateCounterSettings();
        });
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(14);
        form.setMaxWidth(Double.MAX_VALUE);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(95);
        labelColumn.setPrefWidth(95);

        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setHgrow(Priority.ALWAYS);

        form.getColumnConstraints().addAll(labelColumn, inputColumn);

        Label nameLabel = new Label("Button Name");
        Label macroLabel = new Label("Macro Type");
        Label audioLabel = new Label("Audio File");

        form.add(nameLabel, 0, 0);
        form.add(buttonNameField, 1, 0);

        form.add(macroLabel, 0, 1);
        form.add(macroTypeBox, 1, 1);

        form.add(audioLabel, 0, 2);
        form.add(audioFileSettings, 1, 2);
        form.add(allowOverlapLabel, 0, 3);
        form.add(allowOverlapCheckBox, 1, 3);

        form.add(gifLabel, 0, 2);
        form.add(gifFileSettings, 1, 2);
        form.add(gifXPositionLabel, 0, 3);
        form.add(gifXPositionField, 1, 3);
        form.add(gifYPositionLabel, 0, 4);
        form.add(gifYPositionField, 1, 4);

        form.add(counterXPositionLabel, 0, 2);
        form.add(counterXPositionField, 1, 2);
        form.add(counterYPositionLabel, 0, 3);
        form.add(counterYPositionField, 1, 3);
        form.add(counterSeparator, 0, 4, 2, 1);
        form.add(counterIncreaseLabel, 0, 5);
        form.add(counterIncreasePicker, 1, 5);
        form.add(counterDecreaseLabel, 0, 6);
        form.add(counterDecreasePicker, 1, 6);
        form.add(counterResetLabel, 0, 7);
        form.add(counterResetPicker, 1, 7);

        audioLabel.visibleProperty().bind(audioFileSettings.visibleProperty());
        audioLabel.managedProperty().bind(audioFileSettings.managedProperty());
        gifLabel.visibleProperty().bind(gifFileSettings.visibleProperty());
        gifLabel.managedProperty().bind(gifFileSettings.managedProperty());

        return form;
    }

    private Region createSpacer() {
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    private HBox createActionButtons() {
        HBox actionButtons = new HBox(10, saveButton, cancelButton);
        actionButtons.setAlignment(Pos.CENTER_RIGHT);
        return actionButtons;
    }
}
