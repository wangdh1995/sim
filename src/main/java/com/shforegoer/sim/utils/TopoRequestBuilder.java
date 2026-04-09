package com.shforegoer.sim.utils;

import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.PO.SimLinkPO;
import com.shforegoer.sim.model.PO.SimNodePO;

import com.shforegoer.sim.utils.TopoViewRequest.TopologyViewDef;
import com.shforegoer.sim.utils.TopoViewRequest.NodeData;
import com.shforegoer.sim.utils.TopoViewRequest.LinkData;

import java.util.*;

public class TopoRequestBuilder {

    public static TopoViewRequest buildTopoRequest(List<SimNodePO> nodeList, List<SimLinkPO> linkList) {
        TopoViewRequest request = new TopoViewRequest();
        TopologyViewDef tvd = new TopologyViewDef("go.GraphLinksModel");

        calculatePosition(nodeList, linkList);
        List<NodeData> nodeDataArray = new ArrayList<>();
        List<LinkData> linkDataArray = new ArrayList<>();
        for (SimNodePO tmp : nodeList) {
            String type = "Switch";
            if (Constants.ENDSYSTEM.equalsIgnoreCase(tmp.getType())) {
                type = "Server";
            }
            NodeData node = new NodeData(tmp.getId(), type, tmp.getX() + " " + tmp.getY(), tmp.getName());
            nodeDataArray.add(node);
        }
        for (SimLinkPO tmp : linkList) {
            LinkData link = new LinkData(tmp.getFromPort(), tmp.getToPort());
            linkDataArray.add(link);
        }

        tvd.setNodeDataArray(nodeDataArray);
        tvd.setLinkDataArray(linkDataArray);
        request.setTopoViewDef(tvd);
        return request;
    }

    protected static void calculatePosition(List<SimNodePO> nodeList, List<SimLinkPO> linkList) {
        Map<Integer, String> nodeTypeMap = new HashMap<>();
        Map<Integer, SimNodePO> nodeMap = new HashMap<>();
        for (SimNodePO tmp : nodeList) {
            nodeTypeMap.put(tmp.getId(), tmp.getType());
            nodeMap.put(tmp.getId(), tmp);
        }
        Map<Integer, List<SimNodePO>> swGroupMap = new HashMap<>();
        Map<Integer, Integer> swForwardLink = new HashMap<>();
        Map<Integer, Integer> swBackLink = new HashMap<>();
        Set<Integer> esSet = new HashSet<>();
        Integer firstSwitch = -1;
        for (SimLinkPO tmp : linkList) {
            if (nodeTypeMap.get(tmp.getFromPort()).equalsIgnoreCase(Constants.SWITCH)
                    && nodeTypeMap.get(tmp.getToPort()).equalsIgnoreCase(Constants.SWITCH)) {
                Integer from = tmp.getFromPort() < tmp.getToPort() ? tmp.getFromPort() : tmp.getToPort();
                Integer to = tmp.getFromPort() < tmp.getToPort() ? tmp.getToPort() : tmp.getFromPort();
                swForwardLink.put(from, to);
                swBackLink.put(to, from);
                if (-1 == firstSwitch) {
                    firstSwitch = tmp.getFromPort();
                }
            } else {
                if (nodeTypeMap.get(tmp.getFromPort()).equalsIgnoreCase("switch")) {
                    if (-1 == firstSwitch) {
                        firstSwitch = tmp.getFromPort();
                    }
                    List<SimNodePO> list = swGroupMap.get(tmp.getFromPort());
                    if (null == list) {
                        list = new ArrayList<>();
                        swGroupMap.put(tmp.getFromPort(), list);
                    }
                    if (esSet.add(tmp.getToPort())) {
                        list.add(nodeMap.get(tmp.getToPort()));
                    }
                }
                else {
                    List<SimNodePO> list = swGroupMap.get(tmp.getToPort());
                    if (null == list) {
                        list = new ArrayList<>();
                        swGroupMap.put(tmp.getToPort(), list);
                    }
                    if (esSet.add(tmp.getFromPort())) {
                        list.add(nodeMap.get(tmp.getFromPort()));
                    }
                }
            }
        }
        List<SimNodePO> swList = new LinkedList<>();
        Set<Integer> swSet = new HashSet<>();
        Integer swPoint = firstSwitch;
        while (null != swPoint && -1 != swPoint) {
            if (swSet.add(swPoint)) {
                swList.add(nodeMap.get(swPoint));
            }
            swPoint = swForwardLink.get(swPoint);
        }
        swPoint = firstSwitch;
        while (null != swPoint && -1 != swPoint) {
            if (swSet.add(swPoint)) {
                swList.add(0, nodeMap.get(swPoint));
            }
            swPoint = swBackLink.get(swPoint);
        }

        int i_es = 0;
        int i_sw = 0;
        int x_offset = 150;
        int interval = 150;
        for (SimNodePO tmp : swList) {
            i_sw++;
            tmp.setPosition(x_offset + interval, i_sw * interval);
            if (null != swGroupMap.get(tmp.getId())) {
                for (SimNodePO es : swGroupMap.get(tmp.getId())) {
                    i_es++;
                    es.setPosition(x_offset, i_es * interval);
                }
            }
        }
        /*int i_es = 0;
        int i_sw = 0;
        int interval = 150;
        for (SimNodePO tNode : nodeList) {
            int x = 150;
            int y = 0;
            if (tNode.getType().startsWith("Switch")) {
                i_sw++;
                x = x + interval;
                y = interval * i_sw;
            } else {
                i_es++;
                y = interval * i_es;
            }
            tNode.setPosition(x, y);
        }*/
    }
}
