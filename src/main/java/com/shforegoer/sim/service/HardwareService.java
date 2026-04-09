package com.shforegoer.sim.service;

import com.shforegoer.sim.model.HardwareConfigBO;
import com.shforegoer.sim.model.PO.HardwareConfigPO;
import com.shforegoer.sim.model.PO.HardwarePO;
import com.shforegoer.sim.model.PO.HardwarePortPO;
import com.shforegoer.sim.model.SwitchConfigBO;
import com.shforegoer.sim.model.SwitchParamBO;
import com.shforegoer.sim.repo.HardwareMgrDaoImpl;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.*;

/**
 * 硬件设备管理服务
 */
public class HardwareService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(HardwareService.class);

    private HardwareMgrDaoImpl hdMgrDao;

    private Integer configId;

    public HardwareService() {
        this.hdMgrDao = this.context.getBean(HardwareMgrDaoImpl.class);
    }

    public List<HardwarePO> findAllActiveHardwares() {
        List<HardwarePO> rList = new ArrayList<>();
        try {
            List<HardwarePO> hardwareList = hdMgrDao.findAllHardwares(1);
            if (CollectionUtils.isEmpty(hardwareList)) {
                return rList;
            }
            rList.addAll(hardwareList);
        } catch (Exception e) {
            Log.error("HardwareService findAllActiveHardwares error", e);
        }
        return rList;
    }

    public List<HardwarePortPO> findPortsByHwId(Integer hardwareId) {
        List<HardwarePortPO> rList = new ArrayList<>();
        try {
            List<HardwarePortPO> hardwareList = hdMgrDao.findAllPortsByHardware(hardwareId);
            if (CollectionUtils.isEmpty(hardwareList)) {
                return rList;
            }
            rList.addAll(hardwareList);
        } catch (Exception e) {
            Log.error("HardwareService findPortsByHwId error", e);
        }
        return rList;
    }

    public List<HardwarePortPO> findPortsByHwName(String hardwareName) {
        List<HardwarePortPO> rList = new ArrayList<>();
        try {
            List<HardwarePortPO> hardwareList = hdMgrDao.findPortsByHwName(hardwareName);
            if (CollectionUtils.isEmpty(hardwareList)) {
                return rList;
            }
            rList.addAll(hardwareList);
        } catch (Exception e) {
            Log.error("HardwareService findPortsByHwName error", e);
        }
        return rList;
    }

    public HardwarePortPO findPortByHwNameAndPortName(String hardwareName, String portName) {
        try {
            List<HardwarePortPO> hardwarePortList = hdMgrDao.findPortsByHwName(hardwareName);
            if (CollectionUtils.isEmpty(hardwarePortList)) {
                return null;
            }
            for (HardwarePortPO tmp : hardwarePortList) {
                if (tmp.getName().equalsIgnoreCase(portName)) {
                    return tmp;
                }
            }
        } catch (Exception e) {
            Log.error("HardwareService findPortByHwNameAndPortName error", e);
        }
        return null;
    }

    public Map<String, String> findHardwareConfigsByHwId(Integer hwId) {
        Map<String, String> map = new HashMap<>();
        try {
            List<HardwareConfigPO> configs = this.hdMgrDao.selectConfigsByHardware(hwId);
            for (HardwareConfigPO po : configs) {
                map.put(po.getParam(), po.getValue());
            }
        } catch (Exception e) {
            map.clear();
        }
        return map;
    }

    public HardwareConfigBO findEsConfigByHardwareId(Integer hdId) {
        try {
            List<HardwareConfigPO> poList = this.hdMgrDao.selectConfigsByHardware(hdId);
            if (CollectionUtils.isEmpty(poList)) {
                return null;
            }
            Map<String, String> map = new HashMap<>();
            for (HardwareConfigPO po : poList) {
                map.put(po.getParam(), po.getValue());
            }
            Class<HardwareConfigBO> clazz = HardwareConfigBO.class;
            Object obj = clazz.newInstance();
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                f.set(obj, map.get(f.getName()));
            }
            return (HardwareConfigBO)obj;
        } catch (SQLException se) {
            Log.error("HardwareService findConfigByHardwareId sql error", se);
        } catch (Exception ie) {
            Log.error("HardwareService findConfigByHardwareId access error", ie);
        }
        return null;
    }

    public void addEsHardwareConfigs(Integer hdId, String hdName, HardwareConfigBO config) {
        try {
            if (this.configId == null) {
                this.configId = this.hdMgrDao.getMaxHwConfigEntityId();
                this.configId++;
            }
            List<HardwareConfigPO> poList = this.hdMgrDao.selectConfigsByHardware(hdId);
            //删除原有旧配置记录
            this.hdMgrDao.deleteConfigByHardware(hdId);

            //复制原配置中的CPU相关配置
            Map<String, String> configMap = new LinkedHashMap<>();
            if (CollectionUtils.isNotEmpty(poList)) {
                for (HardwareConfigPO po : poList) {
                    if (po.getParam().startsWith("CPU")) {
                        configMap.put(po.getParam(), po.getValue());
                    }
                }
            }

            Class<?> clazz = config.getClass();
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                configMap.put(f.getName(), (String)f.get(config));
            }
            int[] res = this.hdMgrDao.insertHardwareParams(configId, hdId, hdName, configMap);
            configId = configId + res.length;

        } catch (SQLException se) {
            Log.error("HardwareService insertHardwareConfigs sql error", se);
        } catch (IllegalAccessException ie) {
            Log.error("HardwareService insertHardwareConfigs access error", ie);
        }
    }

    public SwitchParamBO findSwConfigByHardwareId(Integer hdId) {
        try {
            List<HardwareConfigPO> poList = this.hdMgrDao.selectConfigsByHardware(hdId);
            if (CollectionUtils.isEmpty(poList)) {
                return null;
            }
            Map<String, String> map = new HashMap<>();
            for (HardwareConfigPO po : poList) {
                map.put(po.getParam(), po.getValue());
            }
            Class<SwitchParamBO> clazz = SwitchParamBO.class;
            Object obj = clazz.newInstance();
            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                f.set(obj, map.get(f.getName()));
            }
            return (SwitchParamBO)obj;
        } catch (SQLException se) {
            Log.error("HardwareService findSwConfigByHardwareId sql error", se);
        } catch (Exception ie) {
            Log.error("HardwareService findSwConfigByHardwareId access error", ie);
        }
        return null;
    }

    public void addSwHardwareConfigs(Integer hdId, String hdName, SwitchParamBO config) {
        try {
            if (this.configId == null) {
                this.configId = this.hdMgrDao.getMaxHwConfigEntityId();
                this.configId++;
            }

            //删除原有旧配置记录
            this.hdMgrDao.deleteConfigByHardware(hdId);

            Map<String, String> configMap = new LinkedHashMap<>();
            Class<?> clazz = config.getClass();

            Field[] fields = clazz.getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                configMap.put(f.getName(), (String)f.get(config));
            }
            int[] res = this.hdMgrDao.insertHardwareParams(configId, hdId, hdName, configMap);
            configId = configId + res.length;

        } catch (SQLException se) {
            Log.error("HardwareService addSwHardwareConfigs sql error", se);
        } catch (IllegalAccessException ie) {
            Log.error("HardwareService addSwHardwareConfigs access error", ie);
        }
    }

    public SwitchConfigBO findSwitchConfigById(Integer hdId) {
        SwitchConfigBO bo = new SwitchConfigBO();
        try {
            HardwarePO po = this.hdMgrDao.selectHardwareById(hdId);
            bo.setModel(po.getHwType()).setVlanmode(po.getVlanMode()).setAcl(po.getAclEnable())
                    .setAclStartTime(""+po.getAclStartTime()).setAclEndTime(""+po.getAclEndTime())
                    .setLearnEnable(po.getLearnEnable()).setStatus(""+po.getStatus());
        } catch (SQLException e) {
            Log.error("HardwareService findHardwareById sql error", e);
        }
        return bo;
    }

    public void updateSwitchConfig(Integer hdId, SwitchConfigBO config) {
        try {
            HardwarePO po = this.hdMgrDao.selectHardwareById(hdId);
            po.setHwType(config.getModel());
            po.setVlanMode(config.getVlanmode());
            po.setAclEnable(config.getAcl());
            po.setAclStartTime(Integer.valueOf(config.getAclStartTime()));
            po.setAclEndTime(Integer.valueOf(config.getAclEndTime()));
            po.setLearnEnable(config.getLearnEnable());
            po.setStatus(Integer.valueOf(config.getStatus()));

            this.hdMgrDao.updateHardwareById(po);

        } catch (SQLException e) {
            Log.error("HardwareService updateSwitchConfig sql error", e);
        }
    }
}
