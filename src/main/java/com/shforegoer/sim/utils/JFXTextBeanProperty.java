package com.shforegoer.sim.utils;

import org.controlsfx.property.BeanProperty;
import org.controlsfx.property.editor.PropertyEditor;

import java.beans.PropertyDescriptor;
import java.util.Optional;

public class JFXTextBeanProperty extends BeanProperty {

    public JFXTextBeanProperty(Object bean, PropertyDescriptor propertyDescriptor) {
        super(bean, propertyDescriptor);
    }

    @Override
    public Optional<Class<? extends PropertyEditor<?>>> getPropertyEditorClass() {
        return Optional.of(JFXTextEditor.class);
    }
}
