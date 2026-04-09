package com.shforegoer.sim.service.datahandler;

import com.shforegoer.sim.controller.EditPopWindowCtrl;
import com.shforegoer.sim.model.BaseEntity;
import com.shforegoer.sim.model.SimDataHier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public interface PopWindowHandler {

    List<Node> initWindowContent(EditPopWindowCtrl editWindowCtrl, SimDataHier parent, VBox contentVB);

    void loadEntityData(BaseEntity entity, VBox contentVB);

    BaseEntity saveEntity(BaseEntity entity, VBox contentVB);

    Integer delEntity(BaseEntity entity);

    default void popWindowCallback(List<String> list) {

    }

    /**
     * 创建分割线行
     * @param text
     * @return
     */
    default Node createSeprator(String text) {
        HBox hbox = new HBox();
        hbox.setSpacing(10);
        VBox.setMargin(hbox, new Insets(10,0,0,0));
        Label label = new Label(text);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setPrefWidth(120);
        label.setPrefHeight(30);
        hbox.getChildren().add(label);
        Separator separator = new Separator();
        separator.setPrefWidth(280);
        separator.setPrefHeight(30);
        separator.setValignment(VPos.CENTER);
        hbox.getChildren().add(separator);
        return hbox;
    }

    /**
     * 创建输入框行
     * @param name
     * @param text
     * @param defaultVal
     * @param editable
     * @return
     */
    default Node createRow(String name, String text, String defaultVal, Boolean editable) {
        HBox hbox = new HBox();
        hbox.setSpacing(10);
        VBox.setMargin(hbox, new Insets(10,0,0,0));

        Label label = new Label(text);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setPrefWidth(120);
        label.setPrefHeight(30);
        hbox.getChildren().add(label);
        TextField field = new TextField();
        field.setId(name);
        field.setPrefWidth(270);
        field.setPrefHeight(30);
        field.setText(defaultVal);
        field.setDisable(!editable);
        hbox.getChildren().add(field);
        return hbox;
    }

    /**
     * 创建下拉选择框行
     * @param name
     * @param text
     * @param defaultVal
     * @param candidates
     * @param editable
     * @return
     */
    default Node createChoice(String name, String text, String defaultVal, List<String> candidates, Boolean editable) {
        HBox hbox = new HBox();
        hbox.setSpacing(10);
        VBox.setMargin(hbox, new Insets(10,0,0,0));

        Label label = new Label(text);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setPrefWidth(120);
        label.setPrefHeight(30);
        hbox.getChildren().add(label);
        ComboBox choice = new ComboBox();
        choice.setId(name);
        choice.setPrefWidth(270);
        choice.setPrefHeight(30);
        choice.getItems().addAll(candidates);
        choice.setValue(defaultVal);
        choice.setDisable(!editable);
        hbox.getChildren().add(choice);
        return hbox;
    }
}
