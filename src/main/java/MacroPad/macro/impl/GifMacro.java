package MacroPad.macro.impl;

import MacroPad.macro.Macro;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.File;
import java.io.InputStream;

public class GifMacro implements Macro {
    private final String filePath;
    private final double posX;
    private final double posY;

    public GifMacro(String filePath, double posX, double posY) {
        this.filePath = filePath;
        this.posX = posX;
        this.posY = posY;
    }

    public String getFilePath() {
        return filePath;
    }

    @Override
    public void execute() {
        Platform.runLater(() -> {
            try {
                Image image;
                File file = new File(filePath);
                if (file.isAbsolute() && file.exists()) {
                    image = new Image(file.toURI().toString());
                } else {
                    InputStream inputStream = getClass().getResourceAsStream("/gifs/" + filePath);
                    if (inputStream == null) {
                        System.out.println("File not found: "  + filePath);
                        return;
                    }
                    image = new Image(inputStream);
                }

                Stage stage = new Stage();
                stage.initStyle(StageStyle.TRANSPARENT);
                stage.setAlwaysOnTop(true);
                stage.setX(posX);
                stage.setY(posY);

                ImageView imageView = new ImageView(image);
                StackPane root = new StackPane(imageView);
                root.setStyle("-fx-background-color: transparent;");
                root.setMouseTransparent(true);

                Scene scene = new Scene(root);
                scene.setFill(Color.TRANSPARENT);

                stage.setScene(scene);
                stage.show();

                PauseTransition delay = new PauseTransition(Duration.seconds(3));
                delay.setOnFinished(event -> stage.close());
                delay.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
