package com.shforegoer.sim.controller;

import com.shforegoer.commons.annotation.FXBind;
import com.shforegoer.commons.annotation.FXController;
import com.shforegoer.commons.annotation.FXData;
import com.shforegoer.commons.entity.FXBaseController;
import com.shforegoer.sim.model.CustomParam;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

@FXController(path = "fxml/CustomParam.fxml")
public class CustomParamViewCtrl extends FXBaseController {

    @FXML
    private TextField timeMajorA825;

    @FXML
    private TextField maxLatencyA825;

    @FXML
    private TextField timeReceiveAnalog;

    @FXML
    private TextField maxLatencyAnalog;

    @FXML
    private CheckBox timeMajorA825Active;

    @FXML
    private CheckBox maxLatencyA825Active;

    @FXML
    private CheckBox timeReceiveAnalogActive;

    @FXML
    private CheckBox maxLatencyAnalogActive;

    @FXML
    private Button saveBtn;

    @FXML
    private Label operateMsg;

    @FXBind(
        {
            "timeMajorA825=${timeMajorA825.text}",
            "maxLatencyA825=${maxLatencyA825.text}",
            "timeReceiveAnalog=${timeReceiveAnalog.text}",
            "maxLatencyAnalog=${maxLatencyAnalog.text}",
            "timeMajorA825Active=${timeMajorA825Active.selected}",
            "maxLatencyA825Active=${maxLatencyA825Active.selected}",
            "timeReceiveAnalogActive=${timeReceiveAnalogActive.selected}",
            "maxLatencyAnalogActive=${maxLatencyAnalogActive.selected}"
        }
    )
    @FXData
    CustomParam param = new CustomParam();

    public void saveParams() {
        this.saveBtn.setDisable(true);
        System.out.println("param: " + param.toString());
        this.saveBtn.setDisable(false);
    }
}
