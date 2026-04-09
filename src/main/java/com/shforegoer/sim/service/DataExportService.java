package com.shforegoer.sim.service;

import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.model.SwitchParamBO;
import com.shforegoer.sim.model.enums.PortBondEnum;
import com.shforegoer.sim.model.export.*;
import com.shforegoer.sim.repo.*;
import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class DataExportService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(DataExportService.class);

    private AppMgrDaoImpl appMgrDao;

    private MessageMgrDaoImpl msgMgrDao;

    private HardwareMgrDaoImpl hdMgrDao;

    private ConfigurationMgrDaoImpl configMgrDao;

    private SimulationDaoImpl simDao;

    private HwTableDaoImpl hwTableDao;

    private HardwareService hdService = new HardwareService();

    public DataExportService() {
        this.setIcdMgrDao(this.context.getBean(ICDMgrDaoImpl.class));
        this.appMgrDao = this.context.getBean(AppMgrDaoImpl.class);
        this.msgMgrDao = this.context.getBean(MessageMgrDaoImpl.class);
        this.hdMgrDao = this.context.getBean(HardwareMgrDaoImpl.class);
        this.configMgrDao = this.context.getBean(ConfigurationMgrDaoImpl.class);
        this.hwTableDao = this.context.getBean(HwTableDaoImpl.class);
        this.simDao = this.context.getBean(SimulationDaoImpl.class);
    }

    public List<SwitchDO> findAllSwitches() {
        List<SwitchDO> rList = new ArrayList<>();
        try {
            List<HardwarePO> hardwareList = hdMgrDao.findAllHardwares(1);
            if (CollectionUtils.isEmpty(hardwareList)) {
                return new ArrayList();
            }
            for (HardwarePO tmp : hardwareList) {
                if (Constants.SWITCH.equalsIgnoreCase(tmp.getType())) {
                    SwitchDO switchDO = new SwitchDO(tmp);
                    switchDO.setGuid(CommonToolUtil.generateUUID());
                    switchDO.setPortList(buildPortList(tmp));
                    switchDO.setAclMap(buildAclMap(tmp));
                    switchDO.setMirrorList(buildMirrorList(tmp));
                    switchDO.setQosConfig(buildQosConfig(tmp));
                    switchDO.setVlanConfig(buildVlanList(tmp));
                    switchDO.setMacGroupMap(buildMacGroupMap(tmp));
                    rList.add(switchDO);
                }
            }
        } catch (Exception e) {
            Log.error("DataExportService findAllSwitches error.", e);
        }
        return rList;
    }

    protected List<PhysPortDO> buildPortList(HardwarePO hd) {
        List<PhysPortDO> rList = new ArrayList<>();
        try {
            List<HardwarePortPO> pList = this.hdMgrDao.findAllPortsByHardware(hd.getId());
            for (HardwarePortPO tmp : pList) {
                //TODO (lemo)临时去掉连接终端B口的连线
                /*if ("B".equalsIgnoreCase(tmp.getLinkedHwPort())) {
                    tmp.setLinkedHwPort("");
                    tmp.setLinkedHwName("");
                }*/
                PhysPortDO pDO = new PhysPortDO(tmp);
                pDO.setGuid(CommonToolUtil.generateUUID());
                rList.add(pDO);
            }
        } catch (Exception e) {}
        return rList;
    }

    protected Map<Integer, List<AclRuleDO>> buildAclMap(HardwarePO hd) {
        Map<Integer, List<AclRuleDO>> rMap = new LinkedHashMap<>();
        try {
            List<AclConfigPO> aList = this.configMgrDao.selectAclConfigByHardware(hd.getId());
            for (AclConfigPO tmp : aList) {
                AclRuleDO pDO = new AclRuleDO(tmp);
                List<AclRuleDO> ruleList = rMap.get(tmp.getGroupId());
                if (null == ruleList) {
                    ruleList = new ArrayList<>();
                    rMap.put(tmp.getGroupId(), ruleList);
                }
                ruleList.add(pDO);
            }
        } catch (Exception e) {}
        return rMap;
    }

    protected List<MirroringDO> buildMirrorList(HardwarePO hd) {
        List<MirroringDO> rList = new ArrayList<>();
        try {
            List<MirrorConfigPO> mList = this.configMgrDao.selectMirrorConfigByHardware(hd.getId());
            for (MirrorConfigPO tmp : mList) {
                MirroringDO pDO = new MirroringDO(tmp);
                rList.add(pDO);
            }
        } catch (Exception e) {}
        return rList;
    }

    protected QosConfigDO buildQosConfig(HardwarePO hd) {
        SwitchParamBO switchParamBO = this.hdService.findSwConfigByHardwareId(hd.getId());
        if (null == switchParamBO) {
            switchParamBO = new SwitchParamBO();
            switchParamBO.setIngressschedulescheme("SP");
            switchParamBO.setEgressschedulescheme("SP");
            switchParamBO.setHqosmode("0");
            switchParamBO.setL0nodescheme("SP");
            switchParamBO.setL1nodescheme("SP");
            switchParamBO.setL2nodescheme("SP");
            switchParamBO.setL3nodescheme("SP");
            switchParamBO.setL4groupnodescheme("SP");
            switchParamBO.setL4queuegroupscheme("SP");
            switchParamBO.setIngresspriorityqueuecapacity("1000000");
            switchParamBO.setEgresspriorityqueuecapacity("1000000");
            switchParamBO.setIngresspriorityqueuedepth1(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth2(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth3(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth4(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth5(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth6(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth7(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setIngresspriorityqueuedepth8(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth1(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth2(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth3(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth4(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth5(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth6(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth7(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
            switchParamBO.setEgresspriorityqueuedepth8(""+Constants.DEFAULT_SW_QUEUE_DEPTH);
        }
        QosConfigDO config = new QosConfigDO(switchParamBO);
        return config;
    }

    protected List<VlanConfigDO> buildVlanList(HardwarePO hd) {
        List<VlanConfigDO> rList = new ArrayList<>();
        try {
            List<VlanConfigPO> vList = this.configMgrDao.selectVlanConfigByHardware(hd.getId());
            List<VlanGroupMapConfigPO> mList = this.configMgrDao.selectMacGroupVlanMapByHardware(hd.getId());
            Map<Integer, List<VlanGroupMapConfigPO>> vlanMap = new HashMap<>();
            if (CollectionUtils.isNotEmpty(mList)) {
                vlanMap = mList.stream().collect(Collectors.groupingBy(VlanGroupMapConfigPO::getVlanId));
            }
            if (CollectionUtils.isEmpty(vList)) {
                return rList;
            }
            List<HardwarePortPO> pList = this.hdMgrDao.findAllPortsByHardware(hd.getId());
            Map<String, List<Integer>> vlanPortMap = new HashMap<>();
            for (HardwarePortPO tmp : pList) {
                List<String> vlans = this.parsePvid(tmp.getPvid());
                for (String vlan : vlans) {
                    List<Integer> tList = vlanPortMap.get(vlan);
                    if (null == tList) {
                        tList = new ArrayList<>();
                        vlanPortMap.put(vlan, tList);
                    }
                    tList.add(tmp.getPortIndex());
                }
            }
            for (VlanConfigPO tmp : vList) {
                VlanConfigDO pDO = new VlanConfigDO(tmp);
                pDO.setMacGroupList(linkGroupId(vlanMap.get(tmp.getVlanId())));
                pDO.setPortList(vlanPortMap.get(tmp.getVlanId().toString()));
                rList.add(pDO);
            }
        } catch (Exception e) {}
        return rList;
    }

    private List<String> parsePvid(String pvid) {
        List<String> resList = new ArrayList<>();
        if (StringUtils.isBlank(pvid)) {
            return resList;
        }
        pvid = pvid.replaceAll("，",",");
        String[] arr = pvid.split(",");
        for (String tmp : arr) {
            if (StringUtils.isNotBlank(tmp)) {
                resList.add(tmp);
            }
        }
        return resList;
    }

    private String linkGroupId(List<VlanGroupMapConfigPO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (VlanGroupMapConfigPO tmp : list) {
            sb.append(tmp.getGroupId()).append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    protected Map<Integer, List<MacGroupDO>> buildMacGroupMap(HardwarePO hd) {
        Map<Integer, List<MacGroupDO>> rMap = new LinkedHashMap<>();
        try {
            List<VlanMacGroupConfigPO> gList = this.configMgrDao.selectVlanMacGroupByHardware(hd.getId());
            for (VlanMacGroupConfigPO tmp : gList) {
                MacGroupDO gDO = new MacGroupDO(tmp);
                List<MacGroupDO> macList = rMap.get(tmp.getGroupId());
                if (null == macList) {
                    macList = new ArrayList<>();
                    rMap.put(tmp.getGroupId(), macList);
                }
                macList.add(gDO);
            }
        } catch (Exception e) {}
        return rMap;
    }

    public List<EndSystemDO> findAllEndSystem() {
        List<EndSystemDO> rList = new ArrayList<>();
        try {
            List<HardwarePO> hardwareList = hdMgrDao.findAllHardwares(1);
            if (CollectionUtils.isEmpty(hardwareList)) {
                return new ArrayList();
            }

            for (HardwarePO tmp : hardwareList) {
                if (Constants.ENDSYSTEM.equalsIgnoreCase(tmp.getType())) {
                    List<HardwareConfigPO> configs = this.hdMgrDao.selectConfigsByHardware(tmp.getId());
                    Map<String, String> map = new HashMap<>();
                    for (HardwareConfigPO po : configs) {
                        map.put(po.getParam(), po.getValue());
                    }

                    EndSystemDO esDO = new EndSystemDO(tmp);
                    esDO.setGuid(CommonToolUtil.generateUUID());
                    esDO.setCpuList(buildCpuList(map));

                    esDO.setPciePeriod(MapUtils.getInteger(map,"pcieperiod", 1000));
                    esDO.setPcieDepth(MapUtils.getInteger(map,"pciedepth", 1000));

                    esDO.setMaxSQwqe(MapUtils.getInteger(map,"maxsqwqe", 1000));
                    esDO.setMaxRQwqe(MapUtils.getInteger(map,"maxrqwqe", 1000));
                    esDO.setMaxCQwqe(MapUtils.getInteger(map,"maxcqwqe", 1000));

                    esDO.setDepth0(MapUtils.getInteger(map,"depth0", 1000));
                    esDO.setMaxbandwidth0(MapUtils.getString(map,"maxbandwidth0", "1000"));
                    esDO.setDepth1(MapUtils.getInteger(map,"depth1", 1000));
                    esDO.setMaxbandwidth1(MapUtils.getString(map,"maxbandwidth1", "1000"));
                    esDO.setDepth3(MapUtils.getInteger(map,"depth3", 1000));
                    esDO.setMaxbandwidth3(MapUtils.getString(map,"maxbandwidth3", "1000"));

                    esDO.setCongestDrop(MapUtils.getInteger(map,"congestdrop", 0));
                    esDO.setArbiterPrio(MapUtils.getInteger(map,"arbiterprio", 0));

                    String mode = MapUtils.getString(map,"mode", PortBondEnum.M0.getName());
                    String code = PortBondEnum.getCodeByName(mode);
                    esDO.setMode(StringUtils.isEmpty(code) ? 0 : Integer.valueOf(code));

                    esDO.setLfc(MapUtils.getInteger(map,"lfc", 1));
                    esDO.setLfcthh(MapUtils.getString(map,"lfcthh"));
                    esDO.setLfcthl(MapUtils.getString(map,"lfcthl"));
                    esDO.setPfc(MapUtils.getString(map,"pfc", "0000"));
                    esDO.setPfcType(MapUtils.getString(map,"pfctype", "VLAN-Based"));
                    esDO.setPfcthh0(MapUtils.getString(map,"pfcthh0"));
                    esDO.setPfcthl0(MapUtils.getString(map,"pfcthl0"));
                    esDO.setPfcthh1(MapUtils.getString(map,"pfcthh1"));
                    esDO.setPfcthl1(MapUtils.getString(map,"pfcthl1"));
                    esDO.setPfcthh2(MapUtils.getString(map,"pfcthh2"));
                    esDO.setPfcthl2(MapUtils.getString(map,"pfcthl2"));
                    esDO.setPfcthh3(MapUtils.getString(map,"pfcthh3"));
                    esDO.setPfcthl3(MapUtils.getString(map,"pfcthl3"));

                    esDO.setPtpmode(MapUtils.getString(map,"ptpmode", ""));
                    esDO.setPtpperiod(MapUtils.getInteger(map,"ptpperiod", 100));
                    esDO.setPtpaccuracy(MapUtils.getFloat(map,"ptpaccuracy", 1.0f));

                    esDO.setPortList(buildESPortList(tmp));
                    rList.add(esDO);
                }
            }
        } catch (Exception e) {
            Log.error("DataExportService findAllEndSystem error.", e);
        }
        return rList;
    }

    protected List<CpuInfoDO> buildCpuList(Map<String, String> map) {
        List<CpuInfoDO> rList = new ArrayList();
        try {
            Integer cpuNum = MapUtils.getInteger(map, "CPUNum", 0);
            for (int i = 0; i < cpuNum; i++) {
                String name = MapUtils.getString(map, "CPU#" + i + "_Name", "");
                Integer core = MapUtils.getInteger(map, "CPU#" + i + "_Core", 1);
                String mac = MapUtils.getString(map, "CPU#" + i + "_Mac", "");
                CpuInfoDO cpu = new CpuInfoDO(name, core, mac);
                rList.add(cpu);
            }
        } catch (Exception e) {

        }
        return rList;
    }

    protected List<PhysPortDO> buildESPortList(HardwarePO hd) {
        List<PhysPortDO> rList = new ArrayList<>();
        try {
            List<HardwarePortPO> pList = this.hdMgrDao.findAllPortsByHardware(hd.getId());
            for (HardwarePortPO tmp : pList) {
                PhysPortDO pDO = new PhysPortDO(tmp);
                pDO.setGuid(CommonToolUtil.generateUUID());
                if (tmp.getName().endsWith("_B")) {
                    pDO.setNetwork("B");
                } else {
                    pDO.setNetwork("A");
                }
                if (StringUtils.isEmpty(pDO.getMac())) {
                    pDO.setMac(CommonToolUtil.generateMAC());
                }
                rList.add(pDO);
            }
        } catch (Exception e) {}
        return rList;
    }

    public List<ApplicationDO> findAllApplications() {
        List<ApplicationDO> rList = new ArrayList<>();
        try {
            List<ApplicationPO> appList = this.appMgrDao.findAllApplications();
            if (CollectionUtils.isEmpty(appList)) {
                return new ArrayList();
            }
            for (ApplicationPO tmp : appList) {
                ApplicationDO appDO = new ApplicationDO(tmp);
                appDO.setTxPortList(buildTxPortList(tmp));
                rList.add(appDO);
            }
        } catch (Exception e) {
            Log.error("DataExportService findAllApplications error.", e);
        }
        return rList;
    }

    protected List<TxPortDO> buildTxPortList(ApplicationPO app) {
        List<TxPortDO> rList = new ArrayList();
        try {
            List<MessagePO> msgList = this.msgMgrDao.findMessagesByAppId(app.getId());
            if (CollectionUtils.isEmpty(msgList)) {
                return rList;
            }
            Map<String, List<MessagePO>> portMap = msgList.stream().collect(Collectors.groupingBy(MessagePO::getPortName));
            for (Map.Entry<String, List<MessagePO>> tmp : portMap.entrySet()) {
                MessagePO first = tmp.getValue().get(0);
                TxPortDO txPortDO = new TxPortDO(CommonToolUtil.generateUUID(), tmp.getKey(), "Source", first.getPortId(), first.getPeriod());
                List<MessageDO> mList = new ArrayList<>();
                Map<String, List<MessagePO>> groupMap = tmp.getValue().stream().collect(Collectors.groupingBy(MessagePO::getName));
                for (Map.Entry<String, List<MessagePO>> row : groupMap.entrySet()) {
                    List<MessagePO> destList = row.getValue();
                    MessagePO send = destList.get(0);
                    MessageDO msgDO = new MessageDO(send);
                    if (!"Broadcast".equalsIgnoreCase(msgDO.getSendType())) {
                        List<DestPortDO> dList = new ArrayList<>();
                        for (MessagePO item : destList) {
                            //过滤掉无接收终端的消息
                            if (StringUtils.isNotEmpty(item.getDestESName())) {
                                DestPortDO dpDO = new DestPortDO(item);
                                dpDO.setGuid(CommonToolUtil.generateUUID());
                                dList.add(dpDO);
                            }
                        }
                        msgDO.setDestList(dList);
                    }
                    mList.add(msgDO);
                }
                txPortDO.setMsgList(mList);
                rList.add(txPortDO);
            }
        } catch (Exception e) {
            Log.error("DataExportService buildTxPortList error.", e);
        }
        return rList;
    }

    public SwitchNetConfigDO findSwitchNetConfig() {
        SwitchNetConfigDO snc = new SwitchNetConfigDO();
        snc.setHwRouteMap(buildRouteMap());
        snc.setHwArpMap(buildArpMap());
        snc.setHwMacMap(buildMacMap());
        snc.setMsgLinkList(buildMsgLinks());
        return snc;
    }

    protected Map<String, List<RouteDO>> buildRouteMap() {
        Map<String, List<RouteDO>> rmap = new HashMap<>();
        try {
            Integer latestExeId = simDao.getMaxExecutionEntityId();
            List<TableRoutePO> list = hwTableDao.findAllRouteTableByExeId(latestExeId);
            for (TableRoutePO tmp : list) {
                List<RouteDO> mList = rmap.get(tmp.getHwName());
                if (null == mList) {
                    mList = new ArrayList<>();
                    rmap.put(tmp.getHwName(), mList);
                }
                RouteDO item = new RouteDO(tmp.getDestIP(), tmp.getMask(), tmp.getNextHop(), tmp.getMetric());
                mList.add(item);
            }
            return rmap;
        } catch (Exception e) {
            Log.error("DataExportService buildRouteMap error.", e);
        }
        return new HashMap<>();
    }

    protected Map<String, List<ArpItemDO>> buildArpMap() {
        Map<String, List<ArpItemDO>> rmap = new HashMap<>();
        try {
            Integer latestExeId = simDao.getMaxExecutionEntityId();
            List<TableArpPO> list = hwTableDao.findAllArpTableByExeId(latestExeId);
            for (TableArpPO tmp : list) {
                List<ArpItemDO> mList = rmap.get(tmp.getHwName());
                if (null == mList) {
                    mList = new ArrayList<>();
                    rmap.put(tmp.getHwName(), mList);
                }
                ArpItemDO item = new ArpItemDO(tmp.getIp(), tmp.getPhyAddr(), tmp.getAge());
                mList.add(item);
            }
            return rmap;
        } catch (Exception e) {
            Log.error("DataExportService buildArpMap error.", e);
        }
        return new HashMap<>();
    }

    protected Map<String, List<MacItemDO>> buildMacMap() {
        Map<String, List<MacItemDO>> rmap = new HashMap<>();
        try {
            Integer latestExeId = simDao.getMaxExecutionEntityId();
            List<TableMacPO> list = hwTableDao.findAllMacTableByExeId(latestExeId);
            for (TableMacPO tmp : list) {
                List<MacItemDO> mList = rmap.get(tmp.getHwName());
                if (null == mList) {
                    mList = new ArrayList<>();
                    rmap.put(tmp.getHwName(), mList);
                }
                MacItemDO item = new MacItemDO(tmp.getPhyAddr(), ""+tmp.getPort(), tmp.getVlanId());
                mList.add(item);
            }
            return rmap;
        } catch (Exception e) {
            Log.error("DataExportService buildMacMap error.", e);
        }
        return new HashMap<>();
    }

    protected List<MsgLinkDO> buildMsgLinks() {
        return new ArrayList<>();
    }
}
