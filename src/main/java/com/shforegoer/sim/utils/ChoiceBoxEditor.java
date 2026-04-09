package com.shforegoer.sim.utils;

import javafx.beans.value.ObservableValue;
import javafx.scene.control.ChoiceBox;
import org.controlsfx.control.PropertySheet;
import org.controlsfx.property.editor.AbstractPropertyEditor;

public class ChoiceBoxEditor extends AbstractPropertyEditor<String, ChoiceBox> {
    public ChoiceBoxEditor(PropertySheet.Item property, ChoiceBox control) {
        super(property, control);
    }

    public ChoiceBoxEditor(PropertySheet.Item property) {
        super(property, new ChoiceBox());
    }

    @Override
    protected ObservableValue<String> getObservableValue() {
        return getEditor().getSelectionModel().selectedItemProperty();
    }

    @Override
    public void setValue(String value) {
        getEditor().setValue(value);
    }
}
