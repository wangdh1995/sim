package com.shforegoer.sim.model.PO;

import java.math.BigDecimal;

public class CustomParams extends BaseModel {
    /**
     * 字符串值
     */
    String value;
    /**
     * 转换后的计算值
     */
    BigDecimal calValue;
    /**
     * 状态：0-不使用，1-使用
     */
    Integer status;
    /**
     * 备注
     */
    String remark;
    /**
     * Constructor
     */
    public CustomParams() {
    }
    /**
     * Constructor
     */
    public CustomParams(String name, String value, Integer status, String remark) {
        this.setName(name);
        this.setValue(value);
        this.setStatus(status);
        this.setRemark(remark);
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public BigDecimal getCalValue() {
        return calValue;
    }

    public void setCalValue(BigDecimal calValue) {
        this.calValue = calValue;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
