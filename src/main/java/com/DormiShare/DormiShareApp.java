package com.DormiShare;

import com.DormiShare.service.JsonStorageService;
import com.DormiShare.ui.MainView;
import com.DormiShare.ui.UiKit;

import java.io.InputStream;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.text.Font;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DormiShareApp extends Application {

    private static final String[] FONTS = {
        "Inter-Regular.ttf", "Inter-Medium.ttf", "Inter-SemiBold.ttf", "Inter-Bold.ttf",
        "PlusJakartaSans-700.ttf", "PlusJakartaSans-800.ttf"
    };

    /** Registers the bundled fonts so the stylesheet can refer to them by family name. */
    private static void loadFonts() {
        for (String f : FONTS) {
            try (InputStream in = DormiShareApp.class.getResourceAsStream("/fonts/" + f)) {
                if (in != null) Font.loadFont(in, 14);
            } catch (Exception ignored) {
                // Falls back to the next family listed in the CSS
            }
        }
    }

    @Override
    public void start(Stage stage) {
        loadFonts();

        JsonStorageService storage = new JsonStorageService();
        storage.load();

        MainView view = new MainView(storage);
        StackPane root = UiKit.wrapWithVideo(
            view.getRoot(),
            "/videos/PixelCity by Very Sleepy, via Steam Workshop.mp4"
        );

        // Windowed Full Screen
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();

        Scene scene = new Scene(root, screen.getWidth(), screen.getHeight());
        scene.getStylesheets().add(
            getClass().getResource("/css/DormiShare.css").toExternalForm()
        );

        stage.initStyle(StageStyle.UNDECORATED); // Must be called before show()
        stage.setTitle("DormiShare");

        stage.setMinWidth(980);
        stage.setMinHeight(600);

        stage.setX(screen.getMinX());
        stage.setY(screen.getMinY());
        stage.setWidth(screen.getWidth());
        stage.setHeight(screen.getHeight());

        stage.setScene(scene);

        UiKit.setOwner(stage);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}