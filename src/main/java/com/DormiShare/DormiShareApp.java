package com.DormiShare;

import com.DormiShare.service.JsonStorageService;
import com.DormiShare.ui.MainView;
import com.DormiShare.ui.UiKit;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DormiShareApp extends Application{
    
    @Override
    public void start(Stage stage) {
        JsonStorageService storage = new JsonStorageService();
        storage.load();

        MainView view = new MainView(storage);
        StackPane root = UiKit.wrapWithVideo(view.getRoot(), "/videos/PixelCity by Very Sleepy, via Steam Workshop.mp4");

        // Windowed Full Screen
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        Scene scene = new Scene(root, screen.getWidth(), screen.getHeight());
        scene.getStylesheets().add(getClass().getResource("/css/DormiShare.css").toExternalForm());

        stage.initStyle(StageStyle.UNDECORATED);   // must be called before show()
        stage.setTitle("DormiShare");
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
