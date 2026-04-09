package com.shforegoer.commons.factory;

/**
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
public interface BeanBuilder {
    /**
     * 万能工厂方法
     *
     * @param type 类型
     * @return 实例对象
     */
    Object getBean(Class<?> type);
}
