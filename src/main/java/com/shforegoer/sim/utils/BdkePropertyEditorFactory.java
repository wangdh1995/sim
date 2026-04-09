package com.shforegoer.sim.utils;

import com.jfoenix.controls.JFXTextField;
import javafx.beans.property.StringProperty;
import javafx.scene.control.TextField;
import org.controlsfx.control.PropertySheet.Item;
import org.controlsfx.property.editor.AbstractPropertyEditor;
import org.controlsfx.property.editor.DefaultPropertyEditorFactory;
import org.controlsfx.property.editor.PropertyEditor;

/**
 * ControlsFX PropertySheet 组件（垂直属性列表，显示并编辑一个对象的各种属性）
 * 编辑器工厂
 */
public class BdkePropertyEditorFactory extends DefaultPropertyEditorFactory {
	
	 /**
	 *
	 */
	@Override public PropertyEditor<?> call(Item item) {
	        Class<?> type = item.getType();
	        
	        if (type == String.class || item.getValue() instanceof String) {
	        	JFXTextField tf = new JFXTextField();
	            return new AbstractPropertyEditor<String, TextField>(item, tf) {

	                @Override protected StringProperty getObservableValue() {
	                    return getEditor().textProperty();
	                }
	        
	                @Override public void setValue(String value) {
	                    getEditor().setText(value);
	                }
	            }; 
	        }
	        return super.call(item); 
	    }
}
