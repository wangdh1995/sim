package com.shforegoer.sim.utils;

import com.jfoenix.controls.JFXTextField;
import javafx.beans.value.ObservableValue;
import org.controlsfx.control.PropertySheet;
import org.controlsfx.property.editor.AbstractPropertyEditor;

public class JFXTextEditor extends AbstractPropertyEditor<String, JFXTextField> {
    public JFXTextEditor(PropertySheet.Item property, JFXTextField control) {
        super(property, control);
    }

    public JFXTextEditor(PropertySheet.Item property) {
        super(property, new JFXTextField());
    }

    @Override
    protected ObservableValue<String> getObservableValue() {
        return getEditor().textProperty();
    }

    @Override
    public void setValue(String value) {
        getEditor().setText(value);
    }
}
