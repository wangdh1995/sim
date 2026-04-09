package com.shforegoer.sim.utils;

import javafx.collections.FXCollections;
import javafx.scene.control.ChoiceBox;
import org.controlsfx.property.BeanProperty;
import org.controlsfx.property.editor.Editors;
import org.controlsfx.property.editor.PropertyEditor;

import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChoiceBeanProperty extends BeanProperty {

    public ChoiceBeanProperty(Object bean, PropertyDescriptor propertyDescriptor) {
        super(bean, propertyDescriptor);
    }

    @Override
    public Optional<Class<? extends PropertyEditor<?>>> getPropertyEditorClass() {
        ChoiceBox box = new ChoiceBox(FXCollections.observableArrayList("1","2","3"));
        ChoiceBoxEditor editor = new ChoiceBoxEditor(this, box);
        return Optional.of(editor.getClass());
//        return Optional.of(ChoiceBoxEditor.class);
    }
}
