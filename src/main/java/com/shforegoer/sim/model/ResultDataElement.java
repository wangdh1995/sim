package com.shforegoer.sim.model;

import java.util.Map;

public class ResultDataElement extends BaseEntity{

    private Map<String, String> valueMap;

    public Map<String, String> getValueMap() {
        return valueMap;
    }

    public void setValueMap(Map<String, String> valueMap) {
        this.valueMap = valueMap;
    }

}
