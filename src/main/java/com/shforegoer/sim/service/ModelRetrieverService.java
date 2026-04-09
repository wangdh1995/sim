package com.shforegoer.sim.service;

import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.repo.*;
import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.*;

/**
 * 设备（终端 EndSystems、交换机 Switches 等）模型管理服务
 */
public class ModelRetrieverService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(ModelRetrieverService.class);

    private AppMgrDaoImpl appMgrDao;

    private MessageMgrDaoImpl msgMgrDao;

    private HardwareMgrDaoImpl hdMgrDao;

    private ConfigurationMgrDaoImpl configMgrDao;

    public ModelRetrieverService() {
        this.setIcdMgrDao(this.context.getBean(ICDMgrDaoImpl.class));
        this.appMgrDao = this.context.getBean(AppMgrDaoImpl.class);
        this.msgMgrDao = this.context.getBean(MessageMgrDaoImpl.class);
        this.hdMgrDao = this.context.getBean(HardwareMgrDaoImpl.class);
        this.configMgrDao = this.context.getBean(ConfigurationMgrDaoImpl.class);
    }

    public ModelHierarchy findHardwares() {
        try {
            List<HardwarePO> list = this.hdMgrDao.findAllHardwares(null);
            if (CollectionUtils.isEmpty(list)) {
                return this.buildDefault();
            }

            BaseModel rt = new BaseModel("Device", "Root");
            ModelHierarchy root = new ModelHierarchy(rt);

            Map<String, List<ModelHierarchy>> map = new LinkedHashMap<>();
            for (HardwarePO item : list) {
                if (!map.containsKey(item.getType())) {
                    map.put(item.getType(), new ArrayList<>());
                }
                ModelHierarchy hdHier = new ModelHierarchy(new BaseModel(item.getId(), item.getName(), item.getType()));
                this.checkPortLink(hdHier, item.getId());     //检测设备的端口连接性
                map.get(item.getType()).add(hdHier);
            }
            List<ModelHierarchy> children = new ArrayList<>();
            map.entrySet().stream().forEach(entry->{
                ModelHierarchy category = new ModelHierarchy(new BaseModel(entry.getKey(), "Category"));
                category.setChildren(entry.getValue());
                children.add(category);
            });
            root.setChildren(children);
            return root;
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findHardwares SQL error.", se);
        }
        return buildDefault();
    }

    public List<AppEntity> findApplicationsByHardware(String hardware) {
        List<AppEntity> resList = new ArrayList<>();
        try {
            List<ApplicationPO> list = this.appMgrDao.findAllAppsByHardware(hardware);
            for (ApplicationPO item : list) {
                AppEntity app = new AppEntity(""+item.getId(), item.getName(), item.getGuid(), item.getHardware(),
                        ""+item.getPartitionId(), ""+item.getCpu(),""+item.getCore(),
                        item.getIpAddress(), item.getMacAddress(), ""+item.getPeriod());
                resList.add(app);
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findApplicationsByHardware SQL error.", se);
        }
        return resList;
    }

    public List<AppEntity> findApplicationByName(String appName) {
        List<AppEntity> resList = new ArrayList<>();
        try {
            List<ApplicationPO> list = this.appMgrDao.findAppByName(appName);
            for (ApplicationPO item : list) {
                AppEntity app = new AppEntity(""+item.getId(), item.getName(), ""+item.getId(), item.getHardware(),
                        ""+item.getPartitionId(), ""+item.getCpu(),""+item.getCore(),
                        item.getIpAddress(), item.getMacAddress(), ""+item.getPeriod());
                resList.add(app);
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findApplicationByName SQL error.", se);
        }
        return resList;
    }

    public List<MsgEntity> findMessagesByApp(String appId) {
        List<MsgEntity> resList = new ArrayList<>();
        try {
            List<MessagePO> list = this.msgMgrDao.findMessagesByAppId(Integer.valueOf(appId));
            for (MessagePO item : list) {
                MsgEntity msg = new MsgEntity(""+item.getId(), item.getName(), ""+item.getMsgSize(), item.getMsgType(),
                        item.getQpType(), item.getQpn(),""+item.getPriority(),""+item.getPeriod(), ""+item.getTransIntervalMin(),
                        item.getPortName(),""+item.getPortId(), item.getSendType(), item.getDestIp(), item.getDestMac(),
                        item.getReceiveMode(), item.getDestApp(), item.getDestESName(), item.getDestPort(),
                        ""+item.getDestCpu(), ""+item.getDestCore(), ""+item.getDestPartition(), item.getDestQpn());
                resList.add(msg);
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findMessagesByApp SQL error.", se);
        }
        return resList;
    }

    public List<SwPortEntity> findPortsByHardware(String hardware, String hdType) {
        List<SwPortEntity> resList = new ArrayList<>();
        try {
            List<HardwarePO> hdList = this.hdMgrDao.findHardwareByNameAndType(hardware, hdType);
            if (CollectionUtils.isEmpty(hdList)) {
                return resList;
            }

            List<HardwarePortPO> list = this.hdMgrDao.findAllPortsByHardware(hdList.get(0).getId());
            for (HardwarePortPO item : list) {
                SwPortEntity port = new SwPortEntity(""+item.getId(), ""+item.getPortIndex(),item.getName(),
                        item.getSpeed(), item.getMedium(),item.getLinkedHwName(),item.getLinkedHwPort(),item.getLinkType(),
                        item.getMac(),""+item.getState(),item.getAclGroupList(),item.getPvid(), item.getTrunkMode(),
                        ""+item.getLfc(), CommonToolUtil.int2BinStr(item.getPfc()),""+item.getPfcType(),
                        ""+item.getLfcThh(),""+item.getLfcThl(), ""+item.getPfcThh0(),
                        ""+item.getPfcThl0(), ""+item.getPfcThh1(), ""+item.getPfcThl1(),
                        ""+item.getPfcThh2(), ""+item.getPfcThl2(), ""+item.getPfcThh3(),
                        ""+item.getPfcThl3(),""+item.getEcn(), ""+item.getEcnThh(), ""+item.getEcnThl(),
                        item.getPtpMode(), ""+item.getPeriod(), ""+item.getAccuracy());
                resList.add(port);

            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findPortsByHardware SQL error.", se);
        }
        return resList;
    }

    public List<SwVlanEntity> findVlanByHardware(Integer hardwareId) {
        List<SwVlanEntity> resList = new ArrayList<>();
        try {
            List<VlanConfigPO> vlanList = this.configMgrDao.selectVlanConfigByHardware(hardwareId);
            if (CollectionUtils.isEmpty(vlanList)) {
                return resList;
            }
            for (VlanConfigPO tmp : vlanList) {
                SwVlanEntity vlan = new SwVlanEntity(""+tmp.getId(), ""+tmp.getVlanId(),
                        tmp.getVlanName(), tmp.getState(),""+tmp.getMtu());
                resList.add(vlan);
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findVlanByHardware SQL error.", se);
        }
        return resList;
    }

    public List<SwVlanMacGroupEntity> findVlanMacGroupByHardware(Integer hardwareId) {
        List<SwVlanMacGroupEntity> resList = new ArrayList<>();
        try {
            List<VlanMacGroupConfigPO> macGroupList = this.configMgrDao.selectVlanMacGroupByHardware(hardwareId);
            if (CollectionUtils.isEmpty(macGroupList)) {
                return resList;
            }
            for (VlanMacGroupConfigPO tmp : macGroupList) {
                SwVlanMacGroupEntity vlanMacGroup = new SwVlanMacGroupEntity(""+tmp.getId(),
                        tmp.getMac(), ""+tmp.getPrefixMask(),""+tmp.getGroupId());
                resList.add(vlanMacGroup);
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findVlanMacGroupByHardware SQL error.", se);
        }
        return resList;
    }

    public List<SwVlanGroupMappingEntity> findVlanGroupMappingByHardware(Integer hardwareId) {
        List<SwVlanGroupMappingEntity> resList = new ArrayList<>();
        try {
            List<VlanGroupMapConfigPO> macGroupMapList = this.configMgrDao.selectMacGroupVlanMapByHardware(hardwareId);
            if (CollectionUtils.isEmpty(macGroupMapList)) {
                return resList;
            }
            for (VlanGroupMapConfigPO tmp : macGroupMapList) {
                SwVlanGroupMappingEntity vlanGroupMap = new SwVlanGroupMappingEntity("" + tmp.getId(),
                        "" + tmp.getGroupId(), "" + tmp.getVlanId());
                resList.add(vlanGroupMap);
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findVlanGroupMappingByHardware SQL error.", se);
        }
        return resList;
    }

    public List<SwAclEntity> findAclConfigsByHardware(Integer hardwareId, String type) {
        List<SwAclEntity> resList = new ArrayList<>();
        try {
            List<AclConfigPO> aclList = this.configMgrDao.selectAclConfigByHardware(hardwareId);
            if (CollectionUtils.isEmpty(aclList)) {
                return resList;
            }
            for (AclConfigPO tmp : aclList) {
                if (tmp.getAclType().equalsIgnoreCase(type)) {
                    SwAclEntity app = new SwAclEntity(""+tmp.getId(), ""+tmp.getGroupId(),
                            ""+tmp.getRuleId(),tmp.getAction(),tmp.getProtocolType(),""+tmp.getSrcAny(),
                            ""+tmp.getDstAny(),tmp.getSrcIpAddr(),tmp.getDstIpAddr(),tmp.getSrcIpWildcard(),
                            tmp.getDstIpWildcard(), ""+tmp.getSrcPort(), ""+tmp.getDstPort(), tmp.getSrcMacAddress(),tmp.getDstMacAddress(),tmp.getSrcMacMask(),
                            tmp.getDstMacMask(),tmp.getVlanId());
                    resList.add(app);
                }
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService findAclConfigsByHardware SQL error.", se);
        }
        return resList;
    }

    protected ModelHierarchy buildDefault() {
        ModelHierarchy rt = new ModelHierarchy(new BaseModel("Model not exist", "Root"));
        List<ModelHierarchy> second = new ArrayList<>();
        second.add(new ModelHierarchy(new BaseModel("Model not exist", "Category")));
        rt.setChildren(second);
        return rt;
    }

    /**
     * 检测设备的端口连接性
     * @param hardware
     * @param hardwareId
     */
    protected void checkPortLink(ModelHierarchy hardware, Integer hardwareId) {
        try {
            List<HardwarePortPO> ports = this.hdMgrDao.findAllPortsByHardware(hardwareId);
            boolean linked = false;
            for (HardwarePortPO item : ports) {
                if (StringUtils.isNotEmpty(item.getLinkedHwName())) {
                    linked = true;
                    break;
                }
            }
            if (!linked) {
                hardware.getModel().setName(hardware.getName() + " [X]");
            }
        } catch (SQLException se) {
            Log.error("ModelRetrieverService checkPortLink SQL error.", se);
        }
    }

    public static class ModelHierarchy {
        private ModelHierarchy parent;

        private List<ModelHierarchy> children;

        private BaseModel model;

        public String toString() {
            return this.getModel().getName() + " [" + this.getModel().getType() + "]";
        }

        /**
         * @param model
         */
        public ModelHierarchy(BaseModel model) {
            this.model = model;
        }

        public Integer getId() {
            return this.model.getId();
        }

        public String getName() {
            return this.model.getName();
        }

        public String getType() {
            return this.model.getType();
        }

        public BaseModel getModel() {
            return this.model;
        }

        public ModelHierarchy getParent() {
            return this.parent;
        }

        public void setParent(ModelHierarchy parent) {
            this.parent = parent;
        }

        public List<ModelHierarchy> getChildren() {
            if (null == this.children) {
                this.children = new ArrayList<>();
            }
            return children;
        }

        public void setChildren(List<ModelHierarchy> children) {
            this.children = children;
        }
    }

}
