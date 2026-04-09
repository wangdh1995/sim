package com.shforegoer.sim.service;

import com.shforegoer.sim.model.*;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.repo.AppMgrDaoImpl;
import com.shforegoer.sim.repo.ConfigurationMgrDaoImpl;
import com.shforegoer.sim.repo.HardwareMgrDaoImpl;
import com.shforegoer.sim.repo.MessageMgrDaoImpl;
import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class EntityDataManageService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(EntityDataManageService.class);

    private HardwareMgrDaoImpl hardwareMgrDao;

    private ConfigurationMgrDaoImpl configMgrDao;

    private AppMgrDaoImpl appMgrDao;

    private MessageMgrDaoImpl msgMgrDao;

    private HardwareService hardwareService = new HardwareService();

    public EntityDataManageService() {
        hardwareMgrDao = this.context.getBean(HardwareMgrDaoImpl.class);
        configMgrDao = this.context.getBean(ConfigurationMgrDaoImpl.class);
        appMgrDao = this.context.getBean(AppMgrDaoImpl.class);
        msgMgrDao = this.context.getBean(MessageMgrDaoImpl.class);
    }

    public AppEntity addOrUpdateAppEntity(AppEntity obj) {
        try {
            boolean isAdd = false;
            ApplicationPO app = new ApplicationPO();
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer appId = this.appMgrDao.getMaxAppEntityId();
                appId++;
                app.setId(appId);
                app.setGuid(CommonToolUtil.generateUUID());
                obj.setGid(appId.toString());
                obj.setAppid(app.getGuid());
                isAdd = true;
            } else {
                app.setId(Integer.valueOf(obj.getGid()));
            }
            app.setName(obj.getName());
            app.setHardware(obj.getHardware());
            app.setHdType("");
            app.setPeriod(0);
            app.setPartitionId(Integer.valueOf(obj.getPartitionid()));
            app.setCpu(Integer.valueOf(obj.getCpu()));
            app.setCore(Integer.valueOf(obj.getCore()));
            app.setIpAddress(obj.getIpaddress());
            app.setMacAddress(obj.getMacaddress());

            if (isAdd) {
                List<ApplicationPO> list = Arrays.asList(app);
                this.appMgrDao.insertAppEntities(list);
            } else {
                this.appMgrDao.updateAppEntity(app);
                List<MessagePO> msgList = this.msgMgrDao.findMessagesByDestApp(app.getName());
                for (MessagePO tmp : msgList) {
                    tmp.setDestCpu(app.getCpu());
                    tmp.setDestCore(app.getCore());
                    tmp.setDestPartition(app.getPartitionId());
                    tmp.setDestIp(app.getIpAddress());
                    tmp.setDestMac(app.getMacAddress());
                    this.msgMgrDao.updateMsgEntity(tmp);
                }
            }
        } catch (Exception e) {
            Log.error("EntityDataManageService addOrUpdateAppEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteAppEntity(Integer appId) {
        Integer res = -1;
        try {
            this.msgMgrDao.deleteMessagesByAppId(appId);
            res = this.appMgrDao.deleteApplicationById(appId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteAppEntity error", se);
        }
        return res;
    }

    public MsgEntity addOrUpdateMsgEntity(MsgEntity obj) {
        try {
            boolean isAdd = false;
            MessagePO msg = new MessagePO();
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer msgId = this.msgMgrDao.getMaxMsgEntityId();
                msgId++;
                msg.setGuid(CommonToolUtil.generateUUID());
                msg.setId(msgId);
                obj.setGid(msgId.toString());
                isAdd = true;
            } else {
                List<MessagePO> list = this.msgMgrDao.findMessagesByName(obj.getName());
                msg = list.get(0);
            }
            msg.setName(obj.getName());
            msg.setMsgSize(Integer.valueOf(obj.getMsgsize()));
            msg.setMsgType(obj.getMsgtype());
            msg.setQpType(obj.getQptype());
            msg.setQpn(obj.getQpn());
            msg.setPriority(Integer.valueOf(obj.getPriority()));
            msg.setPeriod(Integer.valueOf(obj.getPeriod()));
            msg.setTransIntervalMin(Integer.valueOf(obj.getTransintervalmin()));
            msg.setPortName(obj.getPortname());
            msg.setPortId(Integer.valueOf(obj.getPortid()));
            msg.setSendType(obj.getSendtype());
            msg.setAppId(Integer.valueOf(obj.getAppid()));
            msg.setDestIp(obj.getDestip());
            msg.setDestMac(obj.getDestmac());
            msg.setReceiveMode(obj.getReceivemode());
            msg.setDestApp(obj.getDestapp());
            msg.setDestESName(obj.getDestesname());
            msg.setDestPort(obj.getDestport());
            msg.setDestCpu(StringUtils.isEmpty(obj.getDestcpu()) ? -1 : Integer.valueOf(obj.getDestcpu()));
            msg.setDestCore(StringUtils.isEmpty(obj.getDestcore()) ? -1 : Integer.valueOf(obj.getDestcore()));
            msg.setDestPartition(StringUtils.isEmpty(obj.getDestpartition()) ? -1 : Integer.valueOf(obj.getDestpartition()));
            msg.setDestQpn(obj.getDestqpn());

            if (isAdd) {
                List<MessagePO> list = Arrays.asList(msg);
                this.msgMgrDao.insertMsgEntities(list);
            } else {
                this.msgMgrDao.updateMsgEntity(msg);
            }
        } catch (Exception e) {
            Log.error("EntityDataManageService addOrUpdateMsgEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteMsgEntity(Integer msgId) {
        Integer res = -1;
        try {
            res = this.msgMgrDao.deleteMessageById(msgId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteMsgEntity error", se);
        }
        return res;
    }

    public SwPortEntity addOrUpdateSwPortEntity(SwPortEntity obj, Integer hardwareId, Boolean changedLink) throws IOException {
        try {
            boolean isAdd = false;
            HardwarePortPO portPO = new HardwarePortPO();
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer portId = this.hardwareMgrDao.getMaxHwPortEntityId();
                portId++;
                portPO.setId(portId);
                obj.setGid(portId.toString());
                isAdd = true;
            } else {
                portPO.setId(Integer.valueOf(obj.getGid()));
            }
            portPO.setName(obj.getName());
            portPO.setPortIndex(Integer.valueOf(obj.getPortindex()));
            portPO.setSpeed(obj.getSpeed());
            portPO.setMedium(obj.getMedium());
            portPO.setLinkedHwName(obj.getLinkedhwname());
            portPO.setLinkedHwPort(obj.getLinkedhwport());
            portPO.setLinkType(obj.getLinktype());
            portPO.setMac(obj.getMac());
            portPO.setState(obj.getState());
            portPO.setAclGroupList(obj.getAclgrouplist());
            portPO.setPvid(obj.getPvid());
            portPO.setTrunkMode(obj.getTrunkmode());
            portPO.setLfc(Integer.valueOf(obj.getLfc()));
            portPO.setPfc(CommonToolUtil.binStr2Int(obj.getPfc())); //转换页面配置的0000字符串到int值
            portPO.setPfcType(obj.getPfctype());
            portPO.setLfcThh(Float.valueOf(obj.getLfcthh()));
            portPO.setLfcThl(Float.valueOf(obj.getLfcthl()));
            portPO.setPfcThh0(Float.valueOf(obj.getPfcthh0()));
            portPO.setPfcThl0(Float.valueOf(obj.getPfcthl0()));
            portPO.setPfcThh1(Float.valueOf(obj.getPfcthh1()));
            portPO.setPfcThl1(Float.valueOf(obj.getPfcthl1()));
            portPO.setPfcThh2(Float.valueOf(obj.getPfcthh2()));
            portPO.setPfcThl2(Float.valueOf(obj.getPfcthl2()));
            portPO.setPfcThh3(Float.valueOf(obj.getPfcthh3()));
            portPO.setPfcThl3(Float.valueOf(obj.getPfcthl3()));
            portPO.setEcn(Integer.valueOf(obj.getEcn()));
            portPO.setEcnThh(Float.valueOf(obj.getEcnthh()));
            portPO.setEcnThl(Float.valueOf(obj.getEcnthl()));
            portPO.setPtpMode(obj.getPtpmode());
            portPO.setPeriod(Integer.valueOf(obj.getPtpperiod()));
            portPO.setAccuracy(Float.valueOf(obj.getPtpaccuracy()));
            portPO.setHardwareId(hardwareId);

            /**
             * 检查新连接设备和端口是否已被占用
             */
            if (changedLink && StringUtils.isNotEmpty(obj.getLinkedhwname()) && StringUtils.isNotEmpty(obj.getLinkedhwport())) {
                HardwarePortPO port = hardwareService.findPortByHwNameAndPortName(obj.getLinkedhwname(), obj.getLinkedhwport());
                if (null != port && (port.getId() != portPO.getId())) {
                    if (StringUtils.isNotEmpty(port.getLinkedHwName()) && StringUtils.isNotEmpty(port.getLinkedHwPort())) {
                        throw new IOException(obj.getLinkedhwport() + " of " + obj.getLinkedhwname() + " has linked to another hardware ("
                                + port.getLinkedHwPort() + " of " + port.getLinkedHwName() + "), please check again.");
                    }
                }
            }
            if (isAdd) {
                List<HardwarePortPO> list = Arrays.asList(portPO);
                this.hardwareMgrDao.insertHardwarePortEntities(list);
            } else {
                /**
                 * 更新端口连接信息，清空原连接设备和端口的连接信息，更新新连接设备和端口的信息，最后更新本端口连接信息
                 */
                if (changedLink) {
                    List<HardwarePortPO> list = hardwareMgrDao.findPortById(portPO.getId());
                    if (CollectionUtils.isNotEmpty(list)) {
                        HardwarePortPO curOrigPort = list.get(0);
                        if (StringUtils.isNotEmpty(curOrigPort.getLinkedHwName()) && StringUtils.isNotEmpty(curOrigPort.getLinkedHwPort())) {
                            HardwarePortPO oldPort = hardwareService.findPortByHwNameAndPortName(curOrigPort.getLinkedHwName(), curOrigPort.getLinkedHwPort());
                            oldPort.setLinkedHwName("");
                            oldPort.setLinkedHwPort("");
                            this.hardwareMgrDao.updateHwPort(oldPort);
                        }
                    }
                    if (StringUtils.isNotEmpty(obj.getLinkedhwname()) && StringUtils.isNotEmpty(obj.getLinkedhwport())) {
                        HardwarePortPO newPort = hardwareService.findPortByHwNameAndPortName(obj.getLinkedhwname(), obj.getLinkedhwport());
                        HardwarePO hwPO = this.hardwareMgrDao.selectHardwareById(hardwareId);
                        newPort.setLinkedHwName(hwPO.getName());
                        newPort.setLinkedHwPort(portPO.getName());
                        this.hardwareMgrDao.updateHwPort(newPort);
                    }
                }
                this.hardwareMgrDao.updateHwPort(portPO);
            }
        } catch (SQLException e) {
            Log.error("EntityDataManageService addOrUpdateSwPortEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteSwPortEntity(Integer portId) {
        Integer res = -1;
        try {
            res = this.hardwareMgrDao.deleteHwPortById(portId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteSwPortEntity error", se);
        }
        return res;
    }

    public SwVlanEntity addOrUpdateSwVlanEntity(SwVlanEntity obj, Integer hardwareId) {
        try {
            boolean isAdd = false;
            VlanConfigPO vlanPO = new VlanConfigPO();
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer vlanId = this.configMgrDao.getMaxVlanConfigEntityId();
                vlanId++;
                vlanPO.setId(vlanId);
                obj.setGid(vlanId.toString());
                isAdd = true;
            } else {
                vlanPO.setId(Integer.valueOf(obj.getGid()));
            }
            vlanPO.setVlanId(Integer.valueOf(obj.getVid()));
            vlanPO.setVlanName(obj.getName());
            vlanPO.setState(obj.getState());
//            vlanPO.setMtu(Integer.valueOf(obj.getMtu()));
            vlanPO.setHardwareId(hardwareId);

            if (isAdd) {
                List<VlanConfigPO> list = Arrays.asList(vlanPO);
                this.configMgrDao.insertVlanConfigEntities(list);
            } else {
                this.configMgrDao.updateVlanConfigEntity(vlanPO);
            }
        } catch (Exception e) {
            Log.error("EntityDataManageService addOrUpdateSwVlanEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteSwVlanEntity(Integer configId) {
        Integer res = -1;
        try {
            res = this.configMgrDao.deleteVlanConfigById(configId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteSwVlanEntity error", se);
        }
        return res;
    }

    public SwVlanMacGroupEntity addOrUpdateMacGroupEntity(SwVlanMacGroupEntity obj, Integer hardwareId) {
        try {
            boolean isAdd = false;
            VlanMacGroupConfigPO groupPO = new VlanMacGroupConfigPO();
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer macGroupId = this.configMgrDao.getMaxVlanMacGroupEntityId();
                macGroupId++;
                groupPO.setId(macGroupId);
                obj.setGid(macGroupId.toString());
                isAdd = true;
            } else {
                groupPO.setId(Integer.valueOf(obj.getGid()));
            }
            groupPO.setGroupId(Integer.valueOf(obj.getGroupid()));
            groupPO.setMac(obj.getMac());
            groupPO.setPrefixMask(Integer.valueOf(obj.getMask()));
            groupPO.setHardwareId(hardwareId);

            if (isAdd) {
                List<VlanMacGroupConfigPO> list = Arrays.asList(groupPO);
                this.configMgrDao.insertVlanMacGroupEntities(list);
            } else {
                this.configMgrDao.updateVlanMacGroupEntity(groupPO);
            }
        } catch (Exception e) {
            Log.error("EntityDataManageService addOrUpdateMacGroupEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteMacGroupEntity(Integer configId) {
        Integer res = -1;
        try {
            res = this.configMgrDao.deleteVlanMacGroupById(configId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteMacGroupEntity error", se);
        }
        return res;
    }

    public SwVlanGroupMappingEntity addOrUpdateVlanGroupMapEntity(SwVlanGroupMappingEntity obj, Integer hardwareId) {
        try {
            boolean isAdd = false;
            VlanGroupMapConfigPO mapPO = new VlanGroupMapConfigPO();
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer groupMapId = this.configMgrDao.getMaxVlanGroupMapEntityId();
                groupMapId++;
                mapPO.setId(groupMapId);
                obj.setGid(groupMapId.toString());
                isAdd = true;
            } else {
                mapPO.setId(Integer.valueOf(obj.getGid()));
            }
            mapPO.setGroupId(Integer.valueOf(obj.getGroupid()));
            mapPO.setVlanId(Integer.valueOf(obj.getVlanid()));
            mapPO.setHardwareId(hardwareId);

            if (isAdd) {
                List<VlanGroupMapConfigPO> list = Arrays.asList(mapPO);
                this.configMgrDao.insertMacGroupVlanMapEntities(list);
            } else {
                this.configMgrDao.updateMacGroupVlanMapEntity(mapPO);
            }
        } catch (Exception e) {
            Log.error("EntityDataManageService addOrUpdateVlanGroupMapEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteVlanGroupMapEntity(Integer configId) {
        Integer res = -1;
        try {
            res = this.configMgrDao.deleteMacGroupVlanMapById(configId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteVlanGroupMapEntity error", se);
        }
        return res;
    }

    public SwAclEntity addOrUpdateSwAclEntity(SwAclEntity obj, String type, Integer hardwareId) {
        try {
            boolean isAdd = false;
            AclConfigPO aclPO = new AclConfigPO();
            aclPO.setAclType(type);
            if (StringUtils.isEmpty(obj.getGid())) {
                Integer aclId = this.configMgrDao.getMaxAclConfigEntityId();
                aclId++;
                aclPO.setId(aclId);
                obj.setGid(aclId.toString());
                isAdd = true;
            } else {
                aclPO.setId(Integer.valueOf(obj.getGid()));
            }
            if (StringUtils.isEmpty(obj.getGroupid()) || StringUtils.isEmpty(obj.getRuleid())) {
                return null;
            }
            aclPO.setGroupId(Integer.valueOf(obj.getGroupid()));
            aclPO.setRuleId(Integer.valueOf(obj.getRuleid()));
            aclPO.setAction(obj.getAction());
            aclPO.setProtocolType(obj.getProtocoltype());
            aclPO.setSrcAny(null == obj.getSrcany() ? 0 : Integer.valueOf(obj.getSrcany()));
            aclPO.setDstAny(null == obj.getDstany() ? 0 : Integer.valueOf(obj.getDstany()));
            aclPO.setSrcIpAddr(obj.getSrcipaddr());
            aclPO.setDstIpAddr(obj.getDstipaddr());
            aclPO.setSrcIpWildcard(obj.getSrcipwildcard());
            aclPO.setDstIpWildcard(obj.getDstipwildcard());
            aclPO.setSrcPort(StringUtils.isEmpty(obj.getSrcport()) ? null : Integer.valueOf(obj.getSrcport()));
            aclPO.setDstPort(StringUtils.isEmpty(obj.getDstport()) ? null : Integer.valueOf(obj.getDstport()));
            aclPO.setSrcMacAddress(obj.getSrcmacaddress());
            aclPO.setDstMacAddress(obj.getDstmacaddress());
            aclPO.setSrcMacMask(obj.getSrcmacmask());
            aclPO.setDstMacMask(obj.getDstmacmask());
            aclPO.setVlanId(obj.getVlanid());
            aclPO.setHardwareId(hardwareId);

            if (isAdd) {
                List<AclConfigPO> list = Arrays.asList(aclPO);
                this.configMgrDao.insertAclConfigEntities(list);
            } else {
                this.configMgrDao.updateAclConfigEntity(aclPO);
            }
        } catch (Exception e) {
            Log.error("EntityDataManageService addOrUpdateSwAclEntity error", e);
            return null;
        }
        return obj;
    }

    public Integer deleteSwAclEntity(Integer configId) {
        Integer res = -1;
        try {
            res = this.configMgrDao.deleteAclConfigById(configId);
        } catch (SQLException se) {
            Log.error("EntityDataManageService deleteSwAclEntity error", se);
        }
        return res;
    }

}
