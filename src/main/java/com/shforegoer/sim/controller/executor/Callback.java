package com.shforegoer.sim.controller.executor;

import com.shforegoer.sim.model.BaseEntity;
import javafx.scene.control.TableView;

import java.util.LinkedHashMap;
import java.util.Map;

public interface Callback {
    void onCallback(TableView tableView);

    default Map<String, String> getAttributes(BaseEntity entity) {
        Map<String, String> attrMap = new LinkedHashMap<>();
        attrMap.put("gid", entity.getGid());
        return attrMap;
    }
}
