package MacroPad.gui;

import MacroPad.macro.config.ButtonRef;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class ButtonPicker extends HBox {

    private final TextField pageField = smallField();
    private final TextField rowField = smallField();
    private final TextField colField = smallField();
    private final Button chooseButton = new Button("Choose ...");


    public ButtonPicker() {
        super(8);
        setAlignment(Pos.CENTER_LEFT);
        chooseButton.setMaxWidth(100);
        getChildren().addAll(pageField, rowField, colField, chooseButton);
    }

    public int getPage() { return readField(pageField); }
    public int getRow()  { return readField(rowField); }
    public int getCol()  { return readField(colField); }

    public ButtonRef getRef() {
        return new ButtonRef(getPage(), getRow(), getCol());
    }

    public void setRef(ButtonRef ref) {
        set(ref.page(), ref.row(), ref.col());
    }

    public void set(int page, int row, int col) {
        writeField(pageField, page);
        writeField(rowField, row);
        writeField(colField, col);
    }

    private void writeField(TextField field, int value) {
        if (value < 0) {
            field.setText("");
        } else {
            field.setText(String.valueOf(value + 1));
        }
    }

    private int readField(TextField field) {
        String text = field.getText().trim();

        if (text.isEmpty()) {
            return -1;
        }

        try {
            return Integer.parseInt(text) - 1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static TextField smallField() {
        TextField field = new TextField("");
        field.setMaxWidth(40);
        return field;
    }
}
