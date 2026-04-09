package com.shforegoer.commons.exception;

/**
 *
 * @version 1.2
 * @description 不合法URL
 *
 * @since JavaFX2.0 JDK1.8
 */
public class InvalidURLException extends Exception {
    public InvalidURLException() {
        super("the url is invalid");
    }
}
