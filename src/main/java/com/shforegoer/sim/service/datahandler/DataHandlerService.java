package com.shforegoer.sim.service.datahandler;

import com.shforegoer.sim.model.MatrixObjEntity;

import java.util.HashMap;
import java.util.Map;

public class DataHandlerService {

    private final static Map<String, PopWindowHandler> handlerMap = new HashMap<>();

    static {
        handlerMap.put(MatrixObjEntity.TYPE_APP, new AppDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_MESSAGE, new MessageDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWPORT, new SwitchDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWVLAN, new VlanDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWVLAN_MACGROUP, new MacGroupDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWVLAN_GROUPMAP, new GroupMapDataHandler());
//        handlerMap.put(MatrixObjEntity.TYPE_SWACL, new AclDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWBASICACL, new AclBasicDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWADVACL, new AclAdvDataHandler());
        handlerMap.put(MatrixObjEntity.TYPE_SWMACACL, new AclMacDataHandler());
    }

    public PopWindowHandler getHandler(String type) {
        return handlerMap.get(type);
    }
}
