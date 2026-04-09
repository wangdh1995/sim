package com.shforegoer.sim.utils;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXDialog;
import com.jfoenix.controls.JFXDialogLayout;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.TextArea;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import java.util.function.Consumer;

public class JFXWidgetUtils {

    public static void showInfoDialogWithCallback(AnchorPane parentAP, Consumer<TextArea> showCallback) {
        TextArea console = new TextArea();
        console.setEditable(false);
        JFXDialogLayout layout = new JFXDialogLayout();
        layout.setHeading(new Text("Configuration Importing..."));
        layout.setPrefSize(500, 300);
        layout.setBody(console);
        StackPane stackPane = new StackPane();
        stackPane.autosize();
        parentAP.getChildren().add(stackPane);
        AnchorPane.setTopAnchor(stackPane, (parentAP.getHeight() - layout.getPrefHeight()) / 2);
        AnchorPane.setLeftAnchor(stackPane, (parentAP.getWidth() - layout.getPrefWidth()) / 2);
        JFXDialog dialog = new JFXDialog(stackPane, layout, JFXDialog.DialogTransition.CENTER);
        JFXButton button = new JFXButton("OK");
        button.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                dialog.close();
            }
        });
//        button.setButtonType(JFXButton.ButtonType.FLAT);
//        button.setStyle("-fx-background-color: #FFAAFF");
        button.setPrefSize(60, 28);
        button.setDisable(true);
        layout.setActions(button);
        dialog.show();
        //开线程处理文件内容
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                showCallback.accept(console);
                button.setDisable(false);
            }
        });
        t.start();
    }
}
