package com.shforegoer.sim.service;

import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.model.enums.PortBondEnum;
import com.shforegoer.sim.repo.*;
import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * 配置工具，设备（终端 EndSystems、交换机 Switches 等）建模服务
 */
public class DeviceMergeModellerService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(DeviceMergeModellerService.class);

    private Integer appId, msgId, hdId, portId, configId, aclId, mirrorId, vlanId, macgroupId;

    private AppMgrDaoImpl appMgrDao;

    private MessageMgrDaoImpl msgMgrDao;

    private HardwareMgrDaoImpl hdMgrDao;

    private ConfigurationMgrDaoImpl configMgrDao;

    private Map<String, String> cpuMacMap = new HashMap<>();

    //记录交换机端口连接设备映射表，key为"连接设备名#端口名"，value为"交换机名称#端口号"
    Map<String, String> linkedHwMap;

    public DeviceMergeModellerService() {
        this.setIcdMgrDao(this.context.getBean(ICDMgrDaoImpl.class));
        this.appMgrDao = this.context.getBean(AppMgrDaoImpl.class);
        this.msgMgrDao = this.context.getBean(MessageMgrDaoImpl.class);
        this.hdMgrDao = this.context.getBean(HardwareMgrDaoImpl.class);
        this.configMgrDao = this.context.getBean(ConfigurationMgrDaoImpl.class);
        this.linkedHwMap = new HashMap<>();
    }

    public List<HardwarePO> loadAndMergeHardware() throws Exception {
        if (this.hdId == null) {
            this.hdId = this.hdMgrDao.getMaxHardwareEntityId();
            this.hdId++;
        }

        List<HardwarePO> list = new ArrayList<>(20);
        List<ICDEntity> allHws = this.getAllHwsICDEntity("NetworkTopo", Constants.ICD_VERSION, 0);
        Map<String, HardwarePO> etherHwMap = this.loadEtherHwMap();

        Map<String, ICDEntity> icdMap = new HashMap<>();
        Map<String, HardwarePO> poMap = new HashMap<>();
        for (ICDEntity item : allHws) {
            if (null == item.getName()) continue;   //过滤非设备的记录，如终端的Switch配置
            HardwarePO hd = new HardwarePO();
            hd.setId(hdId++);
            hd.setName(item.getName());
            hd.setType(item.getType());
            icdMap.put(item.getName(), item);
            HardwarePO etherHw = etherHwMap.get(item.getName());
            if (null == etherHw) {
                etherHw = new HardwarePO();
            }

            Map<String, String> attrs = this.findIntactAttrs(item, false);
            if (Constants.SWITCH.equalsIgnoreCase(hd.getType())) {
                String defaultHwType = StringUtils.isEmpty(etherHw.getHwType()) ? "DT" : etherHw.getHwType();
                hd.setHwType(MapUtils.getString(attrs, "HwType", defaultHwType));
            } else {
                hd.setHwType(MapUtils.getString(attrs, "HwType", ""));
            }
            hd.setAta(MapUtils.getString(attrs, "ATA", ""));
            hd.setCpuNum(MapUtils.getInteger(attrs, "CPUNum", 1));
            hd.setCores(MapUtils.getInteger(attrs, "Cores", -1));  //无用
            hd.setPosition(MapUtils.getString(attrs, "EquipmentPosition", ""));
            hd.setIpAddress(MapUtils.getString(attrs, "IpAddress", ""));
            String defaultAcl = StringUtils.isEmpty(etherHw.getAclEnable()) ? "OFF" : etherHw.getAclEnable();
            hd.setAclEnable(MapUtils.getString(attrs, "ACL", defaultAcl));
            Integer defaultAclStart = (null == etherHw.getAclStartTime()) ? 0 : etherHw.getAclStartTime();
            hd.setAclStartTime(MapUtils.getInteger(attrs, "ACLStartTime", defaultAclStart));
            Integer defaultAclEnd = (null == etherHw.getAclEndTime()) ? 0 : etherHw.getAclEndTime();
            hd.setAclEndTime(MapUtils.getInteger(attrs, "ACLEndTime", defaultAclEnd));
            String defaultLearn = StringUtils.isEmpty(etherHw.getLearnEnable()) ? "ON" : etherHw.getLearnEnable();
            hd.setLearnEnable(MapUtils.getString(attrs, "LearnEnable", defaultLearn));
            hd.setVlanMode("No-VLANS");
            hd.setStatus(1);
            poMap.put(hd.getName(), hd);
            list.add(hd);
        }
        this.hdMgrDao.insertHardwareEntities(list);
        for (HardwarePO tmp : list) {
            ICDEntity item = icdMap.get(tmp.getName());
            this.loadHardwarePorts(item, tmp.getId(), etherHwMap.get(item.getName()));
            this.loadHardwareConfig(item, tmp, etherHwMap.get(item.getName()));
            this.loadMirrorConfig(item, tmp.getId());
        }

        List<ICDEntity> allConfigs = this.getAllHwsICDEntity("Config", "ether2.0", 1);
        for (ICDEntity item : allConfigs) {
            HardwarePO tmp = poMap.get(item.getName());
            if (null != tmp) {
                this.loadAclConfig(item, tmp.getId());
                this.loadVlanConfig(item, tmp);
            }
        }

        return list;
    }

    protected Map<String, HardwarePO> loadEtherHwMap() throws Exception {
        List<ICDEntity> etherHws = this.getAllHwsICDEntity("NetworkTopo", "ether2.0", 0);
        Map<String, HardwarePO> etherHwMap = new HashMap<>();
        for (ICDEntity item : etherHws) {
            if (null == item.getName()) continue;   //过滤非设备的记录，如终端的Switch配置
            HardwarePO hd = new HardwarePO();
            hd.setId(item.getId());
            hd.setName(item.getName());
            hd.setType(item.getType());

            Map<String, String> attrs = this.findIntactAttrs(item, false);
            if (Constants.SWITCH.equalsIgnoreCase(hd.getType())) {
                hd.setHwType(MapUtils.getString(attrs, "HwType", "DT"));
            } else {
                hd.setHwType(MapUtils.getString(attrs, "HwType", ""));
            }
            hd.setAta(MapUtils.getString(attrs, "ATA", ""));
            hd.setCpuNum(MapUtils.getInteger(attrs, "CPUNum", 1));
            hd.setPosition(MapUtils.getString(attrs, "EquipmentPosition", ""));
            hd.setIpAddress(MapUtils.getString(attrs, "IpAddress", ""));
            hd.setAclEnable(MapUtils.getString(attrs, "ACL", "OFF"));
            hd.setAclStartTime(MapUtils.getInteger(attrs, "ACLStartTime", 0));
            hd.setAclEndTime(MapUtils.getInteger(attrs, "ACLEndTime", 0));
            hd.setLearnEnable(MapUtils.getString(attrs, "LearnEnable", "ON"));
            hd.setStatus(1);
            etherHwMap.put(hd.getName(), hd);
        }
        return etherHwMap;
    }

    public List<HardwarePortPO> loadHardwarePorts(ICDEntity hardware, Integer refHwId, HardwarePO etherHwPO) throws Exception {
        if (this.portId == null) {
            this.portId = this.hdMgrDao.getMaxHwPortEntityId();
            this.portId++;
        }

        List<HardwarePortPO> list = new ArrayList<>(40);
        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(hardware.getId());
        String portType = Constants.SWITCH.equalsIgnoreCase(hardware.getType()) ? "AswPhysPort" : "AesPhysPort";
        Map<String, HardwarePortPO> etherPortMap = this.loadEtherPortMap(etherHwPO);
        for (ICDEntity item : childList) {
            List<ICDEntity> portList = this.icdMgrDao.getICDEntitiesByTypeAndPrntId(portType, item.getId(), item.getVersion());
            for (ICDEntity portEntity : portList) {
                HardwarePortPO port = new HardwarePortPO();
                port.setId(portId++);
                port.setName(portEntity.getName());
                port.setType(portEntity.getType());

                HardwarePortPO etherPort = etherPortMap.get(portEntity.getName());
                if (null == etherPort) {
                    etherPort = new HardwarePortPO();
                }
                Map<String, String> attrs = this.findIntactAttrs(portEntity, false);
                port.setSpeed(MapUtils.getString(attrs, "Speed", "100"));
                port.setMedium(MapUtils.getString(attrs, "Medium", "COPPER"));
                port.setLinkedHwName(MapUtils.getString(attrs, "LinkedHwName", ""));
                port.setLinkedHwPort(MapUtils.getString(attrs, "LinkedHwPort", ""));
                if ("AesPhysPort".equalsIgnoreCase(portType)) {
                    //终端端口根据名称设置端口号，如 pio_Ether_A、pio_Ether_B、A、B
                    if (portEntity.getName().endsWith("A")) {
                        port.setPortIndex(0);
                    } else {
                        port.setPortIndex(1);
                    }
                    String linkedHw = this.linkedHwMap.get(hardware.getName()+"#"+port.getName());
                    if (StringUtils.isNotEmpty(linkedHw)) {
                        String[] linkedArr = linkedHw.split("#");
                        port.setLinkedHwName(linkedArr[0]);
                        port.setLinkedHwPort(linkedArr[1]);
                    }
                } else {
                    port.setPortIndex(MapUtils.getInteger(attrs, "PortID", -1));
                    if (StringUtils.isNotEmpty(port.getLinkedHwName())) {
                        this.linkedHwMap.put(port.getLinkedHwName()+"#"+port.getLinkedHwPort(), hardware.getName()+"#"+port.getName());
                    }
                }
                port.setLinkType(portEntity.getType());
                port.setMac(MapUtils.getString(attrs, "MAC", ""));
                port.setState(MapUtils.getString(attrs, "State", "ON"));
                String defaultAclGroup = StringUtils.isEmpty(etherPort.getAclGroupList()) ? "" : etherPort.getAclGroupList();
                port.setAclGroupList(MapUtils.getString(attrs, "ACLGroupList", defaultAclGroup));
                String defaultPvid = StringUtils.isEmpty(etherPort.getPvid()) ? "" : etherPort.getPvid();
                port.setPvid(MapUtils.getString(attrs, "VLANID", defaultPvid));
                String defaultTrunk = StringUtils.isEmpty(etherPort.getTrunkMode()) ? "OFF" : etherPort.getTrunkMode();
                port.setTrunkMode(MapUtils.getString(attrs, "TrunkMode", defaultTrunk));
                Integer defaultLfc = (null == etherPort.getLfc()) ? 1 : etherPort.getLfc();
                port.setLfc(MapUtils.getInteger(attrs, "LFC", defaultLfc));
                Integer defaultPfc = (null == etherPort.getPfc()) ? 0 : etherPort.getPfc();
                if (attrs.containsKey("PFC")) {
                    port.setPfc(CommonToolUtil.binStr2Int(MapUtils.getString(attrs, "PFC")));
                } else {
                    port.setPfc(defaultPfc);
                }
                String defaultPfcType = StringUtils.isEmpty(etherPort.getPfcType()) ? "VLAN-Based" : etherPort.getPfcType();
                port.setPfcType(MapUtils.getString(attrs, "PFCType", defaultPfcType));
                Float defaultLfcThh = (null == etherPort.getLfcThh()) ? 0.7f : etherPort.getLfcThh();
                port.setLfcThh(MapUtils.getFloat(attrs, "LFCTHH", defaultLfcThh));
                Float defaultLfcThl = (null == etherPort.getLfcThl()) ? 0.5f : etherPort.getLfcThl();
                port.setLfcThl(MapUtils.getFloat(attrs, "LFCTHL", defaultLfcThl));
                Float defaultPfcThh0 = (null == etherPort.getPfcThh0()) ? 0.7f : etherPort.getPfcThh0();
                port.setPfcThh0(MapUtils.getFloat(attrs, "PFCTHH0", defaultPfcThh0));
                Float defaultPfcThl0 = (null == etherPort.getPfcThl0()) ? 0.5f : etherPort.getPfcThl0();
                port.setPfcThl0(MapUtils.getFloat(attrs, "PFCTHL0", defaultPfcThl0));
                Float defaultPfcThh1 = (null == etherPort.getPfcThh1()) ? 0.7f : etherPort.getPfcThh1();
                port.setPfcThh1(MapUtils.getFloat(attrs, "PFCTHH1", defaultPfcThh1));
                Float defaultPfcThl1 = (null == etherPort.getPfcThl1()) ? 0.5f : etherPort.getPfcThl1();
                port.setPfcThl1(MapUtils.getFloat(attrs, "PFCTHL1", defaultPfcThl1));
                Float defaultPfcThh2 = (null == etherPort.getPfcThh2()) ? 0.7f : etherPort.getPfcThh2();
                port.setPfcThh2(MapUtils.getFloat(attrs, "PFCTHH2", defaultPfcThh2));
                Float defaultPfcThl2 = (null == etherPort.getPfcThl2()) ? 0.5f : etherPort.getPfcThl2();
                port.setPfcThl2(MapUtils.getFloat(attrs, "PFCTHL2", defaultPfcThl2));
                Float defaultPfcThh3 = (null == etherPort.getPfcThh3()) ? 0.7f : etherPort.getPfcThh3();
                port.setPfcThh3(MapUtils.getFloat(attrs, "PFCTHH3", defaultPfcThh3));
                Float defaultPfcThl3 = (null == etherPort.getPfcThl3()) ? 0.5f : etherPort.getPfcThl3();
                port.setPfcThl3(MapUtils.getFloat(attrs, "PFCTHL3", defaultPfcThl3));
                Integer defaultEcn = (null == etherPort.getEcn()) ? 0 : etherPort.getEcn();
                port.setEcn(MapUtils.getInteger(attrs, "ECN", defaultEcn));
                Float defaultEcnThh = (null == etherPort.getEcnThh()) ? 0.6f : etherPort.getEcnThh();
                port.setEcnThh(MapUtils.getFloat(attrs, "ECNTHH", defaultEcnThh));
                Float defaultEcnThl = (null == etherPort.getEcnThl()) ? 0.5f : etherPort.getEcnThl();
                port.setEcnThl(MapUtils.getFloat(attrs, "ECNTHL", defaultEcnThl));
                if (Constants.SWITCH.equalsIgnoreCase(hardware.getType())) {
                    String defaultPtpMode = StringUtils.isEmpty(etherPort.getPtpMode()) ? "" : etherPort.getPtpMode();
                    port.setPtpMode(MapUtils.getString(attrs, "PTPMode", defaultPtpMode));
                    Integer defaultPeriod = (null == etherPort.getPeriod()) ? 100 : etherPort.getPeriod();
                    port.setPeriod(MapUtils.getInteger(attrs, "PTPPeriod", defaultPeriod));
                    Float defaultAcc = (null == etherPort.getAccuracy()) ? 1.0f : etherPort.getAccuracy();
                    port.setAccuracy(MapUtils.getFloat(attrs, "PTPAccuracy", defaultAcc));
                }

                port.setHardwareId(refHwId);

                list.add(port);
            }
        }

        this.hdMgrDao.insertHardwarePortEntities(list);
        return list;
    }

    protected Map<String, HardwarePortPO> loadEtherPortMap(HardwarePO etherHwPO) throws Exception {
        Map<String, HardwarePortPO> etherPortMap = new HashMap<>();
        if (null == etherHwPO) {
            return etherPortMap;
        }
        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(etherHwPO.getId());
        String portType = Constants.SWITCH.equalsIgnoreCase(etherHwPO.getType()) ? "AswPhysPort" : "AesPhysPort";
        for (ICDEntity item : childList) {
            List<ICDEntity> portList = this.icdMgrDao.getICDEntitiesByTypeAndPrntId(portType, item.getId(), item.getVersion());
            for (ICDEntity portEntity : portList) {
                HardwarePortPO port = new HardwarePortPO();
                port.setName(portEntity.getName());
                port.setType(portEntity.getType());

                Map<String, String> attrs = this.findIntactAttrs(portEntity, false);
                if ("AesPhysPort".equalsIgnoreCase(portType)) {
                    //终端端口根据名称设置端口号，如 pio_Ether_A、pio_Ether_B、A、B
                    if (portEntity.getName().endsWith("A")) {
                        port.setPortIndex(0);
                    } else {
                        port.setPortIndex(1);
                    }
                } else {
                    port.setPortIndex(MapUtils.getInteger(attrs, "PortID", -1));
                }
                port.setSpeed(MapUtils.getString(attrs, "Speed", "100"));
                port.setMedium(MapUtils.getString(attrs, "Medium", "COPPER"));
                port.setLinkedHwName(MapUtils.getString(attrs, "LinkedHwName", ""));
                port.setLinkedHwPort(MapUtils.getString(attrs, "LinkedHwPort", ""));
                port.setLinkType(portEntity.getType());
                port.setMac(MapUtils.getString(attrs, "MAC", ""));
                port.setState(MapUtils.getString(attrs, "State", "ON"));
                port.setAclGroupList(MapUtils.getString(attrs, "ACLGroupList", ""));
                port.setPvid(MapUtils.getString(attrs, "VLANID", ""));
                port.setTrunkMode(MapUtils.getString(attrs, "TrunkMode", "OFF"));
                port.setLfc(MapUtils.getInteger(attrs, "LFC", 1));
                port.setPfc(CommonToolUtil.binStr2Int(MapUtils.getString(attrs, "PFC", "0000")));
                port.setPfcType(MapUtils.getString(attrs, "PFCType", "VLAN-Based"));
                port.setLfcThh(MapUtils.getFloat(attrs, "LFCTHH", 0.7f));
                port.setLfcThl(MapUtils.getFloat(attrs, "LFCTHL", 0.5f));
                port.setPfcThh0(MapUtils.getFloat(attrs, "PFCTHH0", 0.7f));
                port.setPfcThl0(MapUtils.getFloat(attrs, "PFCTHL0", 0.5f));
                port.setPfcThh1(MapUtils.getFloat(attrs, "PFCTHH1", 0.7f));
                port.setPfcThl1(MapUtils.getFloat(attrs, "PFCTHL1", 0.5f));
                port.setPfcThh2(MapUtils.getFloat(attrs, "PFCTHH2", 0.7f));
                port.setPfcThl2(MapUtils.getFloat(attrs, "PFCTHL2", 0.5f));
                port.setPfcThh3(MapUtils.getFloat(attrs, "PFCTHH3", 0.7f));
                port.setPfcThl3(MapUtils.getFloat(attrs, "PFCTHL3", 0.5f));
                port.setEcn(MapUtils.getInteger(attrs, "ECN", 0));
                port.setEcnThh(MapUtils.getFloat(attrs, "ECNTHH", 0.7f));
                port.setEcnThl(MapUtils.getFloat(attrs, "ECNTHL", 0.5f));
                if (Constants.SWITCH.equalsIgnoreCase(etherHwPO.getType())) {
                    port.setPtpMode(MapUtils.getString(attrs, "PTPMode", ""));
                    port.setPeriod(MapUtils.getInteger(attrs, "PTPPeriod", 100));
                    port.setAccuracy(MapUtils.getFloat(attrs, "PTPAccuracy", 1.0f));
                }
                port.setHardwareId(etherHwPO.getId());

                etherPortMap.put(port.getName(), port);
            }
        }
        return etherPortMap;
    }

    public void loadHardwareConfig(ICDEntity hardware, HardwarePO refHw, HardwarePO etherHwPO) throws Exception {
        if (this.configId == null) {
            this.configId = this.hdMgrDao.getMaxHwConfigEntityId();
            this.configId++;
        }
        Integer refHwId = refHw.getId();
        String refHwName = refHw.getName();
        Map<String, String> configMap = new LinkedHashMap<>();
        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(hardware.getId());
        for (ICDEntity item : childList) {
            String tag = item.getType();
            switch (tag) {
                case "CPUs":
                    /**
                     * 将CPU配置读取后暂存，给后面appinfo的解析校验补充应用的MacAddress
                     */
                    List<ICDEntity> cpuList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                    configMap.put("CPUNum", null == cpuList ? "0" : "" + cpuList.size());
                    int index = 0;
                    for (ICDEntity tmp : cpuList) {
                        Map<String, String> attrs = this.findIntactAttrs(tmp, false);
                        String name = StringUtils.isEmpty(tmp.getName()) ? ""+(index + 1) : tmp.getName();
                        String core = MapUtils.getString(attrs, "Core", "1");
                        String mac = MapUtils.getString(attrs, "Mac", "");
                        mac = StringUtils.isEmpty(mac) ? CommonToolUtil.generateMAC() : mac;
                        cpuMacMap.put(refHwName + "#" + name, mac);
                        configMap.put("CPU#" + index + "_Name", name);
                        configMap.put("CPU#" + index + "_Core", core);
                        configMap.put("CPU#" + index + "_Mac", mac);
                        index++;
                    }
                    break;
                case "NICQueues":
                    List<ICDEntity> queueList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                    for (ICDEntity tmp : queueList) {
                        Map<String, String> attrs = this.findIntactAttrs(tmp, false);
                        String id = attrs.get("id");
                        for (Map.Entry<String, String> entry : attrs.entrySet()) {
                            if (!entry.getKey().equals("id")) {
                                configMap.put(this.changeKey(entry.getKey()) + id, entry.getValue());
                            }
                        }
                    }
                    break;
                case "PortBond":
                    Map<String, String> pbAttrs = this.findIntactAttrs(item, false);
                    String mode = pbAttrs.get("Mode");
                    configMap.put("mode", PortBondEnum.getNameByCode(mode));
                    break;
                case "PCIE":
                case "RDMA":
                case "Switch":
                case "FlowControl":
                case "PTPConfig":  //本配置及以上为终端配置项，以下为交换机配置项
                case "HQOSConfig":
                case "QOSConfig":
                    Map<String, String> attrs = this.findIntactAttrs(item, false);
                    for (Map.Entry<String, String> entry : attrs.entrySet()) {
                        configMap.put(this.changeKey(entry.getKey()), entry.getValue());
                    }
                    break;
                default: break;
            }
        }
        Map<String, String> etherConfigMap = this.loadEtherConfigMap(etherHwPO);
        configMap.putAll(etherConfigMap);

        //配置文件终端设备无CPU配置信息，添加默认信息
        if (Constants.ENDSYSTEM.equals(refHw.getType()) && null == configMap.get("CPUNum")) {
            configMap.put("CPUNum", "1");
            configMap.put("CPU#0_Name", "1");
            configMap.put("CPU#0_Core", "" + refHw.getCores());
            String tmpMac = CommonToolUtil.generateMAC();
            configMap.put("CPU#0_Mac", tmpMac);
            cpuMacMap.put(refHwName + "#1", tmpMac);
        }

        int[] res = this.hdMgrDao.insertHardwareParams(configId, refHwId, refHwName, configMap);
        configId = configId + (null == res ? 0 : res.length);
    }

    protected Map<String, String> loadEtherConfigMap(HardwarePO etherHwPO) throws Exception {
        Map<String, String> configMap = new LinkedHashMap<>();
        if (null == etherHwPO) {
            return configMap;
        }
        String refHwName = etherHwPO.getName();
        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(etherHwPO.getId());
        for (ICDEntity item : childList) {
            String tag = item.getType();
            switch (tag) {
                case "CPUs":
                    /**
                     * 将CPU配置读取后暂存，给后面appinfo的解析校验补充应用的MacAddress
                     */
                    List<ICDEntity> cpuList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                    configMap.put("CPUNum", null == cpuList ? "0" : "" + cpuList.size());
                    int index = 0;
                    for (ICDEntity tmp : cpuList) {
                        Map<String, String> attrs = this.findIntactAttrs(tmp, false);
                        String name = tmp.getName();
                        String core = MapUtils.getString(attrs, "Core", "");
                        String mac = MapUtils.getString(attrs, "Mac", "");
                        cpuMacMap.put(refHwName + "#" + name, mac);
                        configMap.put("CPU#" + index + "_Name", name);
                        configMap.put("CPU#" + index + "_Core", core);
                        configMap.put("CPU#" + index + "_Mac", mac);
                        index++;
                    }
                    break;
                case "NICQueues":
                    List<ICDEntity> queueList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                    for (ICDEntity tmp : queueList) {
                        Map<String, String> attrs = this.findIntactAttrs(tmp, false);
                        String id = attrs.get("id");
                        for (Map.Entry<String, String> entry : attrs.entrySet()) {
                            if (!entry.getKey().equals("id")) {
                                configMap.put(this.changeKey(entry.getKey()) + id, entry.getValue());
                            }
                        }
                    }
                    break;
                case "PCIE":
                case "RDMA":
                case "Switch":
                case "PortBond":
                case "FlowControl":
                case "PTPConfig":  //本配置及以上为终端配置项，以下为交换机配置项
                case "HQOSConfig":
                case "QOSConfig":
                    Map<String, String> attrs = this.findIntactAttrs(item, false);
                    for (Map.Entry<String, String> entry : attrs.entrySet()) {
                        configMap.put(this.changeKey(entry.getKey()), entry.getValue());
                    }
                    break;
                default: break;
            }
        }
        return configMap;
    }

    public List<AclConfigPO> loadAclConfig(ICDEntity hardware, Integer refHwId) throws Exception {
        if (!Constants.SWITCH.equalsIgnoreCase(hardware.getType())) {
            return null;
        }
        if (this.aclId == null) {
            this.aclId = this.configMgrDao.getMaxAclConfigEntityId();
            this.aclId++;
        }
        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(hardware.getId());
        for (ICDEntity item : childList) {
            if (item.getType().equals("ACLConfig")) {
                List<AclConfigPO> list = new ArrayList<>(40);
                List<ICDEntity> groupList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                for (ICDEntity group : groupList) {
                    Map<String, String> attrs = this.findIntactAttrs(group, false);
                    Integer groupId = MapUtils.getInteger(attrs, "GroupIndex", 0);
                    List<ICDEntity> ruleList = this.icdMgrDao.getICDEntitiesByPrntId(group.getId());
                    for (ICDEntity rule : ruleList) {
                        Map<String, String> ruleAttrs = this.findIntactAttrs(rule, false);
                        AclConfigPO po = new AclConfigPO();
                        po.setId(aclId);
                        po.setGroupId(groupId);
                        Integer ruleId = MapUtils.getInteger(ruleAttrs, "RuleID", null);
                        po.setRuleId(null == ruleId ? aclId : ruleId);
                        po.setHardwareId(refHwId);
                        po.setAclType(MapUtils.getString(ruleAttrs, "AclType", "Basic"));
                        po.setAction(MapUtils.getString(ruleAttrs, "Action", ""));
                        po.setProtocolType(MapUtils.getString(ruleAttrs, "ProtocolType", ""));
                        po.setSrcAny(MapUtils.getInteger(ruleAttrs, "SrcAny", 0));
                        po.setDstAny(MapUtils.getInteger(ruleAttrs, "DstAny", 0));
                        po.setSrcIpAddr(MapUtils.getString(ruleAttrs, "SrcIPAddr", ""));
                        po.setDstIpAddr(MapUtils.getString(ruleAttrs, "DstIPAddr", ""));
                        po.setSrcIpWildcard(MapUtils.getString(ruleAttrs, "SrcIPWildcard", ""));
                        po.setDstIpWildcard(MapUtils.getString(ruleAttrs, "DstIPWildcard", ""));
                        po.setSrcPort(MapUtils.getInteger(ruleAttrs, "SrcPort"));
                        po.setDstPort(MapUtils.getInteger(ruleAttrs, "DstPort"));
                        po.setSrcMacAddress(MapUtils.getString(ruleAttrs, "SrcMACAddress", ""));
                        po.setDstMacAddress(MapUtils.getString(ruleAttrs, "DstMACAddress", ""));
                        po.setSrcMacMask(MapUtils.getString(ruleAttrs, "SrcMACMask", ""));
                        po.setDstMacMask(MapUtils.getString(ruleAttrs, "DstMACMask", ""));
                        po.setVlanId(MapUtils.getString(ruleAttrs, "VLANID", ""));
                        list.add(po);
                        aclId++;
                    }
                }
                configMgrDao.insertAclConfigEntities(list);
                return list;
            }
        }
        return null;
    }

    public List<MirrorConfigPO> loadMirrorConfig(ICDEntity hardware, Integer refHwId) throws Exception {
        if (!Constants.SWITCH.equalsIgnoreCase(hardware.getType())) {
            return null;
        }
        if (this.mirrorId == null) {
            this.mirrorId = this.configMgrDao.getMaxMirrorConfigEntityId();
            this.mirrorId++;
        }
        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(hardware.getId());
        for (ICDEntity item : childList) {
            if (item.getType().equals("MIRRORINGConfig")) {
                List<MirrorConfigPO> list = new ArrayList<>(4);
                List<ICDEntity> groupList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                for (ICDEntity group : groupList) {
                    Map<String, String> attrs = this.findIntactAttrs(group, false);
                    Integer groupId = MapUtils.getInteger(attrs, "ID", 0);
                    Integer groupType = MapUtils.getInteger(attrs, "Type", 1);
                    Integer monitorId = null, monitorPort = null,
                            sourceId = null, sourcePort = null,
                            sourceDirection = null, sourceVlan = null;
                    List<ICDEntity> monitorList = this.icdMgrDao.getICDEntitiesByPrntId(group.getId());
                    for (ICDEntity tmp : monitorList) {
                        Map<String, String> monitorAttrs = this.findIntactAttrs(tmp, false);
                        if (tmp.getType().equalsIgnoreCase("MIRRORING_MONITORPORT")) {
                            monitorId = MapUtils.getInteger(monitorAttrs, "ID", 0);
                            monitorPort = MapUtils.getInteger(monitorAttrs, "Port");
                        }
                        else if (tmp.getType().equalsIgnoreCase("MIRRORING_MONITORPORT")) {
                            sourceId = MapUtils.getInteger(monitorAttrs, "ID");
                            sourcePort = MapUtils.getInteger(monitorAttrs, "PortID");
                            sourceDirection = MapUtils.getInteger(monitorAttrs, "Direction");
                            sourceVlan = MapUtils.getInteger(monitorAttrs, "VLANID");
                        }
                    }
                    MirrorConfigPO po = new MirrorConfigPO();
                    po.setId(mirrorId);
                    po.setHardwareId(refHwId);
                    po.setGroupId(groupId);
                    po.setGroupType(groupType);
                    po.setMonitorId(monitorId);
                    po.setMonitorPort(monitorPort);
                    po.setSourceId(sourceId);
                    po.setSourcePortId(sourcePort);
                    po.setSourcePortDirection(sourceDirection);
                    po.setSourcePortVlanId(sourceVlan);

                    list.add(po);
                    mirrorId++;
                }
                configMgrDao.insertMirrorConfigEntities(list);
                return list;
            }
        }
        return null;
    }

    public void loadVlanConfig(ICDEntity hardware, HardwarePO hd) throws Exception {
        if (!Constants.SWITCH.equalsIgnoreCase(hardware.getType())) {
            return;
        }
        if (this.vlanId == null) {
            this.vlanId = this.configMgrDao.getMaxVlanConfigEntityId();
            this.vlanId++;
        }
        if (this.macgroupId == null) {
            this.macgroupId = this.configMgrDao.getMaxVlanMacGroupEntityId();
            this.macgroupId++;
        }

        List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(hardware.getId());
        for (ICDEntity item : childList) {
            if (item.getType().equals("VLANConfig")) {
                Map<String, String> cfgAttrs = this.findIntactAttrs(item, false);
                hd.setVlanMode(MapUtils.getString(cfgAttrs, "VlanMode", "No-VLANS"));

                List<VlanConfigPO> vcList = new LinkedList<>();
                List<VlanMacGroupConfigPO> mgcList = new ArrayList<>(10);
                List<ICDEntity> groupList = this.icdMgrDao.getICDEntitiesByPrntId(item.getId());
                for (ICDEntity group : groupList) {
                    if (group.getType().equals("VLANSet")) {
                        List<ICDEntity> vlanList = this.icdMgrDao.getICDEntitiesByPrntId(group.getId());
                        boolean vlan1flag = false;  //默认添加 VLAN 1
                        Map<Integer, List<Integer>> portVlanMap = new HashMap<>();
                        Set<Integer> vlanSet = new HashSet<>();  //VLAN去重
                        for (ICDEntity tmp : vlanList) {
                            Map<String, String> attrs = this.findIntactAttrs(tmp, false);
                            Integer vlanId = MapUtils.getInteger(attrs, "VLANID", 1);
                            if (!vlanSet.add(vlanId)) {
                                continue;
                            }
                            VlanConfigPO po = new VlanConfigPO();
                            po.setVlanId(vlanId);
                            po.setVlanName(tmp.getName());
                            po.setState(MapUtils.getString(attrs, "State", "ON"));
                            po.setHardwareId(hd.getId());
                            /**
                             * 如果配置中存在VLAN 1，则不需另行添加
                             */
                            if (1 == vlanId) {
                                vlan1flag = true;
                                vcList.add(0, po);
                            } else {
                                vcList.add(po);
                            }
                            List<ICDEntity> pList = this.icdMgrDao.getICDEntitiesByPrntId(tmp.getId());
                            if (CollectionUtils.isNotEmpty(pList)) {
                                for (ICDEntity ptmp : pList) {
                                    Map<String, String> pAttrs = this.findIntactAttrs(ptmp, false);
                                    Integer portId = MapUtils.getInteger(pAttrs, "Content", -1);
                                    if (portId >= 0) {
                                        List<Integer> vlans = portVlanMap.get(portId);
                                        if (null == vlans) {
                                            vlans = new ArrayList<>();
                                            portVlanMap.put(portId, vlans);
                                        }
                                        vlans.add(po.getVlanId());
                                    }
                                }
                            }
                        }
                        for (Map.Entry<Integer, List<Integer>> entry : portVlanMap.entrySet()) {
                            String tmpVlan = "";
                            int i = 0;
                            for (Integer v : entry.getValue()) {
                                if (0 == i) {
                                    tmpVlan = tmpVlan + v;
                                } else {
                                    tmpVlan = tmpVlan + "," + v;
                                }
                                i++;
                            }
                            this.hdMgrDao.updateHwPortVlanByHwAndPort(hd.getId(), entry.getKey(), tmpVlan);
                        }
                        if (!vlan1flag) {
                            VlanConfigPO po = new VlanConfigPO(0, 1, "vlan_1", "ON", 1500, hd.getId());
                            vcList.add(0, po);
                        }
                        for (VlanConfigPO tmp : vcList) {
                            tmp.setId(vlanId++);
                        }
                    }
                    else if (group.getType().equals("MACGroupSet")) {
                        List<ICDEntity> macGroupList = this.icdMgrDao.getICDEntitiesByPrntId(group.getId());
                        for (ICDEntity tmp : macGroupList) {
                            Map<String, String> attrs = this.findIntactAttrs(tmp, false);
                            Integer groupId = MapUtils.getInteger(attrs, "GroupId");
                            List<ICDEntity> macList = this.icdMgrDao.getICDEntitiesByPrntId(tmp.getId());
                            for (ICDEntity macTmp : macList) {
                                Map<String, String> macAttrs = this.findIntactAttrs(macTmp, false);
                                VlanMacGroupConfigPO po = new VlanMacGroupConfigPO();
                                po.setId(macgroupId);
                                po.setGroupId(groupId);
                                po.setMac(MapUtils.getString(macAttrs, "Mac", ""));
                                po.setPrefixMask(MapUtils.getInteger(macAttrs, "PrefixMask", po.getMac().length()));
                                po.setHardwareId(hd.getId());
                                mgcList.add(po);
                                macgroupId++;
                            }
                        }
                    }
                }
                this.hdMgrDao.updateHardwareById(hd);  //更新设备的VLAN模式属性
                this.configMgrDao.insertVlanConfigEntities(vcList);
                this.configMgrDao.insertVlanMacGroupEntities(mgcList);
            }
        }
    }

    public void clearModel() throws Exception {
        this.hdMgrDao.clearHardwareInfo();
        this.appMgrDao.clearApplications();
    }

    private String changeKey(String key) {
        return key.replace("_", "").toLowerCase();
    }

    public List<ApplicationPO> loadApplications() throws Exception {
        if (this.appId == null) {
            this.appId = this.appMgrDao.getMaxAppEntityId();
            this.appId++;
        }

        List<ApplicationPO> list = new ArrayList<>(20);
        List<ICDEntity> allApps = this.icdMgrDao.getICDEntitiesByType("Application", Constants.ICD_VERSION);
        Set<String> guidSet = new HashSet<>();
        for (ICDEntity item : allApps) {
            ApplicationPO app = new ApplicationPO();
            app.setId(appId++);
            app.setName(item.getName());
            if (StringUtils.isNotEmpty(item.getGuid()) && guidSet.add(item.getGuid())) {
                app.setGuid(item.getGuid());
            } else {
                app.setGuid(CommonToolUtil.generateUUID());
            }

            Map<String, String> attrs = this.findIntactAttrs(item, false);
            app.setHardware(MapUtils.getString(attrs, "Hardware", ""));
            app.setHdType("");
//            app.setPeriod(MapUtils.getInteger(attrs, "Period", 0));
            app.setPartitionId(MapUtils.getInteger(attrs, "PartitionId", 1));
            app.setMemorySize(MapUtils.getString(attrs, "RequiredMemorySize", "100"));
            app.setCpu(MapUtils.getInteger(attrs, "CPU", 1));
            app.setCore(MapUtils.getInteger(attrs, "Core", 1));
            app.setIpAddress(MapUtils.getString(attrs, "IpAddress", ""));
            String macaddr = MapUtils.getString(attrs, "MacAddress", "");
            String macfromhd = cpuMacMap.get(app.getHardware() + "#" + app.getCpu());
            if (null != macfromhd) {
                if (!macfromhd.equals(macaddr)) {
                    Log.warn(String.format("AppInfo: Application[%s] has Illegal MAC Address[%s], diff from TopoInfo CPU config [%s]", item.getName(), macaddr, macfromhd));
                }
                app.setMacAddress(macfromhd);
            } else {
                app.setMacAddress(macaddr);
            }

            list.add(app);
        }
        this.appMgrDao.insertAppEntities(list);

        return list;
    }

    public List<MessagePO> loadMessages(List<ApplicationPO> appList) throws Exception {
        if (this.msgId == null) {
            this.msgId = this.msgMgrDao.getMaxMsgEntityId();
            this.msgId++;
        }
        Set<String> HwAppSet = new HashSet<>();
        for (ApplicationPO tmp : appList) {
            HwAppSet.add(tmp.getHardware() + tmp.getName());
        }
        List<ApplicationPO> destAppList = new ArrayList<>();
        List<MessagePO> list = new ArrayList<>(40);
        for (ApplicationPO app : appList) {
            List<ICDEntity> allPorts = this.icdMgrDao.getICDEntitiesByPrntGuid(app.getGuid(), Constants.ICD_VERSION);
            for (ICDEntity port : allPorts) {
                List<ICDEntity> allMessages = this.icdMgrDao.getICDEntitiesByPrntGuid(port.getGuid(), port.getVersion());
                for (ICDEntity msg : allMessages) {
                    List<ICDEntity> allDestinations = this.icdMgrDao.getICDEntitiesByPrntGuid(msg.getGuid(), msg.getVersion());
                    Map<String, String> attrs = this.findIntactAttrs(msg, false);
                    if (CollectionUtils.isEmpty(allDestinations)) {
                        MessagePO msgObj = this.buildMessagePO(msgId++, msg, attrs, port, app);
                        list.add(msgObj);
                    } else {
                        for (ICDEntity dest : allDestinations) {
                            MessagePO msgObj = this.buildMessagePO(msgId++, msg, attrs, port, app);
                            Map<String, String> destAttrs = this.findIntactAttrs(dest, false);
                            msgObj.setDestIp(MapUtils.getString(destAttrs, "IpAddress", ""));
                            msgObj.setDestMac(MapUtils.getString(destAttrs, "MacAddress", ""));
                            msgObj.setReceiveMode(MapUtils.getString(destAttrs, "RecvMode", ""));
                            msgObj.setDestApp(MapUtils.getString(destAttrs, "AppName", ""));
                            msgObj.setDestESName(MapUtils.getString(destAttrs, "Hardware", ""));
                            msgObj.setDestCpu(MapUtils.getInteger(destAttrs, "CPU", 1));
                            msgObj.setDestCore(MapUtils.getInteger(destAttrs, "Core", 1));
                            msgObj.setDestPartition(MapUtils.getInteger(destAttrs, "PartitionId", 1));
                            msgObj.setDestPort(MapUtils.getString(destAttrs, "PortId", msgObj.getPortId().toString()));
                            msgObj.setDestQpn(MapUtils.getString(destAttrs, "QPN"));
                            String macFromHw = cpuMacMap.get(msgObj.getDestESName() + "#" + msgObj.getDestCpu());
                            if (null != macFromHw) {
                                if (!macFromHw.equals(msgObj.getDestMac())) {
                                    Log.warn(String.format("Destination AppInfo: Application[%s] has Illegal MAC Address[%s], diff from TopoInfo CPU config [%s]", msgObj.getDestApp(), msgObj.getDestMac(), macFromHw));
                                }
                                msgObj.setDestMac(macFromHw);
                            }
                            list.add(msgObj);

                            if (HwAppSet.add(msgObj.getDestESName()+msgObj.getDestApp())) {
                                ApplicationPO dstApp = new ApplicationPO();
                                dstApp.setId(appId++);
                                dstApp.setName(msgObj.getDestApp());
                                dstApp.setGuid(CommonToolUtil.generateUUID());
                                dstApp.setHardware(msgObj.getDestESName());
                                dstApp.setHdType("");
                                dstApp.setPeriod(0);
                                dstApp.setPartitionId(msgObj.getDestPartition());
                                dstApp.setMemorySize("");
                                dstApp.setCpu(msgObj.getDestCpu());
                                dstApp.setCore(msgObj.getDestCore());
                                dstApp.setIpAddress(msgObj.getDestIp());
                                dstApp.setMacAddress(msgObj.getDestMac());
                                destAppList.add(dstApp);
                            }
                        }
                    }
                }
            }
        }
        this.appMgrDao.insertAppEntities(destAppList);
        this.msgMgrDao.insertMsgEntities(list);
        return list;
    }

    private List<ICDEntity> getAllHwsICDEntity(String parentTag, String version, int hierType) throws Exception {
        List<ICDEntity> allHws = new ArrayList<>(20);
        List<ICDEntity> topoList = this.icdMgrDao.getICDEntitiesByType(parentTag, version);
        for (ICDEntity tmpTopo : topoList) {
            List<ICDEntity> childList = this.icdMgrDao.getICDEntitiesByPrntId(tmpTopo.getId());
            if (1 == hierType) {
                if (CollectionUtils.isNotEmpty(childList)) {
                    allHws.addAll(childList);
                }
            } else {
                for (ICDEntity tmpChild : childList) {
                    List<ICDEntity> hwList = this.icdMgrDao.getICDEntitiesByPrntId(tmpChild.getId());
                    if (CollectionUtils.isNotEmpty(hwList)) {
                        allHws.addAll(hwList);
                    }
                }
            }
        }
        return allHws;
    }

    private MessagePO buildMessagePO(Integer msgId, ICDEntity msg, Map<String, String> attrs, ICDEntity port, ApplicationPO app) {
        MessagePO msgObj = new MessagePO();
        msgObj.setId(msgId++);
        msgObj.setName(msg.getName());
        msgObj.setGuid(msg.getGuid());
        msgObj.setMsgSize(MapUtils.getInteger(attrs, "MessageSize", 0));
        msgObj.setMsgType(MapUtils.getString(attrs, "MessageType", ""));
        msgObj.setQpType(MapUtils.getString(attrs, "QPType", ""));
        msgObj.setQpn(MapUtils.getString(attrs, "QPN", ""));
        msgObj.setPriority(MapUtils.getInteger(attrs, "Priority", 0));
        msgObj.setPeriod(MapUtils.getInteger(attrs, "Period", 0));
        msgObj.setTransIntervalMin(MapUtils.getInteger(attrs, "TransmissionIntervalMinimum", 0));
        msgObj.setAppId(app.getId());
        Map<String, String> portAttrs = this.findIntactAttrs(port, false);
        msgObj.setPortName(port.getName());
        msgObj.setPortId(MapUtils.getInteger(portAttrs, "PortId", 0));
        msgObj.setSendType(MapUtils.getString(portAttrs, "SendType", "Unicast"));

        return msgObj;
    }

}
