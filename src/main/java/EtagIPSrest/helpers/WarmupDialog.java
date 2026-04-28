package EtagIPSrest.helpers;

/**
 * Created by marti on 4/24/2026.
 */

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.animation.PauseTransition;
public class WarmupDialog {

    public static void showWarmupDialog() {
        // JavaFX UI operacije moraju biti na FX Application niti
        Platform.runLater(() -> {
            Stage stage = new Stage();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setTitle("Pokretanje servisa za IPS placanje...");

            // 1. Postavljanje IKONE PROZORA (ona u uglu i taskbaru)
            // Putanja ide relativno u odnosu na resources folder
            stage.getIcons().add(new Image(WarmupDialog.class.getResourceAsStream("/IPSlogo105x80transparent.png")));

            // 2. Kreiranje SLIKE za unutrašnjost dijaloga
            Image mainImage = new Image(WarmupDialog.class.getResourceAsStream("/IPSlogo105x80.png"));
            ImageView imageView = new ImageView(mainImage);

            // Opciono: podesi veličinu slike da ne "razvuče" prozor
            imageView.setFitWidth(100);
            imageView.setPreserveRatio(true);


            // Opciono: Postavi da uvek bude na vrhu da bi osigurao fokus
            stage.setAlwaysOnTop(true);

            Label label = new Label("Inicijalizacija sistema...");
            Button okBtn = new Button("OK");
            okBtn.setOnAction(e -> stage.close());

            VBox layout = new VBox(15,imageView, label, okBtn);
            layout.setAlignment(Pos.CENTER);
            layout.setStyle(
                    "-fx-padding: 25 25 25 25; " +
                            "-fx-background-color: white; " +
                            "-fx-border-color: #d3d3d3; " + // Svetlo siva ivica
                            "-fx-border-width: 2; " +
                            "-fx-border-radius: 10; " +    // Zaobljene ivice za lepši izgled
                            "-fx-background-radius: 10;"
            );


             stage.initStyle(StageStyle.TRANSPARENT);


            Scene scene = new Scene(layout, 300, 170);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            stage.setScene(scene);

            // Tajmer za automatsko zatvaranje nakon 5 sekundi
            PauseTransition delay = new PauseTransition(Duration.seconds(5));
            delay.setOnFinished(event -> stage.close());
            delay.play();

            stage.show();

            // Forsiranje fokusa na dugme
            okBtn.requestFocus();
        });
    }


}
