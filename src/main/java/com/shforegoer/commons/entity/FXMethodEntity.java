package com.shforegoer.commons.entity;

import java.lang.reflect.Method;

/**
 * This class is base com.shforegoer.commons.entity for queue message(or signal)
 * you mush save the instance and method which means who will run this method
 *
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public class FXMethodEntity {
    /**
     * 所属Controller
     */
    private FXBaseController fxBaseController;
    /**
     * 实际方法
     */
    private Method method;

    public FXMethodEntity(FXBaseController fxBaseController, Method method) {
        this.fxBaseController = fxBaseController;
        this.method = method;
    }

    public FXBaseController getFxBaseController() {
        return fxBaseController;
    }

    public void setFxBaseController(FXBaseController fxBaseController) {
        this.fxBaseController = fxBaseController;
    }

    public Method getMethod() {
        return method;
    }

    public void setMethod(Method method) {
        this.method = method;
    }

}
