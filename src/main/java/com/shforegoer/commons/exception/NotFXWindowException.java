package com.shforegoer.commons.exception;

/**
 *
 * @version 1.2
 * @description 某Controller不是窗口的错误
 *
 * @since JavaFX2.0 JDK1.8
 */
public class NotFXWindowException extends Exception {
    public NotFXWindowException() {
        super("the controller is not a window");
    }
}
