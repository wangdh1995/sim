package com.shforegoer.commons.expression.data;

import com.shforegoer.commons.annotation.FXEntity;
import com.shforegoer.commons.utils.BeanUtil;
import com.sun.javafx.fxml.BeanAdapter;
import javafx.beans.value.ObservableValue;

/**
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class MyBeanAdapter extends BeanAdapter {

    private Object object;

    /**
     * Creates a new Bean adapter.
     *
     * @param bean The Bean object to wrap.
     */
    public MyBeanAdapter(Object bean) {
        super(bean);
        this.object = bean;
    }

    @Override
    public <T> ObservableValue<T> getPropertyModel(String key) {
        if (object.getClass().getAnnotation(FXEntity.class) == null) {
            return super.getPropertyModel(key);
        } else {
            return BeanUtil.getPropertyByName(object, key);
        }
    }

    public String valueOf(String value) {
        return value;
    }
}
