package com.shforegoer.sim.service;

import com.google.gson.*;
import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.MatrixObjEntity;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.model.enums.PortBondEnum;
import com.shforegoer.sim.model.enums.SwitchModelEnum;
import com.shforegoer.sim.repo.*;
import com.shforegoer.sim.utils.BdkeJfxUtils;
import com.shforegoer.sim.utils.CommonToolUtil;
import com.shforegoer.sim.utils.ConfigUtils;
import com.shforegoer.sim.utils.FileUtils;
import com.shforegoer.sim.utils.IpAddressUtils;
import com.shforegoer.sim.utils.concurrent.EventProcessThreadPool;
import javafx.application.Platform;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * 仿真运行等服务
 */
public class SimulationService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(SimulationService.class);

    private static String resultFolder = System.getProperty("user.dir") + File.separator;
    private static String historyFolder = resultFolder + "sim" + File.separator;

    private static final Integer USTIMES = 1000000;    //转换时间单位，秒s->us微秒
    private static final Double PRECISION = 0.000000001;  //精度
    private static final Integer LOG_INSERT_BATCH = 2000;   //日志记录的批量条数
    private static final Integer LOG_FETCH_MAX = 180;  //仿真日志扫描最大次数

    private Integer gatewayAddr = 254;  //交换机间连线的各网关地址后缀，初始化254，依次减1

    private Integer simNodeId, simLinkId, simMsgId, simConfigId, simResultId, simMacId, simRouteId, simArpId;

    private Map<String, String> hwNameMap = new HashMap<>();  //key: 设备原名称; value: 转换名称(ES1、SW0...)
    private Map<String, String> hwIdxNameMap = new HashMap<>();  //反向映射

    private Map<String, String> msgNameMap = new HashMap<>(); //key: 应用名称#消息名称; value: 转换后名称(MSG_0001、MSG_0002...)
    private Map<String, String> msgIdNameMap = new HashMap<>(); //反向映射

    private HardwareService hdService = new HardwareService();

    private ThreadPoolExecutor batchMsgHandleThreadPool = new EventProcessThreadPool(0, 100, 10);

    private SimulationDaoImpl simMgrDao;

    private HardwareMgrDaoImpl hdMgrDao;

    private AppMgrDaoImpl appMgrDao;

    private MessageMgrDaoImpl msgMgrDao;

    private ConfigurationMgrDaoImpl configMgrDao;

    private FaultDaoImpl faultDao;

    private HwTableDaoImpl hwTableDao;

    private Integer duration;

    public SimulationService() {
        this.setIcdMgrDao(this.context.getBean(ICDMgrDaoImpl.class));
        this.simMgrDao = this.context.getBean(SimulationDaoImpl.class);
        this.hdMgrDao = this.context.getBean(HardwareMgrDaoImpl.class);
        this.appMgrDao = this.context.getBean(AppMgrDaoImpl.class);
        this.msgMgrDao = this.context.getBean(MessageMgrDaoImpl.class);
        this.configMgrDao = this.context.getBean(ConfigurationMgrDaoImpl.class);
        this.faultDao = this.context.getBean(FaultDaoImpl.class);
        this.hwTableDao = this.context.getBean(HwTableDaoImpl.class);
        if (StringUtils.isNotEmpty(ConfigUtils.getConfigValue("workPath"))) {
            resultFolder = ConfigUtils.getConfigValue("workPath");
            historyFolder = resultFolder + "sim" + File.separator;
        }
    }

    public void onClose() {
        batchMsgHandleThreadPool.shutdownNow();
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getDuration() {
        return this.duration;
    }

    public List<ExecutionPO> findAllExecutions() {
        List<ExecutionPO> result = new ArrayList<>();
        try {
            result = this.simMgrDao.selectAllExecutions();
        } catch (SQLException se) {
            Log.error("SimulationService findAllExecutions SQL error.", se);
        }
        return result;
    }

    public ExecutionPO findExecutionById(Integer id) {
        try {
            List<ExecutionPO> list = this.simMgrDao.selectExecutionById(id);
            if (CollectionUtils.isNotEmpty(list)) {
                return list.get(0);
            }
        } catch (SQLException se) {
            Log.error("SimulationService findExecutionById SQL error.", se);
        }
        return null;
    }

    /**
     * 生成执行记录
     * @return
     */
    public ExecutionPO startExecution() {
        hwNameMap.clear();
        hwIdxNameMap.clear();
        String timestamp = CommonToolUtil.getDatetime();
//        String simName = "SIM_DU" + duration + "_" + timestamp;
        String simName = "工程_(" + duration + ")_" + timestamp;
        ExecutionPO newExe = new ExecutionPO(simName, timestamp, duration, "", "");
        try {
            Integer id = this.simMgrDao.insertExecution(newExe);
            newExe.setId(id);
        } catch (SQLException se) {
            Log.error("SimulationService startExecution SQL error.", se);
        }
        return newExe;
    }

    /**
     * 删除执行记录
     * @return
     */
    public void cancelExecution(Integer exeId) {
        try {
            this.simMgrDao.deleteExecutionById(exeId);
        } catch (SQLException se) {
            Log.error("SimulationService cancelExecution SQL error.", se);
        }
    }

    /**
     * 生成仿真数据记录及XML拓扑文件
     * @param exec
     * @param xmlName
     */
    public String generateXMLTopo(ExecutionPO exec, String xmlName) {
        try {
            List<HardwarePO> hardwareList = hdMgrDao.findAllHardwares(1);
            List<SimNodePO> nodeList = new ArrayList<>();
            if (this.simNodeId == null) {
                this.simNodeId = this.simMgrDao.getMaxNodeEntityId();
                this.simNodeId++;
            }
            if (this.simLinkId == null) {
                this.simLinkId = this.simMgrDao.getMaxLinkEntityId();
                this.simLinkId++;
            }
            if (this.simMsgId == null) {
                this.simMsgId = this.simMgrDao.getMaxMessageEntityId();
                this.simMsgId++;
            }
            if (this.simConfigId == null) {
                this.simConfigId = this.simMgrDao.getMaxConfigEntityId();
                this.simConfigId++;
            }
            // 去掉没有链接到拓扑的设备
            Set<String> dlinkedHwSet = new HashSet<>(); //连接两个端口的设备名称集合
            Iterator<HardwarePO> it = hardwareList.iterator();
            while (it.hasNext()) {
                HardwarePO item = it.next();
                List<HardwarePortPO> ports = this.hdMgrDao.findAllPortsByHardware(item.getId());
                int linked = 0;
                for (HardwarePortPO tmp : ports) {
                    if (StringUtils.isNotEmpty(tmp.getLinkedHwName())) {
                        linked++;
                        if (linked > 1) {
                            dlinkedHwSet.add(item.getName());
                            break;
                        }
                    }
                }
                if (0 == linked) {
                    it.remove();
                }
            }
            // OPNET对中文支持不好，为了兼容中文名称，建立设备名称双向映射表
            int esIndex = 0, swIndex = 0;
            for (HardwarePO item : hardwareList) {
                if (MatrixObjEntity.isEndSystem(item.getType())) {
                    hwNameMap.put(item.getName(), "ES" + esIndex);
                    hwIdxNameMap.put("ES" + esIndex, item.getName());
                    item.setName("ES" + esIndex);
                    esIndex++;
                } else {
                    hwNameMap.put(item.getName(), "SW" + swIndex);
                    hwIdxNameMap.put("SW" + swIndex, item.getName());
                    item.setName("SW" + swIndex);
                    swIndex++;
                }
            }

            Map<String, Integer> nodeNameIdMap = new HashMap<>();
            Map<String, Integer> nodeNameDBIdMap = new HashMap<>();
            Map<String, String> nodeNameTypeMap = new HashMap<>();
            int esNum = 0;
            for (HardwarePO item : hardwareList) {
                int id = simNodeId++;
                nodeList.add(new SimNodePO(id, item.getName(), CommonToolUtil.hdTypeToModel(item.getHwType()), exec.getId()));
                nodeNameIdMap.put(item.getName(), id);
                nodeNameDBIdMap.put(item.getName(), item.getId());
                nodeNameTypeMap.put(item.getName(), item.getType());
                if (MatrixObjEntity.isEndSystem(item.getType())) {
                    esNum++;
                }
            }
            exec.setNotes("" + (hardwareList.size() * 3 - esNum));  //在备注中记录最后将生成的转发表数量

            List<SimLinkPO> linkList = new ArrayList<>();
            Set<String> linkSet = new HashSet<>();
            for (HardwarePO item : hardwareList) {
                List<HardwarePortPO> ports = this.hdMgrDao.findAllPortsByHardware(item.getId());
                for (HardwarePortPO port : ports) {
                    if (StringUtils.isNotEmpty(port.getLinkedHwName())) {
                        String fromNode = item.getName();
                        Integer fromPort = port.getPortIndex();
                        String toNode = hwNameMap.get(port.getLinkedHwName());
                        Integer toPort = this.findPortIndexByHwIdAndPort(nodeNameDBIdMap.get(toNode), port.getLinkedHwPort());
                        Integer speed = Integer.valueOf(port.getSpeed());
                        //防止重复链路
                        if (linkSet.add(makeLinkKey(fromNode, fromPort, toNode, toPort, nodeNameIdMap))) {
                            linkList.add(new SimLinkPO(simLinkId++, fromNode, fromPort, toNode, toPort, speed, exec.getId()));
                        }
                    }
                }
            }

            Document doc = DocumentHelper.createDocument();
            Element root = doc.addElement("network").addAttribute("locale", "C").addAttribute("version","1.6")
                    .addAttribute("attribute_processing", "explicit");
            Element subnet = root.addElement("subnet").addAttribute("name","Logical Network");
            root.addElement("attr").addAttribute("name","x position").addAttribute("value","0.0");
            root.addElement("attr").addAttribute("name","y position").addAttribute("value","0.0");
            root.addElement("attr").addAttribute("name","x span").addAttribute("value","360");
            root.addElement("attr").addAttribute("name","y span").addAttribute("value","180");
            root.addElement("characteristic").addAttribute("name","units").addAttribute("value","Degrees");
            Element rootView = root.addElement("view-props");
            rootView.addElement("attr").addAttribute("name", "map").addAttribute("value", "world");
            rootView.addElement("attr").addAttribute("name", "current view").addAttribute("value", "Default View");
            rootView.addElement("attr").addAttribute("name", "view mode").addAttribute("value", "geographic");

            int i_es = 0;
            int i_sw = 0;
            Map<String, Pair<Integer, Integer>> positionMap = new HashMap<>();
            for (SimNodePO tNode : nodeList) {
                int x = 25;
                int y = 0;
                String iconName = "wkstn";
                String tooltip = "Ethernet EndSystem";
                if (tNode.getType().contains("switch")) {
                    i_sw++;
                    x = x + 20;
                    y = 20 * i_sw;
                    iconName = "rs_cs_5000";
                    tooltip = "Ethernet Switch";
                } else {
                    i_es++;
                    y = 20 * i_es;
                }
                positionMap.put(tNode.getName(), new ImmutablePair<>(x, y));
                Element node = subnet.addElement("node").addAttribute("name", tNode.getName())
                        .addAttribute("model", tNode.getType()).addAttribute("ignore_questions", "true")
                        .addAttribute("min_match_score","strict matching");
                node.addElement("attr").addAttribute("name","x position").addAttribute("value",""+x);
                node.addElement("attr").addAttribute("name","y position").addAttribute("value",""+y);

                node.addElement("attr").addAttribute("name","icon name").addAttribute("value",iconName);
                node.addElement("attr").addAttribute("name","tooltip").addAttribute("value",tooltip);
                node.addElement("attr").addAttribute("name","doc file").addAttribute("value","");
                node.addElement("attr").addAttribute("name","label color").addAttribute("value","black");
            }
            // 添加Config配置节点
            Element node = subnet.addElement("node").addAttribute("name", "config")
                    .addAttribute("model", "minecraft_config").addAttribute("ignore_questions", "true")
                    .addAttribute("min_match_score","strict matching");
            node.addElement("attr").addAttribute("name","x position").addAttribute("value","80");
            node.addElement("attr").addAttribute("name","y position").addAttribute("value","20");
            node.addElement("attr").addAttribute("name","icon name").addAttribute("value","fixed_comm");
            node.addElement("attr").addAttribute("name","tooltip").addAttribute("value", "");
            node.addElement("attr").addAttribute("name","doc file").addAttribute("value","");
            node.addElement("attr").addAttribute("name","label color").addAttribute("value","black");
            node.addElement("attr").addAttribute("name","config.app_json_path").addAttribute("value", "");

            for (SimLinkPO tLink : linkList) {
                Element link = subnet.addElement("link").addAttribute("name", tLink.getFromNode() + " <-> " + tLink.getToNode())
                        .addAttribute("model", CommonToolUtil.speedToModel(tLink.getSpeed())).addAttribute("class","duplex")
                        .addAttribute("srcNode",tLink.getFromNode()).addAttribute("destNode",tLink.getToNode());
                link.addElement("attr").addAttribute("name", "transmitter a")
                        .addAttribute("value",tLink.getFromNode() + this.getOpnetPort(nodeNameTypeMap, tLink.getFromNode(), "tx", tLink.getFromPort()));
                link.addElement("attr").addAttribute("name", "receiver a")
                        .addAttribute("value",tLink.getFromNode() + this.getOpnetPort(nodeNameTypeMap, tLink.getFromNode(), "rx", tLink.getFromPort()));
                link.addElement("attr").addAttribute("name", "transmitter b")
                        .addAttribute("value",tLink.getToNode() + this.getOpnetPort(nodeNameTypeMap, tLink.getToNode(), "tx", tLink.getToPort()));
                link.addElement("attr").addAttribute("name", "receiver b")
                        .addAttribute("value",tLink.getToNode() + this.getOpnetPort(nodeNameTypeMap, tLink.getToNode(), "rx", tLink.getToPort()));
                link.addElement("attr").addAttribute("name", "doc file").addAttribute("value","");
                link.addElement("attr").addAttribute("name", "tooltip").addAttribute("value","Ethernet Link");
                link.addElement("attr").addAttribute("name", "color").addAttribute("value","#850000");
                link.addElement("attr").addAttribute("name", "line style").addAttribute("value","solid");
                link.addElement("attr").addAttribute("name", "symbol").addAttribute("value","none");
                link.addElement("attr").addAttribute("name", "thickness").addAttribute("value","1");
                link.addElement("attr").addAttribute("name", "polyline.count").addAttribute("value","2");
                link.addElement("attr").addAttribute("name", "polyline [0].x").addAttribute("value", ""+positionMap.get(tLink.getFromNode()).getLeft());
                link.addElement("attr").addAttribute("name", "polyline [0].y").addAttribute("value",""+positionMap.get(tLink.getFromNode()).getRight());
                link.addElement("attr").addAttribute("name", "polyline [1].x").addAttribute("value",""+positionMap.get(tLink.getToNode()).getLeft());
                link.addElement("attr").addAttribute("name", "polyline [1].y").addAttribute("value",""+positionMap.get(tLink.getToNode()).getRight());
            }
            subnet.addElement("attr").addAttribute("name", "x position").addAttribute("value", "0.0");
            subnet.addElement("attr").addAttribute("name", "y position").addAttribute("value", "0.0");
            subnet.addElement("attr").addAttribute("name", "x span").addAttribute("value", "0.00089831528423");
            subnet.addElement("attr").addAttribute("name", "y span").addAttribute("value", "0.00089831528412");
            subnet.addElement("characteristic").addAttribute("name","units").addAttribute("value","Meters");
            Element subnetView = subnet.addElement("view-props");
            subnetView.addElement("attr").addAttribute("name", "resolution").addAttribute("value", "6");
            subnetView.addElement("attr").addAttribute("name", "ul x").addAttribute("value", "0");
            subnetView.addElement("attr").addAttribute("name", "ul y").addAttribute("value", "0");
            subnetView.addElement("attr").addAttribute("name", "lr x").addAttribute("value", "100");
            subnetView.addElement("attr").addAttribute("name", "lr y").addAttribute("value", "100");
            subnetView.addElement("attr").addAttribute("name", "map").addAttribute("value", "Logical");
            subnetView.addElement("attr").addAttribute("name", "current view").addAttribute("value", "Default View");
            subnetView.addElement("attr").addAttribute("name", "view mode").addAttribute("value", "geographic");

            OutputFormat format = new OutputFormat();
            format.setIndentSize(2);
            format.setNewlines(true);
            format.setTrimText(true);
            format.setPadText(true);
            format.setNewLineAfterDeclaration(false);
            XMLWriter writer = new XMLWriter(new FileOutputStream(new File(resultFolder + xmlName)), format);
            writer.write(doc);

            for (SimNodePO n : nodeList) {
                n.setName(hwIdxNameMap.get(n.getName()));
            }
            this.simMgrDao.insertNodeEntities(nodeList);
            for (SimLinkPO l : linkList) {
                l.setFromNode(hwIdxNameMap.get(l.getFromNode()));
                l.setToNode(hwIdxNameMap.get(l.getToNode()));
            }
            this.simMgrDao.insertLinkEntities(linkList);
            for (SimLinkPO l : linkList) {
                l.setFromNode(hwNameMap.get(l.getFromNode()));
                l.setToNode(hwNameMap.get(l.getToNode()));
            }
            // generate GDF file
            buildGdfJson(exec, hardwareList, linkList, dlinkedHwSet);
        } catch (SimulationException sie) {
            return sie.getErrCause();
        } catch (SQLException se) {
            Log.error("SimulationService generateXMLTopo SQL error.", se);
        } catch (IOException ie) {
            Log.error("SimulationService generateXMLTopo IO error.", ie);
        } catch (Exception e) {
            Log.error("SimulationService generateXMLTopo error.", e);
        }
        return null;
    }

    /**
     * 生成仿真拓扑的配套gdf属性文件
     */
    private void buildGdfJson(ExecutionPO exec, List<HardwarePO> hwList, List<SimLinkPO> linkList, Set<String> dlinkedHwSet) throws Exception {
        JsonObject root = new JsonObject();
        JsonArray esArray = new JsonArray();
        JsonArray swArray = new JsonArray();
        JsonArray nodeArray = new JsonArray();
        root.add("EndSystem", esArray);
        root.add("Switch", swArray);
        root.add("Nodes", nodeArray);

        Set<String> linkedPortSet = new HashSet<>();
        for (SimLinkPO row : linkList) {
            linkedPortSet.add(row.getFromNode() + "-" + row.getFromPort());
            linkedPortSet.add(row.getToNode() + "-" + row.getToPort());
        }

        IpAddressUtils ipUtil = new IpAddressUtils();   // IP地址管理器
        Map<String, Pair<Integer, Integer>> hwSwitchMap = new HashMap<>();  // 终端switch模块两个配置
        Set<String> switchSet = new HashSet<>();    //所有交换机集合
        List<HardwarePO> hardwareList = hwList.stream()
                .sorted(Comparator.comparing(HardwarePO::getType).thenComparing(HardwarePO::getName))
                .collect(Collectors.toList());
        for (HardwarePO hd : hardwareList) {
            if (Constants.SWITCH.equalsIgnoreCase(hd.getType())) {
                switchSet.add(hd.getName());
            }
        }

        List<ApplicationPO> allApps = this.appMgrDao.findAllApplications();
        Map<String, String> appIpMap = new HashMap<>();  //所有application的名称-IP地址映射，供后续校验消息目的IP
        for (ApplicationPO tmp : allApps) {
            if (CommonToolUtil.isValidIP(tmp.getIpAddress())) {
                appIpMap.put(tmp.getName(), tmp.getIpAddress());
            }
        }
        StringBuilder errorMsg = new StringBuilder();

        List<SimConfigPO> configList = new ArrayList<>();
        Map<String, String> hwPrioMap = new HashMap<>();
        gatewayAddr = 254;
        int switchIndex = 1;
        int msgIndex = 0;
        Map<String, String> hwPortVlanMap = new HashMap<>();  //设备端口-VLAN映射表
        for (HardwarePO hd : hardwareList) {
            if (Constants.ENDSYSTEM.equalsIgnoreCase(hd.getType())) {
                JsonObject esObj = new JsonObject();
                esArray.add(esObj);
                esObj.addProperty("Name", hd.getName());
                esObj.addProperty("Status", CommonToolUtil.transformString(hd.getStatus().toString()));
                List<HardwareConfigPO> configs = this.hdMgrDao.selectConfigsByHardware(hd.getId());
                Map<String, String> map = new HashMap<>();
                for (HardwareConfigPO po : configs) {
                    map.put(po.getParam(), po.getValue());
                }
                JsonArray cpuArray = new JsonArray();
                esObj.add("CPUS", cpuArray);
                Integer cpuNum = MapUtils.getInteger(map,"CPUNum", 0);
                for (int i = 0; i < cpuNum; i++) {
                    JsonObject cpuObj = new JsonObject();
                    cpuArray.add(cpuObj);
                    cpuObj.addProperty("Name", MapUtils.getString(map,"CPU#"+i+"_Name", ""));
                    cpuObj.addProperty("Core", MapUtils.getInteger(map,"CPU#"+i+"_Core", 1));
                    cpuObj.addProperty("Mac", MapUtils.getString(map,"CPU#"+i+"_Mac", ""));
                }

                if (dlinkedHwSet.contains(hwIdxNameMap.get(hd.getName()))) {
                    String mode = MapUtils.getString(map,"mode", PortBondEnum.M0.getName());
                    String code = PortBondEnum.getCodeByName(mode);
                    esObj.addProperty("PortBond", StringUtils.isEmpty(code) ? 1 : (Integer.valueOf(code)+1));
                } else {
                    esObj.addProperty("PortBond", 0);
                }

                //PCIE相关参数
                esObj.addProperty("PCIEPeriod", MapUtils.getInteger(map,"pcieperiod", 100));
                esObj.addProperty("PCIEDepth", MapUtils.getInteger(map,"pciedepth", 1000));

                JsonObject rdmaObj = new JsonObject();
                rdmaObj.addProperty("MaxSQwqe", MapUtils.getInteger(map,"maxsqwqe", 1000));
                rdmaObj.addProperty("MaxRQwqe", MapUtils.getInteger(map,"maxrqwqe", 1000));
                rdmaObj.addProperty("MaxCQwqe", MapUtils.getInteger(map,"maxcqwqe", 1000));
                //将RDMA的队列深度配置统一到NICQueue的队列深度配置名称来：depth0~depth3
                map.put("depth2", MapUtils.getString(map,"maxsqwqe", "1000"));
                esObj.add("RDMA", rdmaObj);

                JsonArray nicArray = new JsonArray();
                esObj.add("NICQueues", nicArray);
                JsonObject nicObj0 = new JsonObject();
                nicArray.add(nicObj0);
                nicObj0.addProperty("ID", "0");
                nicObj0.addProperty("Depth", MapUtils.getInteger(map,"depth0", 1000));
                nicObj0.addProperty("MaxBandwidth", MapUtils.getInteger(map,"maxbandwidth0", 1000));
                JsonObject nicObj1 = new JsonObject();
                nicArray.add(nicObj1);
                nicObj1.addProperty("ID", "1");
                nicObj1.addProperty("Depth", MapUtils.getInteger(map,"depth1", 1000));
                nicObj1.addProperty("MaxBandwidth", MapUtils.getInteger(map,"maxbandwidth1", 1000));
                JsonObject nicObj2 = new JsonObject();
                nicArray.add(nicObj2);
                nicObj2.addProperty("ID", "3");
                nicObj2.addProperty("Depth", MapUtils.getInteger(map,"depth3", 1000));
                nicObj2.addProperty("MaxBandwidth", MapUtils.getInteger(map,"maxbandwidth3", 1000));

                Integer arbiterprio = MapUtils.getInteger(map,"arbiterprio", 0);
                Integer congestdrop = MapUtils.getInteger(map,"congestdrop", 0);
                Pair<Integer, Integer> switchConf = new ImmutablePair<>(arbiterprio, congestdrop);
                hwSwitchMap.put(hd.getName(), switchConf);
                JsonObject switchObj = new JsonObject();
                switchObj.addProperty("MsgRecycle", "Inside");  //消息回环模式：内部switch模块回环Inside/外部交换机回环Outside
                switchObj.addProperty("arbiter_prio_reg", arbiterprio);
                switchObj.addProperty("congest_drop_reg", congestdrop);
                esObj.add("switch", switchObj);

                String prioMap = MapUtils.getString(map,"priority", "00112233");
                hwPrioMap.put(hd.getName(), prioMap);
                String pfcSetting = MapUtils.getString(map,"pfc", "0000");
                Integer[] thhigh = {0,0,0,0,0,0,0,0};
                Integer[] thlow = {0,0,0,0,0,0,0,0};
                Integer opnetLfc = MapUtils.getInteger(map,"lfc", 1);
                String opnetPfc = "00000000";
                if (1 == opnetLfc) {
                    Integer dep = this.getAllDepth(prioMap, map);
                    thhigh[0] = Math.round(dep * MapUtils.getFloat(map,"lfcthh", 0.7f));
                    thlow[0] = Math.round(dep * MapUtils.getFloat(map,"lfcthl", 0.5f));
                } else {
                    opnetPfc = this.transformPfc4to8(prioMap, pfcSetting, map, thhigh, thlow);
                }

                JsonObject flowObj = new JsonObject();
                esObj.add("FlowControl", flowObj);
                flowObj.addProperty("LFC", opnetLfc);
                flowObj.addProperty("PFC", opnetPfc);
                flowObj.addProperty("PFCType", MapUtils.getString(map,"pfctype", "VLAN-Based"));
                flowObj.addProperty("LFCTHH", thhigh[0]);
                flowObj.addProperty("LFCTHL", thlow[0]);
                flowObj.addProperty("PFCTHH0", thhigh[0]);
                flowObj.addProperty("PFCTHL0", thlow[0]);
                flowObj.addProperty("PFCTHH1", thhigh[1]);
                flowObj.addProperty("PFCTHL1", thlow[1]);
                flowObj.addProperty("PFCTHH2", thhigh[2]);
                flowObj.addProperty("PFCTHL2", thlow[2]);
                flowObj.addProperty("PFCTHH3", thhigh[3]);
                flowObj.addProperty("PFCTHL3", thlow[3]);
                flowObj.addProperty("PFCTHH4", thhigh[4]);
                flowObj.addProperty("PFCTHL4", thlow[4]);
                flowObj.addProperty("PFCTHH5", thhigh[5]);
                flowObj.addProperty("PFCTHL5", thlow[5]);
                flowObj.addProperty("PFCTHH6", thhigh[6]);
                flowObj.addProperty("PFCTHL6", thlow[6]);
                flowObj.addProperty("PFCTHH7", thhigh[7]);
                flowObj.addProperty("PFCTHL7", thlow[7]);
                SimConfigPO tmpConfig = new SimConfigPO(simConfigId++, hd.getType(), hwIdxNameMap.get(hd.getName()), "",
                        MapUtils.getInteger(map,"lfc", 1),
                        MapUtils.getString(map,"pfc", "0000"),
                        MapUtils.getString(map,"pfctype", "VLAN-Based"),
                        MapUtils.getFloat(map,"lfcthh", 0.70f),
                        MapUtils.getFloat(map,"lfcthl", 0.50f),
                        MapUtils.getFloat(map,"pfcthh0", 0.70f),
                        MapUtils.getFloat(map,"pfcthl0", 0.50f),
                        MapUtils.getFloat(map,"pfcthh1", 0.70f),
                        MapUtils.getFloat(map,"pfcthl1", 0.50f),
                        MapUtils.getFloat(map,"pfcthh2", 0.70f),
                        MapUtils.getFloat(map,"pfcthl2", 0.50f),
                        MapUtils.getFloat(map,"pfcthh3", 0.70f),
                        MapUtils.getFloat(map,"pfcthl3", 0.50f),
                        MapUtils.getInteger(map,"mode", 0),
                        MapUtils.getString(map,"priority", "00112233"),
                        exec.getId());
                configList.add(tmpConfig);

                esObj.addProperty("Priority", prioMap);

                JsonObject ptpObj = new JsonObject();
                esObj.add("PTP", ptpObj);
                ptpObj.addProperty("Mode", MapUtils.getString(map,"ptpmode", ""));
                ptpObj.addProperty("Period", MapUtils.getInteger(map,"ptpperiod", 100));
                ptpObj.addProperty("Accuracy", MapUtils.getFloat(map,"ptpaccuracy", 1.0f));

                JsonArray appArray = new JsonArray();
                esObj.add("Application", appArray);
                List<ApplicationPO> appList = this.appMgrDao.findAllAppsByHardware(hwIdxNameMap.get(hd.getName()));
                List<SimMessagePO> messageList = new ArrayList<>();
                for (ApplicationPO app : appList) {
                    JsonObject appObj = new JsonObject();
                    appArray.add(appObj);
                    appObj.addProperty("AppID", app.getGuid());
                    appObj.addProperty("Name", app.getName());
                    appObj.addProperty("Hardware", hwNameMap.get(app.getHardware()));
                    appObj.addProperty("CPU", app.getCpu());
                    appObj.addProperty("Core", app.getCore());
                    appObj.addProperty("PartitionId", app.getPartitionId());
                    appObj.addProperty("IpAddress", app.getIpAddress());
                    appObj.addProperty("MacAddress", app.getMacAddress());

                    JsonArray msgArray = new JsonArray();
                    appObj.add("Message", msgArray);
                    List<MessagePO> msgList = this.msgMgrDao.findMessagesByAppId(app.getId());
                    Map<String, List<MessagePO>> groupMap = msgList.stream().collect(Collectors.groupingBy(MessagePO::getName));
                    for (Map.Entry<String, List<MessagePO>> entry : groupMap.entrySet()) {
                        List<MessagePO> destList = entry.getValue();
                        MessagePO send = destList.get(0);
                        //过滤无接收终端的消息
                        if (StringUtils.isEmpty(send.getDestESName())) {
                            continue;
                        }
                        if ("RDMA".equalsIgnoreCase(send.getMsgType())) {
                            ipUtil.addRdmaIp(hd.getName(), app.getIpAddress());
                        } else {
                            //取第一个应用的IP作为终端的默认IP地址
                            ipUtil.addNicIp(hd.getName(), app.getIpAddress());
                        }
                        JsonObject msgObj = new JsonObject();
                        msgArray.add(msgObj);
                        String msgSeq = "MSG_" + (msgIndex++);
                        msgNameMap.put(app.getName()+"#"+send.getName(), msgSeq);
                        msgIdNameMap.put(msgSeq, app.getName()+"#"+send.getName());
                        msgObj.addProperty("MsgId", send.getGuid());
                        msgObj.addProperty("Name", msgSeq);
                        msgObj.addProperty("MsgType", send.getMsgType());
                        msgObj.addProperty("MsgSize", send.getMsgSize());
                        msgObj.addProperty("Period", send.getPeriod());
                        msgObj.addProperty("TransIntervalMin", send.getTransIntervalMin());
                        msgObj.addProperty("QPType", send.getQpType());
                        msgObj.addProperty("QPN", send.getQpn());
                        msgObj.addProperty("Priority", send.getPriority());
                        msgObj.addProperty("PortId", send.getPortId());
                        msgObj.addProperty("SendType", send.getSendType());
                        if (!"Broadcast".equalsIgnoreCase(send.getSendType())) {
                            JsonArray destArray = new JsonArray();
                            msgObj.add("MessageDest", destArray);
                            Set<String> destEsSet = new HashSet<>();
                            for (MessagePO dest : destList) {
                                //过滤相同目的终端的消息
                                if (!destEsSet.add(dest.getDestESName())) {
                                    continue;
                                }
                                //校验目的App和IP地址
                                String confIp = appIpMap.get(dest.getDestApp());
                                if (!dest.getDestIp().equals(confIp)) {
                                    errorMsg.append(send.getName()).append(" can not find application '").append(dest.getDestApp()).append("' in ").append(dest.getDestIp()).append("\n");
                                }

                                JsonObject destObj = new JsonObject();
                                destArray.add(destObj);
                                destObj.addProperty("Hardware", hwNameMap.get(dest.getDestESName()));
                                destObj.addProperty("CPU", dest.getDestCpu());
                                destObj.addProperty("Core", dest.getDestCore());
                                destObj.addProperty("PartitionId", dest.getDestPartition());
                                destObj.addProperty("QPN", dest.getDestQpn());
                                destObj.addProperty("IpAddress", dest.getDestIp());
                                destObj.addProperty("MacAddress", dest.getDestMac());
                                destObj.addProperty("PortId", Integer.valueOf(dest.getDestPort()));
                                destObj.addProperty("AppName", dest.getDestApp());
                                destObj.addProperty("RDMA_OPCODE", "RDMA_SEND");
                                if ("RDMA".equalsIgnoreCase(send.getMsgType())) {
                                    ipUtil.addRdmaIp(hwNameMap.get(dest.getDestESName()), dest.getDestIp());
                                } else {
                                    if (!dest.getDestIp().endsWith(".255")) {
                                        ipUtil.addNicIp(hwNameMap.get(dest.getDestESName()), dest.getDestIp());
                                    }
                                }

                                SimMessagePO msgTxPO = new SimMessagePO(simMsgId++, app.getHardware(), app.getCpu(),
                                        app.getCore(), app.getPartitionId(), app.getIpAddress(), dest.getPortId(),
                                        app.getName(), dest.getName(), dest.getMsgSize(), dest.getMsgType(), dest.getPeriod(),
                                        dest.getPriority(), "TX", dest.getDestApp(), exec.getId());
                                SimMessagePO msgRxPO = new SimMessagePO(simMsgId++, dest.getDestESName(), dest.getDestCpu(),
                                        dest.getDestCore(), dest.getDestPartition(), dest.getDestIp(), Integer.valueOf(dest.getDestPort()),
                                        dest.getDestApp(), dest.getName(), dest.getMsgSize(), dest.getMsgType(), dest.getPeriod(),
                                        dest.getPriority(), "RX", "", exec.getId());
                                messageList.add(msgTxPO);
                                messageList.add(msgRxPO);
                            }
                        }
                    }
                }
                this.simMgrDao.insertMessageEntities(messageList);

                //find Injection Fault
                esObj.add("Faults", this.buildInjectionFaults(hwIdxNameMap.get(hd.getName())));
            }
            else if (Constants.SWITCH.equalsIgnoreCase(hd.getType())) {
                JsonObject swObj = new JsonObject();
                swArray.add(swObj);
                swObj.addProperty("Name", hd.getName());
                swObj.addProperty("Status", CommonToolUtil.transformString(hd.getStatus().toString()));
                swObj.addProperty("HwType", hd.getHwType());
                swObj.addProperty("ACL", CommonToolUtil.transformBinary(hd.getAclEnable()));
                swObj.addProperty("ACLStartTime", ""+hd.getAclStartTime());
                swObj.addProperty("ACLEndTime", ""+hd.getAclEndTime());
                swObj.addProperty("LearnEnable", CommonToolUtil.transformBinary(hd.getLearnEnable()));

                List<HardwareConfigPO> configs = this.hdMgrDao.selectConfigsByHardware(hd.getId());
                Map<String, String> map = new HashMap<>();
                for (HardwareConfigPO po : configs) {
                    map.put(po.getParam(), po.getValue());
                }

                // 东土交换机QOS配置
                JsonObject qosObj = new JsonObject();
                swObj.add("QOSConfig", qosObj);
                qosObj.addProperty("IngressScheduleScheme", MapUtils.getString(map, "ingressschedulescheme", "SP"));
                qosObj.addProperty("EgressScheduleScheme", MapUtils.getString(map, "egressschedulescheme", "SP"));
                qosObj.addProperty("IngressPriorityQueueDepth1", MapUtils.getInteger(map, "ingresspriorityqueuedepth1", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth2", MapUtils.getInteger(map, "ingresspriorityqueuedepth2", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth3", MapUtils.getInteger(map, "ingresspriorityqueuedepth3", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth4", MapUtils.getInteger(map, "ingresspriorityqueuedepth4", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth5", MapUtils.getInteger(map, "ingresspriorityqueuedepth5", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth6", MapUtils.getInteger(map, "ingresspriorityqueuedepth6", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth7", MapUtils.getInteger(map, "ingresspriorityqueuedepth7", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueDepth8", MapUtils.getInteger(map, "ingresspriorityqueuedepth8", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth1", MapUtils.getInteger(map, "egresspriorityqueuedepth1", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth2", MapUtils.getInteger(map, "egresspriorityqueuedepth2", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth3", MapUtils.getInteger(map, "egresspriorityqueuedepth3", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth4", MapUtils.getInteger(map, "egresspriorityqueuedepth4", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth5", MapUtils.getInteger(map, "egresspriorityqueuedepth5", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth6", MapUtils.getInteger(map, "egresspriorityqueuedepth6", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth7", MapUtils.getInteger(map, "egresspriorityqueuedepth7", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("EgressPriorityQueueDepth8", MapUtils.getInteger(map, "egresspriorityqueuedepth8", Constants.DEFAULT_SW_QUEUE_DEPTH));
                qosObj.addProperty("IngressPriorityQueueCapacity", MapUtils.getInteger(map, "ingresspriorityqueuecapacity", 1000000)); //单位字节
                qosObj.addProperty("EgressPriorityQueueCapacity", MapUtils.getInteger(map, "egresspriorityqueuecapacity", 1000000)); //单位字节

                //盛科及自定义交换机HQOS配置
                JsonObject hqosObj = new JsonObject();
                swObj.add("HQOSConfig", hqosObj);
                hqosObj.addProperty("HqosMode", MapUtils.getInteger(map, "hqosmode", 0));
                hqosObj.addProperty("L4GroupNodeScheme", MapUtils.getString(map, "l4groupnodescheme", "SP"));
                hqosObj.addProperty("L4QueueGroupScheme", MapUtils.getString(map, "l4queuegroupscheme", "SP"));
                hqosObj.addProperty("L3NodeScheme", MapUtils.getString(map, "l3nodescheme", "SP"));
                hqosObj.addProperty("L2NodeScheme", MapUtils.getString(map, "l2nodescheme", "SP"));
                hqosObj.addProperty("L1NodeScheme", MapUtils.getString(map, "l1nodescheme", "SP"));
                hqosObj.addProperty("L0NodeScheme", MapUtils.getString(map, "l0nodescheme", "SP"));
                hqosObj.addProperty("PriorityQueueDepth1", MapUtils.getInteger(map, "priorityqueuedepth1", 1000));
                hqosObj.addProperty("PriorityQueueDepth2", MapUtils.getInteger(map, "priorityqueuedepth2", 1000));
                hqosObj.addProperty("PriorityQueueDepth3", MapUtils.getInteger(map, "priorityqueuedepth3", 1000));
                hqosObj.addProperty("PriorityQueueDepth4", MapUtils.getInteger(map, "priorityqueuedepth4", 1000));
                hqosObj.addProperty("PriorityQueueDepth5", MapUtils.getInteger(map, "priorityqueuedepth5", 1000));
                hqosObj.addProperty("CongestionControl", "TD");

                JsonArray portArray = new JsonArray();
                swObj.add("Port", portArray);
                List<HardwarePortPO> portList = this.hdMgrDao.findAllPortsByHardware(hd.getId());
                Map<String, List<String>> vlanHwMap = new HashMap<>();    //端口VLAN-所连设备名称映射表
                List<String> tmpVlanList = new ArrayList<>();
                for (HardwarePortPO port : portList) {
                    if (StringUtils.isNotBlank(port.getLinkedHwName()) && StringUtils.isNotBlank(port.getPvid()) && !port.getPvid().equals("1")) {
                        List<String> hList = vlanHwMap.get(port.getPvid());
                        if (null == hList) {
                            hList = new ArrayList<>();
                            vlanHwMap.put(port.getPvid(), hList);
                        }
                        hList.add(hwNameMap.get(port.getLinkedHwName()));
                    } else {
                        if (StringUtils.isNotBlank(port.getLinkedHwName())) {
                            if (switchSet.contains(hwNameMap.get(port.getLinkedHwName()))) {
                                String linkVlan = hwPortVlanMap.get(hd.getName()+"#"+port.getName());
                                if (StringUtils.isEmpty(linkVlan)) {
                                    linkVlan = "" + (100 + switchIndex);
                                    hwPortVlanMap.put(hd.getName()+"#"+port.getName(), linkVlan);
                                    hwPortVlanMap.put(hwNameMap.get(port.getLinkedHwName())+"#"+port.getLinkedHwPort(), linkVlan);
                                    switchIndex++;
                                }
                                port.setPvid(linkVlan);
                                port.setTrunkMode("ON");
                                tmpVlanList.add(port.getPvid());
                            } else {
                                port.setPvid("1");
                            }
                            List<String> hList = vlanHwMap.get(port.getPvid());
                            if (null == hList) {
                                hList = new ArrayList<>();
                                vlanHwMap.put(port.getPvid(), hList);
                            }
                            hList.add(hwNameMap.get(port.getLinkedHwName()));
                        }
                    }
                    JsonObject portObj = new JsonObject();
                    portArray.add(portObj);
                    portObj.addProperty("PortID", port.getPortIndex());
                    portObj.addProperty("Speed", Integer.valueOf(port.getSpeed()));
                    portObj.addProperty("ACLGroupList", port.getAclGroupList());
                    portObj.addProperty("VLANID", port.getPvid());
                    portObj.addProperty("TrunkMode", port.getTrunkMode());
                    portObj.addProperty("LFC", port.getLfc());

                    String prioMap = MapUtils.getString(hwPrioMap, port.getLinkedHwName(), "00112233");
                    String pfcSetting = CommonToolUtil.int2BinStr(port.getPfc());
                    Integer lfcThhigh = 0, lfcThlow = 0;
                    Integer[] thhigh = {0,0,0,0,0,0,0,0};
                    Integer[] thlow = {0,0,0,0,0,0,0,0};
                    map.put("pfcthh0", port.getPfcThh0().toString());
                    map.put("pfcthl0", port.getPfcThl0().toString());
                    map.put("pfcthh1", port.getPfcThh1().toString());
                    map.put("pfcthl1", port.getPfcThl1().toString());
                    map.put("pfcthh2", port.getPfcThh2().toString());
                    map.put("pfcthl2", port.getPfcThl2().toString());
                    map.put("pfcthh3", port.getPfcThh3().toString());
                    map.put("pfcthl3", port.getPfcThl3().toString());
                    String opnetPfc = "00000000";
                    Integer total = 0;
                    if (SwitchModelEnum.DT.getType().equalsIgnoreCase(hd.getHwType())) {
                        for (int i=0; i<8; i++) {
                            Integer egressDepth = MapUtils.getInteger(map, "egresspriorityqueuedepth"+(i+1), Constants.DEFAULT_SW_QUEUE_DEPTH);
                            total = total + egressDepth;
                            Float highPercent = MapUtils.getFloat(map,"pfcthh"+i, 0.7f);
                            thhigh[i] = Math.round(egressDepth * highPercent);
                            Float lowPercent = MapUtils.getFloat(map,"pfcthl"+i, 0.5f);
                            thlow[i] = Math.round(egressDepth * lowPercent);
                        }
                    } else {
                        Integer dep = MapUtils.getInteger(map,"depth0", 1000);
                        total = dep * 8;
                        opnetPfc = this.transformPfc4to8(prioMap, pfcSetting, map, thhigh, thlow);
                    }
                    if (1 == port.getLfc()) {
                        lfcThhigh = Math.round(total * port.getLfcThh());
                        lfcThlow = Math.round(total * port.getLfcThl());
                    } else {
                        opnetPfc = this.transformPfcSetting(prioMap, pfcSetting);
                    }

                    portObj.addProperty("PFC", opnetPfc);
                    portObj.addProperty("PFCType", port.getPfcType());
                    portObj.addProperty("LFCTHH", lfcThhigh);
                    portObj.addProperty("LFCTHL", lfcThlow);
                    portObj.addProperty("PFCTHH0", thhigh[0]);
                    portObj.addProperty("PFCTHL0", thlow[0]);
                    portObj.addProperty("PFCTHH1", thhigh[1]);
                    portObj.addProperty("PFCTHL1", thlow[1]);
                    portObj.addProperty("PFCTHH2", thhigh[2]);
                    portObj.addProperty("PFCTHL2", thlow[2]);
                    portObj.addProperty("PFCTHH3", thhigh[3]);
                    portObj.addProperty("PFCTHL3", thlow[3]);
                    portObj.addProperty("PFCTHH4", thhigh[4]);
                    portObj.addProperty("PFCTHL4", thlow[4]);
                    portObj.addProperty("PFCTHH5", thhigh[5]);
                    portObj.addProperty("PFCTHL5", thlow[5]);
                    portObj.addProperty("PFCTHH6", thhigh[6]);
                    portObj.addProperty("PFCTHL6", thlow[6]);
                    portObj.addProperty("PFCTHH7", thhigh[7]);
                    portObj.addProperty("PFCTHL7", thlow[7]);
                    portObj.addProperty("ECN", port.getEcn());
                    Integer ecnThh = 0, ecnThl = 0;
                    if (1 == port.getEcn()) {
                        Integer dep;
                        if (1 == port.getLfc()) {
                            dep = total;
                        } else {
                            dep = MapUtils.getInteger(map, "egresspriorityqueuedepth1", Constants.DEFAULT_SW_QUEUE_DEPTH);
                        }
                        ecnThh = Math.round(dep * port.getEcnThh());
                        ecnThl = Math.round(dep * port.getEcnThl());
                    }
                    portObj.addProperty("ECNTHH", ecnThh);
                    portObj.addProperty("ECNTHL", ecnThl);
                    JsonObject ptpObj = new JsonObject();
                    portObj.add("PTP", ptpObj);
                    ptpObj.addProperty("Mode", null == port.getPtpMode() ? "" : port.getPtpMode());
                    ptpObj.addProperty("Period", null == port.getPeriod() ? 100 : port.getPeriod());
                    ptpObj.addProperty("Accuracy", null == port.getAccuracy() ? 1.0f : port.getAccuracy());

                    String key = hd.getName() + "-" + port.getPortIndex();
                    if (linkedPortSet.contains(key)) {
                        SimConfigPO tmpConfig = new SimConfigPO(simConfigId++, hd.getType(), hwIdxNameMap.get(hd.getName()), port.getPortIndex().toString(),
                                port.getLfc(), CommonToolUtil.int2BinStr(port.getPfc()), port.getPfcType(), port.getLfcThh(),
                                port.getLfcThl(), port.getPfcThh0(), port.getPfcThl0(), port.getPfcThh1(), port.getPfcThl1(),
                                port.getPfcThh2(), port.getPfcThl2(), port.getPfcThh3(), port.getPfcThl3(), null,
                                null, exec.getId());
                        configList.add(tmpConfig);
                    }
                }

                JsonArray aclConfArray = new JsonArray();
                swObj.add("ACLConfig", aclConfArray);
                List<AclConfigPO> aclConfList = this.configMgrDao.selectAclConfigByHardware(hd.getId());
                Map<Integer, List<AclConfigPO>> groupMap = aclConfList.stream().collect(Collectors.groupingBy(AclConfigPO::getGroupId));
                for (Map.Entry<Integer, List<AclConfigPO>> entry : groupMap.entrySet()) {
                    JsonObject aclObj = new JsonObject();
                    aclConfArray.add(aclObj);
                    aclObj.addProperty("GroupIndex", entry.getKey());
                    JsonArray ruleArray = new JsonArray();
                    aclObj.add("Rule", ruleArray);
                    for (AclConfigPO tmp : entry.getValue()) {
                        JsonObject ruleObj = new JsonObject();
                        ruleArray.add(ruleObj);
                        ruleObj.addProperty("RuleID", tmp.getRuleId());
                        ruleObj.addProperty("Action", tmp.getAction());
                        ruleObj.addProperty("ProtocolType", tmp.getProtocolType());
                        ruleObj.addProperty("SrcAny", tmp.getSrcAny());
                        ruleObj.addProperty("DstAny", tmp.getDstAny());
                        ruleObj.addProperty("SrcIPAddr", tmp.getSrcIpAddr());
                        ruleObj.addProperty("DstIPAddr", tmp.getDstIpAddr());
                        ruleObj.addProperty("SrcIPWildcard", tmp.getSrcIpWildcard());
                        ruleObj.addProperty("DstIPWildcard", tmp.getDstIpWildcard());
                        ruleObj.addProperty("SrcPort", tmp.getSrcPort());
                        ruleObj.addProperty("DstPort", tmp.getDstPort());
                        ruleObj.addProperty("SrcMACAddress", tmp.getSrcMacAddress());
                        ruleObj.addProperty("DstMACAddress", tmp.getDstMacAddress());
                        ruleObj.addProperty("SrcMACMask", tmp.getSrcMacMask());
                        ruleObj.addProperty("DstMACMask", tmp.getDstMacMask());
                        ruleObj.addProperty("VLANID", tmp.getVlanId());
                    }
                }

                JsonArray mirrorConfArray = new JsonArray();
                swObj.add("MIRRORINGConfig", mirrorConfArray);
                List<MirrorConfigPO> mirrorConfList = this.configMgrDao.selectMirrorConfigByHardware(hd.getId());
                for (MirrorConfigPO tmp : mirrorConfList) {
                    JsonObject mirrorObj = new JsonObject();
                    mirrorConfArray.add(mirrorObj);
                    mirrorObj.addProperty("ID", tmp.getGroupId());
                    mirrorObj.addProperty("Type", tmp.getGroupType());
                    JsonObject monitorObj = new JsonObject();
                    mirrorObj.add("MIRRORING_MONITORPORT", monitorObj);
                    monitorObj.addProperty("ID", tmp.getMonitorId());
                    monitorObj.addProperty("Port", tmp.getMonitorPort());
                    JsonObject sourceObj = new JsonObject();
                    mirrorObj.add("MIRRORING_MONITORPORT", sourceObj);
                    sourceObj.addProperty("ID", tmp.getSourceId());
                    sourceObj.addProperty("PortID", tmp.getSourcePortId());
                    sourceObj.addProperty("Direction", tmp.getSourcePortDirection());
                    sourceObj.addProperty("VLANID", tmp.getSourcePortVlanId());
                }

                JsonObject vlanConfigObj = new JsonObject();
                swObj.add("VLANConfig", vlanConfigObj);
                vlanConfigObj.addProperty("VlanMode", hd.getVlanMode());
                JsonArray vlanSetArray = new JsonArray();
                vlanConfigObj.add("VLANSet", vlanSetArray);
                JsonArray macGroupSetArray = new JsonArray();
                vlanConfigObj.add("MacGroupSet", macGroupSetArray);
                List<VlanConfigPO> vlanConfList = this.configMgrDao.selectVlanConfigByHardware(hd.getId());
                boolean hasVlanOne = false;
                for (VlanConfigPO tmp : vlanConfList) {
                    if (tmp.getVlanId() == 1) {
                        hasVlanOne = true;
                    }
                    JsonObject vlanObj = new JsonObject();
                    vlanSetArray.add(vlanObj);
                    vlanObj.addProperty("VID", tmp.getVlanId());
                    vlanObj.addProperty("Name", tmp.getVlanName());
                    vlanObj.addProperty("State", CommonToolUtil.transformBinary(tmp.getState()));
                    vlanObj.addProperty("MacGroupIDList", "");
                }
                if (!hasVlanOne && vlanHwMap.containsKey("1")) {
                    JsonObject vlanObj = new JsonObject();
                    vlanSetArray.add(vlanObj);
                    vlanObj.addProperty("VID", 1);
                    vlanObj.addProperty("Name", "vlan_1");
                    vlanObj.addProperty("State", 1);
                    vlanObj.addProperty("MacGroupIDList", "");
                    VlanConfigPO vlanOne = new VlanConfigPO(null, 1, "vlan_1", null, null, null);
                    vlanConfList.add(vlanOne);
                }
                if (CollectionUtils.isNotEmpty(tmpVlanList)) {
                    for (String tvlan : tmpVlanList) {
                        JsonObject vlanObj = new JsonObject();
                        vlanSetArray.add(vlanObj);
                        vlanObj.addProperty("VID", Integer.valueOf(tvlan));
                        vlanObj.addProperty("Name", "vlan_" + tvlan);
                        vlanObj.addProperty("State", 1);
                        vlanObj.addProperty("MacGroupIDList", "");
                        VlanConfigPO vlan = new VlanConfigPO(null, Integer.valueOf(tvlan), "vlan_" + tvlan, null, null, null);
                        vlanConfList.add(vlan);
                    }
                }
                List<VlanMacGroupConfigPO> macGroupList = this.configMgrDao.selectVlanMacGroupByHardware(hd.getId());
                Map<Integer, List<VlanMacGroupConfigPO>> macGroupMap = macGroupList.stream().collect(Collectors.groupingBy(VlanMacGroupConfigPO::getGroupId));
                for (Map.Entry<Integer, List<VlanMacGroupConfigPO>> entry : macGroupMap.entrySet()) {
                    JsonObject groupObj = new JsonObject();
                    macGroupSetArray.add(groupObj);
                    groupObj.addProperty("GroupId", entry.getKey());
                    JsonArray macArray = new JsonArray();
                    groupObj.add("MacMask", macArray);
                    for (VlanMacGroupConfigPO tmp : entry.getValue()) {
                        JsonObject macObj = new JsonObject();
                        macArray.add(macObj);
                        macObj.addProperty("Mac", tmp.getMac());
                        macObj.addProperty("PrefixMask", tmp.getPrefixMask());
                    }
                }

                JsonArray vlanIntfArray = new JsonArray();
                swObj.add("VLANInterfaces", vlanIntfArray);

                for (VlanConfigPO tmp : vlanConfList) {
                    List<String> hws = vlanHwMap.get(tmp.getVlanId().toString());
                    if (CollectionUtils.isEmpty(hws)) {  //配置的VLAN未使用在端口上
                        continue;
                    }
                    String gateway = null;
                    for (String hw : hws) {
                        if (switchSet.contains(hw)) {   //交换机间的连线
                            gateway = "10.178." + tmp.getVlanId() + "." + gatewayAddr;
                            gatewayAddr--;
                        } else {
                            String ip = ipUtil.getOneIpByHwName(hw);
                            /*String ip = esIpMap.get(hw);
                            if (StringUtils.isEmpty(ip)) {  //连接的设备没有驻留以太网应用
                                ip = esRdmaIpMap.get(hw);   //继续查询是否驻留RDMA应用
                            }*/
                            if (StringUtils.isNotEmpty(ip)) {
                                gateway = ip.substring(0, ip.lastIndexOf(".")) + "." + gatewayAddr;
                                gatewayAddr--;
                            }
                        }
                        if (null != gateway) {
                            break;
                        }
                    }
                    if (null != gateway) {
                        JsonObject intfObj = new JsonObject();
                        vlanIntfArray.add(intfObj);
                        intfObj.addProperty("Name", tmp.getVlanName());
                        intfObj.addProperty("Address", gateway);
//                        intfObj.addProperty("SubnetMask", "255.0.0.0");
                        intfObj.addProperty("SubnetMask", CommonToolUtil.calculateSubnetMask(gateway));
                        intfObj.addProperty("VLANID", tmp.getVlanId());
                    }
                }

                //find Injection Faults
                swObj.add("Faults", this.buildInjectionFaults(hwIdxNameMap.get(hd.getName())));
            }
        }

        if (errorMsg.length() > 0) {
            throw new SimulationException(errorMsg.toString());
        }
        this.simMgrDao.insertConfigEntities(configList);

        /**
         * 生成Nodes信息，无论是否有驻留APP每个终端均需设置
         */
        for (HardwarePO hd : hardwareList) {
            if (Constants.ENDSYSTEM.equalsIgnoreCase(hd.getType())) {
                JsonObject nodeObj = new JsonObject();
                nodeArray.add(nodeObj);
                nodeObj.addProperty("Name", hd.getName());
                int ret = ipUtil.hasAppOnHw(hd.getName());
                if (0 == ret) {
                    String nicIp = ipUtil.getFreeIpByHwName(hd.getName());
                    this.fillNodeIPAddress(nodeObj, nicIp, "");
                } else if (1 == ret) {
                    String nicIp = ipUtil.getOneNicIpByHwName(hd.getName());
                    this.fillNodeIPAddress(nodeObj, nicIp, "");
                } else if (2 == ret) {
                    String nicIp = ipUtil.getFreeIpByHwName(hd.getName());
                    String rdmaIp = ipUtil.getOneRdmaIpByHwName(hd.getName());
                    this.fillNodeIPAddress(nodeObj, nicIp, rdmaIp);
                } else if (3 == ret) {
                    String nicIp = ipUtil.getOneNicIpByHwName(hd.getName());
                    String rdmaIp = ipUtil.getOneRdmaIpByHwName(hd.getName());
                    if (nicIp.equalsIgnoreCase(rdmaIp)) {
                        rdmaIp = ipUtil.getFreeIpByHwName(hd.getName());
                    }
                    this.fillNodeIPAddress(nodeObj, nicIp, rdmaIp);
                }
                Integer arbiter_prio = 0;
                Integer congest_drop = 0;
                if (null != hwSwitchMap.get(hd.getName())) {
                    arbiter_prio = hwSwitchMap.get(hd.getName()).getLeft();
                    congest_drop = hwSwitchMap.get(hd.getName()).getRight();
                }
                nodeObj.addProperty("arbiter_prio_reg", arbiter_prio);
                nodeObj.addProperty("congest_drop_reg", congest_drop);
            }
        }
        FileUtils.writeTxt(root.toString(), resultFolder + "simconfig.gdf");

        JsonObject mapping = new JsonObject();
        JsonObject hardwareMap = new JsonObject();
        mapping.add("Hardware", hardwareMap);
        for (Map.Entry<String, String> entry : hwNameMap.entrySet()) {
            hardwareMap.addProperty(entry.getKey(), entry.getValue());
        }
        JsonObject messageMap = new JsonObject();
        mapping.add("Message", messageMap);
        for (Map.Entry<String, String> entry : msgNameMap.entrySet()) {
            messageMap.addProperty(entry.getKey(), entry.getValue());
        }
        FileUtils.writeTxt(mapping.toString(), resultFolder + "hwNameMapping.txt");
    }

    /**
     * 根据配置的优先级映射，计算总队列长度
     * @param prioMap
     * @param map
     * @return
     */
    private Integer getAllDepth(String prioMap, Map<String, String> map) {
        Integer total = 0;
        for (int i=0; i<prioMap.length(); i++) {
            int userPrio = prioMap.charAt(i) - '0';
            total = total + MapUtils.getInteger(map,"depth" + userPrio, 1000);
        }
        return total;
    }

    private void fillNodeIPAddress(JsonObject nodeObj, String nicIp, String rdmaIp) {
        nodeObj.addProperty("IP", nicIp);
//        nodeObj.addProperty("SubMask", StringUtils.isEmpty(nicIp) ? "" : "255.0.0.0");
        nodeObj.addProperty("SubMask", CommonToolUtil.calculateSubnetMask(nicIp));
        nodeObj.addProperty("RDMA_IP", rdmaIp);
//        nodeObj.addProperty("SubMask_RDMA", StringUtils.isEmpty(rdmaIp) ? "" : "255.0.0.0");
        nodeObj.addProperty("SubMask_RDMA", CommonToolUtil.calculateSubnetMask(rdmaIp));
        nodeObj.addProperty("MAC", StringUtils.isEmpty(nicIp) ? "" : CommonToolUtil.generateMAC());
        nodeObj.addProperty("RDMA_MAC", StringUtils.isEmpty(rdmaIp) ? "" : CommonToolUtil.generateMAC());
    }

    private JsonArray buildInjectionFaults(String hardware) {
        JsonArray faultArray = new JsonArray();
        try {
            List<FaultPO> faultList = this.faultDao.findFaultsByHardware(hardware);
            for (FaultPO tmp : faultList) {
                JsonObject faultObj = new JsonObject();
                faultArray.add(faultObj);
                faultObj.addProperty("Type", tmp.getType());
                faultObj.addProperty("Name", tmp.getName());
                faultObj.addProperty("StartTime", tmp.getStartTime());
                faultObj.addProperty("Status", "ON");
            }
        } catch (Exception e) {
            Log.error("SimulationService buildInjectionFaults error.", e);
        }
        return faultArray;
    }

    /**
     * 根据配置的优先级映射，转换业务层4优先级到协议层8优先级队列
     * @param prioMap       优先级映射
     * @param pfcSetting    配置的业务4优先级
     * @param configMap
     * @return
     */
    private String transformPfc4to8(String prioMap, String pfcSetting, Map<String, String> configMap, Integer[] thhigh, Integer[] thlow) {
        StringBuilder pfcSim = new StringBuilder();
        for (int i=0; i<prioMap.length(); i++) {
            int userPrio = prioMap.charAt(i) - '0';
            Integer dep = MapUtils.getInteger(configMap,"depth"+userPrio, 1000);
            Float highPercent = MapUtils.getFloat(configMap,"pfcthh"+userPrio, 0.7f);
            thhigh[i] = Math.round(dep * highPercent);
            Float lowPercent = MapUtils.getFloat(configMap,"pfcthl"+userPrio, 0.5f);
            thlow[i] = Math.round(dep * lowPercent);
            if (pfcSetting.charAt(userPrio) == '0') {
                pfcSim.append("0");
            } else {
                pfcSim.append("1");
            }
        }
        return pfcSim.toString();
    }

    /**
     * 根据配置的优先级映射，转换4位PFC使能向量到8位
     * @param prioMap
     * @param pfcSetting
     * @return
     */
    private String transformPfcSetting(String prioMap, String pfcSetting) {
        StringBuilder pfcSim = new StringBuilder();
        for (int i=0; i<prioMap.length(); i++) {
            int userPrio = prioMap.charAt(i) - '0';
            if (pfcSetting.charAt(userPrio) == '0') {
                pfcSim.append("0");
            } else {
                pfcSim.append("1");
            }
        }
        return pfcSim.toString();
    }

    /**
     * 获取端口名称前缀，如hub_rx_或hub_rx_0_
     * 暂时兼容终端的名称格式(pr_, pt_)
     * direction取值: rx、tx
     */
    private String getOpnetPort(Map<String, String> nodeNameTypeMap, String nodeName, String direction, Integer portId) {
        String opnetPort = null;
        if (Constants.ENDSYSTEM.equals(nodeNameTypeMap.get(nodeName))) {
            opnetPort = ".p" + direction.substring(0,1) + "_" + portId;
        } else {
            if (portId<10) {
                opnetPort = ".eth_" + direction + "_0" + portId;
            } else {
                opnetPort = ".eth_" + direction + "_" + portId;
            }
        }
        return opnetPort;
    }

    /**
     * 仿真结果数据收集
     * @param exec  仿真执行实例
     * @param dir  数据所在目录
     * @return
     */
    public int collectSimResults(ExecutionPO exec, File dir, boolean interrupted) {
        try {
            File simFolder = new File(resultFolder);
            File[] mapFiles = null;
            if (null != dir) {
                simFolder = dir;
                File[] mappingFile = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().equalsIgnoreCase("hwNameMapping.txt"));
                if (null == mappingFile) {
                    Platform.runLater(() -> {
                        BdkeJfxUtils.showWarningAlert("Hardware name mapping file not exist.");
                    });
                    return -1;
                }
                for (File ff : mappingFile) {
                    String txt = FileUtils.readTxt(ff);
                    JsonObject mapping = new JsonParser().parse(txt).getAsJsonObject();
                    JsonObject hardwares = mapping.getAsJsonObject("Hardware");
                    JsonObject messages = mapping.getAsJsonObject("Message");
                    for (Map.Entry<String, JsonElement> en : hardwares.entrySet()) {
                        hwIdxNameMap.put(en.getValue().getAsString(), en.getKey());
                    }
                    for (Map.Entry<String, JsonElement> en : messages.entrySet()) {
                        msgIdNameMap.put(en.getValue().getAsString(), en.getKey());
                    }
                }
            } else {
                if (!interrupted) {
                    int fileNum = StringUtils.isNotEmpty(exec.getNotes()) ? Integer.valueOf(exec.getNotes()) : 0;
                    mapFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".json"));
                    int fetchNum = 0;
                    while ((null == mapFiles || mapFiles.length < fileNum) && fetchNum <= LOG_FETCH_MAX) {
                        fetchNum++;
                        Thread.sleep(1000);
                        mapFiles = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".json"));
                    }
                    if (fetchNum > LOG_FETCH_MAX) {
                        return -1;
                    }
                }
            }
            File[] files = simFolder.listFiles(pathname -> pathname.getName().toLowerCase().endsWith(".log"));
            List<File> orderSeq = this.sortFileSeq(files);
            Map<String, Integer> pauseMap = new HashMap<>();  //key为设备#端口#方向，value为帧数
            Map<String, Integer> dropMap = new HashMap<>();  //key为设备#端口，value为帧数
            Map<String, Integer> portTimeBacklogMap = new HashMap<>();  //key为设备#端口#时刻点，value为积压
            //获取广播消息
            List<MessagePO> broadMsgList = this.msgMgrDao.findBroadcastMessages();
            Set<String> broadMsgSet = new HashSet<>();
            if (CollectionUtils.isNotEmpty(broadMsgList)) {
                broadMsgSet = broadMsgList.stream().map(MessagePO::getName).collect(Collectors.toSet());
            }
            for (File tmp : orderSeq) {
                BufferedReader reader = new BufferedReader(new FileReader(tmp));
                String line;
                boolean start = false;
                if (tmp.getName().contains("bandwidth")) {
                    //端口带宽统计日志
                    Map<String, StatisticPortPO> tmpPortMap = new HashMap<>();
                    List<StatisticPortPO> portList = new ArrayList<>(LOG_INSERT_BATCH);
                    Map<String, String> portNameMap = new HashMap<>(100);
                    while (null != (line = reader.readLine())) {
                        if (start) {
                            StatisticPortPO statPortPO = this.parseBandwidthLine(line);
                            if (null != statPortPO) {
                                statPortPO.setExeId(exec.getId());
                                String portKey = String.format("%s#%s", statPortPO.getHardwareName(), statPortPO.getPortIndex());
                                String portName = portNameMap.get(portKey);
                                if (null == portName) {
                                    portNameMap.putAll(this.searchPortsByHwName(statPortPO.getHardwareName()));
                                    portName = portNameMap.get(portKey);
                                }
                                statPortPO.setPortName(portName);
                                String key = String.format("%s#%s#%s", statPortPO.getHardwareName(), statPortPO.getPortIndex(), statPortPO.getTimeStamp());
                                StatisticPortPO prevPO = tmpPortMap.get(key);
                                if (null != prevPO) {
                                    statPortPO.setSendPktNum(statPortPO.getSendPktNum() + prevPO.getSendPktNum());
                                    statPortPO.setRecvPktNum(statPortPO.getRecvPktNum() + prevPO.getRecvPktNum());
                                    statPortPO.setSendBandwidth(statPortPO.getSendBandwidth() + prevPO.getSendBandwidth());
                                    statPortPO.setRecvBandwidth(statPortPO.getRecvBandwidth() + prevPO.getRecvBandwidth());
                                    statPortPO.setBacklog(MapUtils.getInteger(portTimeBacklogMap, key, 0));
                                    String pkey = String.format("%s#%s#%s", statPortPO.getHardwareName(), statPortPO.getPortIndex(), "recv");
                                    statPortPO.setPauseNum(MapUtils.getInteger(pauseMap, pkey, 0));
                                    String dkey = String.format("%s#%s", statPortPO.getHardwareName(), statPortPO.getPortIndex());
                                    statPortPO.setDropNum(MapUtils.getInteger(dropMap, dkey, 0));
                                    portList.add(statPortPO);
                                    tmpPortMap.remove(key);
                                    if (portList.size() >= LOG_INSERT_BATCH) {
                                        this.simMgrDao.insertStatisticPorts(portList);
                                        portList.clear();
                                    }
                                } else {
                                    tmpPortMap.put(key, statPortPO);
                                }
                            }
                        } else if (line.trim().startsWith("----")) {
                            start = true;
                        }
                    }
                    this.simMgrDao.insertStatisticPorts(portList);
                }
                else if (tmp.getName().contains("backlog")) {
                    //端口队列积压日志
                    while (null != (line = reader.readLine())) {
                        if (start) {
                            SimBacklogPO backlogPO = this.parseBacklogLine(line);
                            if (null != backlogPO && backlogPO.getDirection().equals("send")) {
                                String key = String.format("%s#%d#%s", backlogPO.getName(), backlogPO.getPort(), CommonToolUtil.formatBound(backlogPO.getTime()));
                                portTimeBacklogMap.put(key, backlogPO.getLength());
                            }
                        } else if (line.trim().endsWith("hello")) {
                            start = true;
                        }
                    }
                }
                else {
                    //消息延迟统计日志
                    Map<String, List<StatisticMsgPO>> tmpMsgMap = new HashMap<>();
                    List<StatisticMsgPO> msgList = new ArrayList<>(LOG_INSERT_BATCH);
                    Map<String, Integer> msgCountMap = new HashMap<>();
                    while (null != (line = reader.readLine())) {
                        if (start) {
                            SimMsgResultPO simMsgPO = this.parseMsgDelayLine(line);
                            if (null == simMsgPO) {
                                SimResultPO simResPO = this.parseLine(line);
                                if (null != simResPO) {
                                    //pause帧等的处理
                                    if ("PAUSE".equals(simResPO.getMsgType())) {
                                        String key = String.format("%s#%d#%s", simResPO.getName(), simResPO.getPort(), simResPO.getDirection());
                                        Integer pauseNum = MapUtils.getInteger(pauseMap, key, 0);
                                        pauseMap.put(key, pauseNum + 1);
                                    }
                                    else if (Constants.LOGTYPE_DROP.equals(simResPO.getLogType())) {
                                        String key = String.format("%s#%d", simResPO.getName(), simResPO.getPort());
                                        Integer dropNum = MapUtils.getInteger(dropMap, key, 0);
                                        dropMap.put(key, dropNum + 1);
                                    }
                                    continue;
                                }
                            }
                            if (null != simMsgPO) {
                                String key = String.format("%s#%s#%s", simMsgPO.getMessage(), simMsgPO.getSequence(), simMsgPO.getRecvEs());
                                List<StatisticMsgPO> prevPOList = tmpMsgMap.get(key);
                                if ("end".equals(simMsgPO.getType())) {
                                    //接收端app打印消息
                                    if (CollectionUtils.isNotEmpty(prevPOList)) {
                                        StatisticMsgPO first = prevPOList.get(0);
                                        for (int i = 1; i < prevPOList.size(); i++) {
                                            StatisticMsgPO po = prevPOList.get(i);
                                            if (po.getSendSchDelay() - first.getSendSchDelay() > PRECISION) {
                                                first.setSendSchDelay(po.getSendSchDelay());
                                            }
                                            if (po.getSendBufDelay() - first.getSendBufDelay() > PRECISION) {
                                                first.setSendBufDelay(po.getSendBufDelay());
                                            }
                                            if (null != po.getSendPortDelay() && null != first.getSendPortDelay()
                                                    && (po.getSendPortDelay() - first.getSendPortDelay() > PRECISION)) {
                                                first.setSendPortDelay(po.getSendPortDelay());
                                            }
                                            if (null != po.getRecvPortDelay() && null != first.getRecvPortDelay()
                                                    && (po.getRecvPortDelay() - first.getRecvPortDelay() > PRECISION)) {
                                                first.setRecvPortDelay(po.getRecvPortDelay());
                                            }
                                            if (po.getRecvMacTime() - first.getRecvMacTime() < PRECISION) {
                                                first.setRecvMacTime(po.getRecvMacTime());
                                            }
                                        }
                                        first.setSwitchDelay(new Gson().toJson(first.getSwitchMaxDelay()));
                                        first.setRecvAppDelay(calculateDelay(first.getRecvMacTime(), simMsgPO.getAppRecvTime()));
                                        first.setEnd2endDelay(calculateDelay(first.getTimestamp(), simMsgPO.getAppRecvTime()));
                                        msgList.add(first);
                                        tmpMsgMap.remove(key);
                                        if (msgList.size() >= LOG_INSERT_BATCH) {
                                            this.simMgrDao.insertStatisticMessage(msgList);
                                            msgList.clear();
                                        }
                                    }
                                } else {
                                    //TODO 修改：前两条消息可能因询路由延迟较大不计入统计
                                    String msgCountKey = String.format("%s#%s", simMsgPO.getMessage(), simMsgPO.getRecvEs());
                                    Integer count = MapUtils.getInteger(msgCountMap, msgCountKey, 0);
                                    if (count < 2) {
                                        count++;
                                        msgCountMap.put(msgCountKey, count);
                                        continue;
                                    }
                                    //接收端mac层打印消息
                                    if (null == prevPOList) {
                                        prevPOList = new ArrayList<>();
                                        tmpMsgMap.put(key, prevPOList);
                                    }
                                    StatisticMsgPO statMsgPO = new StatisticMsgPO();
                                    statMsgPO.setExeId(exec.getId());
                                    statMsgPO.setTimestamp(simMsgPO.getAppSendTime());
                                    statMsgPO.setSequence(simMsgPO.getSequence());
                                    statMsgPO.setMessage(simMsgPO.getMessage());
                                    statMsgPO.setMsgSize(simMsgPO.getMsgSize());
                                    statMsgPO.setSendEs(simMsgPO.getSendEs());
                                    statMsgPO.setSwitchList(simMsgPO.getSwitchListStr());
                                    statMsgPO.setRecvEs(simMsgPO.getRecvEs());
                                    statMsgPO.setSendSchDelay(calculateDelay(simMsgPO.getAppSendTime(), simMsgPO.getMacSendTime()));
                                    statMsgPO.setSendBufDelay(calculateDelay(simMsgPO.getMacSendTime(), simMsgPO.getSwitchSendTime()));
                                    if (!statMsgPO.getSendEs().equalsIgnoreCase(statMsgPO.getRecvEs())) {
                                        statMsgPO.setSendPortDelay(calculateDelay(simMsgPO.getSwitchSendTime(), simMsgPO.getFirstSwitchRecvTime()));
                                        StatisticMsgPO firstPO = prevPOList.size()>0 ? prevPOList.get(0) : null;
                                        List<Double> maxList = this.findMaxDelay(firstPO, simMsgPO.getSwitchDelayList());
                                        if (null == firstPO) {
                                            statMsgPO.setSwitchMaxDelay(maxList);
                                        } else {
                                            firstPO.setSwitchMaxDelay(maxList);
                                        }
                                        statMsgPO.setRecvPortDelay(calculateDelay(simMsgPO.getPortRecvTime(), simMsgPO.getMacRecvTime()));
                                    }
                                    statMsgPO.setRecvMacTime(simMsgPO.getMacRecvTime());
                                    prevPOList.add(statMsgPO);
                                    if (!broadMsgSet.isEmpty() && broadMsgSet.contains(simMsgPO.getMessage())) {
                                        StatisticMsgPO broadcastMsg = this.checkBroadcast(prevPOList);
                                        if (null != broadcastMsg) {
                                            msgList.add(broadcastMsg);
                                            tmpMsgMap.remove(key);
                                            if (msgList.size() >= LOG_INSERT_BATCH) {
                                                this.simMgrDao.insertStatisticMessage(msgList);
                                                msgList.clear();
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (line.trim().startsWith("----")) {
                            start = true;
                        }
                    }
                    this.simMgrDao.insertStatisticMessage(msgList);
                }
                reader.close();
            }
            if (null == dir) {
                if (null != mapFiles && 0 != mapFiles.length) {
                    if (this.simMacId == null) {
                        this.simMacId = this.hwTableDao.getMaxMacTableEntityId();
                        this.simMacId++;
                    }
                    if (this.simRouteId == null) {
                        this.simRouteId = this.hwTableDao.getMaxRouteTableEntityId();
                        this.simRouteId++;
                    }
                    if (this.simArpId == null) {
                        this.simArpId = this.hwTableDao.getMaxArpTableEntityId();
                        this.simArpId++;
                    }

                    for (File file : mapFiles) {
                        if (file.getName().contains("mac")) {
                            String content = FileUtils.readTxt(file);
                            JsonParser jp = new JsonParser();
                            JsonObject jObj = (JsonObject) jp.parse(content);
                            JsonArray jArr = jObj.getAsJsonArray("MacMap");
                            JsonObject mObj = (JsonObject) jArr.get(0);
                            String hardware = mObj.getAsJsonPrimitive("Name").getAsString();
                            JsonArray macArr = mObj.getAsJsonArray("MacList");
                            if (null == macArr || 0 == macArr.size()) {
                                continue;
                            }
                            List<TableMacPO> rlist = new ArrayList<>();
                            Iterator<JsonElement> it = macArr.iterator();
                            while (it.hasNext()) {
                                JsonObject tmp = (JsonObject) it.next();
                                String phyAddr = tmp.getAsJsonPrimitive("PhyAddr").getAsString();
                                Integer port = tmp.getAsJsonPrimitive("EgressPort").getAsInt() - 1;
                                Integer vlanId = tmp.getAsJsonPrimitive("VlanId").getAsInt();
                                TableMacPO macPO = new TableMacPO(simMacId++, hardware, phyAddr, port, vlanId, exec.getId());
                                rlist.add(macPO);
                            }
                            hwTableDao.insertMacTableEntities(rlist);
                        } else if (file.getName().contains("arp")) {
                            String content = FileUtils.readTxt(file);
                            JsonParser jp = new JsonParser();
                            JsonObject jObj = (JsonObject) jp.parse(content);
                            JsonArray jArr = jObj.getAsJsonArray("ArpMap");
                            JsonObject mObj = (JsonObject) jArr.get(0);
                            String hardware = mObj.getAsJsonPrimitive("Name").getAsString();
                            JsonArray arpArr = mObj.getAsJsonArray("ArpList");
                            if (null == arpArr || 0 == arpArr.size()) {
                                continue;
                            }
                            List<TableArpPO> rlist = new ArrayList<>();
                            Iterator<JsonElement> it = arpArr.iterator();
                            while (it.hasNext()) {
                                JsonObject tmp = (JsonObject) it.next();
                                String ip = tmp.getAsJsonPrimitive("IP").getAsString();
                                String phyAddr = tmp.getAsJsonPrimitive("PhyAddr").getAsString();
                                Integer age = tmp.getAsJsonPrimitive("Age").getAsInt();
                                TableArpPO macPO = new TableArpPO(simArpId++, hardware, ip, phyAddr, age, exec.getId());
                                rlist.add(macPO);
                            }
                            hwTableDao.insertArpTableEntities(rlist);
                        } else if (file.getName().contains("route")) {
                            String content = FileUtils.readTxt(file);
                            JsonParser jp = new JsonParser();
                            JsonObject jObj = (JsonObject) jp.parse(content);
                            JsonArray jArr = jObj.getAsJsonArray("RouteMap");
                            JsonObject mObj = (JsonObject) jArr.get(0);
                            String hardware = mObj.getAsJsonPrimitive("Name").getAsString();
                            JsonArray routeArr = mObj.getAsJsonArray("RouteList");
                            if (null == routeArr || 0 == routeArr.size()) {
                                continue;
                            }
                            List<TableRoutePO> rlist = new ArrayList<>();
                            Iterator<JsonElement> it = routeArr.iterator();
                            while (it.hasNext()) {
                                JsonObject tmp = (JsonObject) it.next();
                                String destIP = tmp.getAsJsonPrimitive("DestIP").getAsString();
                                String mask = tmp.getAsJsonPrimitive("Mask").getAsString();
                                String nextHop = tmp.getAsJsonPrimitive("NextHop").getAsString();
                                Integer metric = tmp.getAsJsonPrimitive("Metric").getAsInt();
                                String protocol = tmp.getAsJsonPrimitive("Protocol").getAsString();
                                TableRoutePO routePO = new TableRoutePO(simRouteId++, hardware, destIP, mask, nextHop, metric, protocol, exec.getId());
                                rlist.add(routePO);
                            }
                            hwTableDao.insertRouteTableEntities(rlist);
                        }
                    }
                }
                String destDir = historyFolder + exec.getStartTime().replaceAll(":", "").replaceAll(" ", "_");
                FileUtils.moveFiles(mapFiles, destDir);
                FileUtils.moveFiles(files, destDir);
                File[] ff = new File[1];
                ff[0] = new File(resultFolder + "hwNameMapping.txt");
                FileUtils.moveFiles(ff, destDir);
                for (File tmp : files) {
                    FileUtils.writeTxt("", tmp.getAbsolutePath());
                }
            }
        } catch (IOException ie) {
            Log.error("SimulationService collectSimResults IO error.", ie);
        } catch (SQLException se) {
            Log.error("SimulationService collectSimResults SQL error.", se);
        } catch (InterruptedException ine) {
            Log.error("SimulationService collectSimResults Interrupt error.", ine);
        } catch (Exception e) {
            Log.error("SimulationService collectSimResults error.", e);
        }
        return 0;
    }

    /**
     * 统计广播消息，广播消息最终到mac层，不上送到app层
     * @param msgList
     * @return
     */
    protected StatisticMsgPO checkBroadcast(List<StatisticMsgPO> msgList) {
        if (CollectionUtils.isEmpty(msgList)) {
            return null;
        }
        try {
            StatisticMsgPO first = msgList.get(0);
            Integer segNum = (first.getMsgSize() + 1471) / 1472;  //计算分片数，不足一个分片的字节也算一片
            if (msgList.size() == segNum) {
                for (int i = 1; i < msgList.size(); i++) {
                    StatisticMsgPO po = msgList.get(i);
                    if (po.getSendSchDelay() - first.getSendSchDelay() > PRECISION) {
                        first.setSendSchDelay(po.getSendSchDelay());
                    }
                    if (po.getSendBufDelay() - first.getSendBufDelay() > PRECISION) {
                        first.setSendBufDelay(po.getSendBufDelay());
                    }
                    if (po.getSendPortDelay() - first.getSendPortDelay() > PRECISION) {
                        first.setSendPortDelay(po.getSendPortDelay());
                    }
                    if (po.getRecvPortDelay() - first.getRecvPortDelay() > PRECISION) {
                        first.setRecvPortDelay(po.getRecvPortDelay());
                    }
                    if (po.getRecvMacTime() - first.getRecvMacTime() < PRECISION) {
                        first.setRecvMacTime(po.getRecvMacTime());
                    }
                }
                first.setSwitchDelay(new Gson().toJson(first.getSwitchMaxDelay()));
                first.setRecvAppDelay(0.0d);  //广播消息不到APP层，接收到mac层为止
                first.setEnd2endDelay(calculateDelay(first.getTimestamp(), msgList.get(segNum - 1).getRecvMacTime()));
                return first;
            }
        } catch (Exception se) {
            Log.error("SimulationService checkBroadcast error.", se);
        }
        return null;
    }

    /**
     * 排序日志文件，确保先处理opnet.log和backlog日志
     * @param files
     * @return
     */
    protected List<File> sortFileSeq(File[] files) {
        List<File> fileList = new LinkedList<>();
        for (File tmp : files) {
            if (tmp.getName().contains("backlog")) {
                fileList.add(0, tmp);
            } else if (tmp.getName().equals("opnet.log")) {
                fileList.add(0, tmp);
            } else {
                fileList.add(tmp);
            }
        }
        return fileList;
    }

    protected List<Double> findMaxDelay(StatisticMsgPO firstPO, List<Double> delayList) {
        if (null == firstPO || null == firstPO.getSwitchMaxDelay()) {
            return delayList;
        }
        List<Double> firstList = firstPO.getSwitchMaxDelay();
        for (int i = 0; i<firstList.size(); i++) {
            if (delayList.get(i) - firstList.get(i) > PRECISION) {
                firstList.set(i, delayList.get(i));
            }
        }
        return firstList;
    }

    /**
     * 解析日志行，字段由" |"分隔
     * @param line
     * @return
     */
    protected SimResultPO parseLine(String line) {
        if (StringUtils.isEmpty(line)) return null;
        String[] elem = line.split("(\\s\\|)");
        if (elem.length < 22) {
            Log.warn("SimulationService parseLine invalid length: " + line);
            return null;
        }
        String[] temps = checkElem(elem[3]).split("\\.");
        String hwOrigName = hwIdxNameMap.get(temps[0]);
        Integer port = (null == checkElem(elem[4])) ? 0 : Integer.valueOf(checkElem(elem[4]));
        SimResultPO resultPO = new SimResultPO(Double.valueOf(elem[0]), checkElem(elem[1]), checkElem(elem[2]),
                hwOrigName, temps[1], port, checkElem(elem[5]), checkElem(elem[6]), checkElem(elem[7]),
                intElem(elem[8]), checkElem(elem[9]), intElem(elem[10]), intElem(elem[11]), checkElem(elem[12]),
                intElem(elem[13]), checkElem(elem[14]), intElem(elem[15]), checkElem(elem[16]), intElem(elem[17]),
                checkElem(elem[18]), intElem(elem[19]), checkElem(elem[20]), intElem(elem[21]));
        return resultPO;
    }

    /**
     * 解析端口积压记录行，字段由" |"分隔
     * @param line
     * @return
     */
    protected SimBacklogPO parseBacklogLine(String line) {
        if (StringUtils.isEmpty(line)) return null;
        String[] elem = line.split("\\|");
        if (elem.length < 7) {
            Log.warn("SimulationService parseBacklogLine invalid length: " + line);
            return null;
        }
        String hwOrigName = hwIdxNameMap.get(checkElem(elem[3]));
        Integer port = (null == checkElem(elem[4])) ? 0 : Integer.valueOf(checkElem(elem[4]));
        SimBacklogPO resultPO = new SimBacklogPO(Double.valueOf(elem[0]), checkElem(elem[1]), checkElem(elem[2]),
                hwOrigName, port, checkElem(elem[5]), intElem(elem[6]));
        return resultPO;
    }

    protected StatisticPortPO parseBandwidthLine(String line) {
        if (StringUtils.isBlank(line)) return null;
        String[] elem = line.split("\\|");
        if (elem.length < 8) {
            Log.warn("SimulationService parseBandwidthLine invalid length: " + line);
            return null;
        }
        // 消息从10.0秒开始发送，去掉10.0秒前的带宽信息
        Double timestamp = doubleElem(elem[0]);
        if (10.0 - timestamp > 0.000000001) {
            return null;
        }
        Integer sendPkts = 0;
        Integer recvPkts = 0;
        Double sendBandwidth = 0.0d;
        Double recvBandwidth = 0.0d;
        if ("send".equals(elem[4])) {
            sendPkts = intElem(elem[6]);
            Double cycle = Double.valueOf(elem[5]);
            sendBandwidth = Integer.valueOf(elem[7]) * 8 / cycle;
        } else {
            recvPkts = intElem(elem[6]);
            Double cycle = Double.valueOf(elem[5]);
            recvBandwidth = Integer.valueOf(elem[7]) * 8 / cycle;
        }
        String hwOrigName = hwIdxNameMap.get(checkElem(elem[2]));
        StatisticPortPO resultPO = new StatisticPortPO(null, checkElem(elem[0]), hwOrigName, null,
                checkElem(elem[3]), sendPkts, recvPkts, sendBandwidth, recvBandwidth, 0);
        return resultPO;
    }

    protected SimMsgResultPO parseMsgDelayLine(String line) {
        if (StringUtils.isBlank(line)) return null;
        if (!line.startsWith("INFO")) {
            return null;
        }
        String[] elem = line.split("\\|");
        int len = elem.length;
        if (len < 8) {
            Log.warn("SimulationService parseMsgDelayLine invalid length: " + line);
            return null;
        }
        SimMsgResultPO resultPO = new SimMsgResultPO(elem[0], msgIdNameMap.get(elem[1]), intElem(elem[2]), elem[3], elem[4], intElem(elem[5]));
        if (len == 8) {
            /**
             * 协议层接收消息记录
             */
            if (elem[6].endsWith("recv.")) {
                String[] tmpArr = elem[6].split("\\.");
                resultPO.setType("end");
                String hwOrigName = hwIdxNameMap.get(tmpArr[0]);
                resultPO.setRecvAppInfo(hwOrigName, doubleElem(elem[7]));
                return resultPO;
            }
        }
        String[] arr = elem[6].split("\\.");
        resultPO.setType("start");
        String hwOrigName = hwIdxNameMap.get(arr[0]);
        resultPO.setSendEs(hwOrigName);
        resultPO.setAppSendTime(doubleElem(elem[7]));
        if (null != elem[8] && null != elem[9]) {
            resultPO.setMacSendTime(doubleElem(elem[9]));
        }
        if (null != elem[10] && null != elem[11]) {
            resultPO.setSwitchSendTime(doubleElem(elem[11]));
        }
        /**
         * 自回环消息记录
         */
        if (len == 17) {
            if (null != elem[12] && null != elem[13]) {
                String[] recvArr = elem[12].split("\\.");
                resultPO.setRecvInfo(hwIdxNameMap.get(recvArr[0]), null, doubleElem(elem[13]));
            }
            if (CommonToolUtil.isDigit(elem[len-1])
                    && CommonToolUtil.isDigit(elem[len-2])
                    && CommonToolUtil.isDigit(elem[len-3])) {
                resultPO.setSegInfo(intElem(elem[len-3]), intElem(elem[len-2]), intElem(elem[len-1]));
            }
            return resultPO;
        }
        /**
         * 发送至接收端MAC层消息记录
         */
        if (null != elem[12] && null != elem[13]) {
            resultPO.setPortSendTime(doubleElem(elem[13]));
        }
        if (CommonToolUtil.isDigit(elem[len-1])
                && CommonToolUtil.isDigit(elem[len-2])
                && CommonToolUtil.isDigit(elem[len-3])) {
            resultPO.setSegInfo(intElem(elem[len-3]), intElem(elem[len-2]), intElem(elem[len-1]));
            String[] recvArr = elem[len-5].split("\\.");
            resultPO.setRecvInfo(hwIdxNameMap.get(recvArr[0]), doubleElem(elem[len-6]), doubleElem(elem[len-4]));
            for (int i = 14; i < len-8; ) {
                String[] switchArr = elem[i].split("\\.");
                String OrigSwName = hwIdxNameMap.get(switchArr[0]);
                resultPO.addSwitchSeq(OrigSwName, intElem(switchArr[3]), switchArr[2], doubleElem(elem[i+1]));
                i = i + 2;
            }
        }
        return resultPO;
    }

    private String checkElem(String elem) {
        if (StringUtils.isBlank(elem)) {
            return null;
        }
        return elem.trim();
    }

    private Integer intElem(String elem) {
        if (StringUtils.isBlank(elem)) {
            return null;
        }
        return Integer.valueOf(elem.trim());
    }

    private Double doubleElem(String elem) {
        if (StringUtils.isBlank(elem)) {
            return null;
        }
        return Double.valueOf(elem.trim());
    }

    /**
     * 查询设备的端口名称，返回映射表
     * @param hardwareName 硬件设备名称
     * @return Map key为hardware#portIndex，value为端口名称
     */
    protected Map<String, String> searchPortsByHwName(String hardwareName) {
        Map<String, String> portNameMap = new HashMap<>();
        List<HardwarePortPO> list = hdService.findPortsByHwName(hardwareName);
        for (HardwarePortPO tmp : list) {
            portNameMap.put(hardwareName+"#"+tmp.getPortIndex(), tmp.getName());
        }
        return portNameMap;
    }

    /**
     * 计算延迟时间，单位微秒us
     * @param time1
     * @param time2
     * @return
     */
    private Double calculateDelay(Double time1, Double time2) {
        if (null == time1 || null == time2) {
            return null;
        }
        Double res = (time2 - time1) * USTIMES;
        BigDecimal bd = BigDecimal.valueOf(res);
        bd = bd.setScale(3, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    /**
     * 完成仿真，记录结束时间
     * @param exec
     */
    public void finishExecution(ExecutionPO exec) {
        try {
            exec.setEndTime(CommonToolUtil.getDatetime());
            this.simMgrDao.updateExecution(exec);
        } catch (SQLException se) {
            Log.error("SimulationService finishExecution SQL error.", se);
        }
    }

    /**
     * 查询拓扑节点
     * @return
     */
    public List<SimNodePO> findAllSimNodes() {
        List<SimNodePO> nodeList = new ArrayList<>();
        try {
            List<HardwarePO> hardwareList = hdMgrDao.findAllHardwares(1);
            for (HardwarePO item : hardwareList) {
                nodeList.add(new SimNodePO(item.getId(), item.getName(), item.getType(), 0));
            }
        } catch (Exception e) {
            Log.error("SimulationService findAllSimNodes error.", e);
        }
        return nodeList;
    }

    /**
     * 查询拓扑连接
     * @return
     */
    public List<SimLinkPO> findAllSimLinks(List<SimNodePO> nodeList) {
        List<SimLinkPO> linkList = new ArrayList<>();
        try {
            Map<String, Integer> nodeNameDBIdMap = new HashMap<>();
            for (SimNodePO tmp : nodeList) {
                nodeNameDBIdMap.put(tmp.getName(), tmp.getId());
            }
            Set<String> linkSet = new HashSet<>();
            for (SimNodePO tmp : nodeList) {
                List<HardwarePortPO> ports = this.hdMgrDao.findAllPortsByHardware(tmp.getId());
                for (HardwarePortPO port : ports) {
                    if (StringUtils.isNotEmpty(port.getLinkedHwName())) {
                        Integer fromNode = tmp.getId();
                        Integer toNode = nodeNameDBIdMap.get(port.getLinkedHwName());
                        //防止重复链路
                        if (linkSet.add(makeLinkKey(tmp.getName(), fromNode, port.getLinkedHwName(), toNode, nodeNameDBIdMap))) {
                            linkList.add(new SimLinkPO(-1, "", fromNode, "", toNode, -1, -1));
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.error("SimulationService findAllSimLinks error.", e);
        }
        return linkList;
    }

    /**
     * 根据执行 ID 查询仿真执行硬件设备
     * @return
     */
    public List<SimNodePO> findSimulationNodesByExeId(Integer exeId) {
        List<SimNodePO> list = null;
        try {
            list = this.simMgrDao.selectSimNodesByExeId(exeId);
        } catch (Exception e) {
            Log.error("SimulationService findSimulationNodesByExeId error.", e);
        }
        return list;
    }

    /**
     * 根据执行 ID 查询仿真执行设备连接
     * @return
     */
    public List<SimLinkPO> findSimulationLinksByExeId(Integer exeId) {
        List<SimLinkPO> list = null;
        try {
            list = this.simMgrDao.selectSimLinksByExeId(exeId);
        } catch (Exception e) {
            Log.error("SimulationService findSimulationLinksByExeId error.", e);
        }
        return list;
    }

    /**
     * 根据执行 ID 查询仿真执行消息
     * @return
     */
    public List<SimMessagePO> findSimulationMsgsByExeId(Integer exeId) {
        List<SimMessagePO> list = null;
        try {
            list = this.simMgrDao.selectSimMsgsByExeId(exeId);
        } catch (Exception e) {
            Log.error("SimulationService findSimulationMsgsByExeId error.", e);
        }
        return list;
    }

    /**
     * 根据执行 ID 查询仿真配置
     * @return
     */
    public List<SimConfigPO> findSimulationConfigsByExeId(Integer exeId) {
        List<SimConfigPO> list = null;
        try {
            list = this.simMgrDao.selectSimConfigsByExeId(exeId);
        } catch (Exception e) {
            Log.error("SimulationService findSimulationConfigsByExeId error.", e);
        }
        return list;
    }

    private Integer findPortIndexByHwIdAndPort(Integer hwId, String port) throws SQLException {
        List<HardwarePortPO> list = hdMgrDao.findPortsByHwIdAndPort(hwId, port);
        if (CollectionUtils.isNotEmpty(list)) {
            return list.get(0).getPortIndex();
        }
        return null;
    }

    private String makeLinkKey(String fromNode, Integer fromPort, String toNode, Integer toPort, Map<String, Integer> nodeNameIdMap) {
        int fromNodeId = nodeNameIdMap.get(fromNode);
        int toNodeId = nodeNameIdMap.get(toNode);
        if (fromNodeId > toNodeId) {
            return String.format("%d-%d-%d-%d", toNodeId, toPort, fromNodeId, fromPort);
        } else {
            return String.format("%d-%d-%d-%d", fromNodeId, fromPort, toNodeId, toPort);
        }
    }

}
