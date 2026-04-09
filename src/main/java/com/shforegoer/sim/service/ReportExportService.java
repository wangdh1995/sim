package com.shforegoer.sim.service;

import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.ExportHardwareVO;
import com.shforegoer.sim.model.ExportMessageVO;
import com.shforegoer.sim.model.PO.*;
import com.shforegoer.sim.model.enums.SwitchModelEnum;
import com.shforegoer.sim.repo.*;
import com.shforegoer.sim.utils.CommonToolUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class ReportExportService extends BasicXmlService {
    private static Logger Log = LoggerFactory.getLogger(ReportExportService.class);

    private AppMgrDaoImpl appMgrDao;

    private MessageMgrDaoImpl msgMgrDao;

    private HardwareService hdService = new HardwareService();

    private SimulationService simService = new SimulationService();

    public ReportExportService() {
        this.setIcdMgrDao(this.context.getBean(ICDMgrDaoImpl.class));
        this.appMgrDao = this.context.getBean(AppMgrDaoImpl.class);
        this.msgMgrDao = this.context.getBean(MessageMgrDaoImpl.class);
    }

    /**
     * 查询指定仿真的终端和交换机设备配置
     * @param simId 仿真ID
     * @return  终端和交换机设备列表
     */
    public List<ExportHardwareVO> findHardwares(Integer simId) {
        List<ExportHardwareVO> rList = new ArrayList<>();
        try {
            List<SimNodePO> hardwareList = simService.findSimulationNodesByExeId(simId);
            if (CollectionUtils.isEmpty(hardwareList)) {
                return new ArrayList();
            }
            Map<String, String> hwTypeMap = new HashMap<>();
            Map<String, String> portNameMap = new HashMap<>();
            for (SimNodePO tmp : hardwareList) {
                if (tmp.getType().contains("switch")) {
                    hwTypeMap.put(tmp.getName(), Constants.SWITCH);
                } else {
                    hwTypeMap.put(tmp.getName(), Constants.ENDSYSTEM);
                }
                portNameMap.putAll(this.searchPortsByHwName(tmp.getName()));
            }
            List<SimLinkPO> linkList = simService.findSimulationLinksByExeId(simId);
            Set<ExportHardwareVO> hwPortSet = new HashSet<>();
            for (SimLinkPO tmp : linkList) {
                ExportHardwareVO vo = new ExportHardwareVO();
                vo.setType(Constants.SWITCH);
                vo.setHardware(tmp.getFromNode());
                String fromPortName = portNameMap.get(tmp.getFromNode()+"-"+tmp.getFromPort());
                vo.setPort(fromPortName);
                vo.setSpeed(CommonToolUtil.formatBound2(tmp.getSpeed().doubleValue()/1000.0));
                String vlan = portNameMap.get(tmp.getFromNode()+"-"+tmp.getFromPort()+"-vlan");
                vo.setVlan(StringUtils.isEmpty(vlan) ? 1 : Integer.valueOf(vlan));
                String toPortName = portNameMap.get(tmp.getToNode()+"-"+tmp.getToPort());
                vo.setLink(tmp.getToNode()+"."+toPortName);
                hwPortSet.add(vo);
                ExportHardwareVO vo2 = new ExportHardwareVO();
                vo2.setType(Constants.ENDSYSTEM);
                vo2.setHardware(tmp.getToNode());
                vo2.setPort(portNameMap.get(tmp.getToNode()+"-"+tmp.getToPort()));
                vo2.setSpeed(CommonToolUtil.formatBound2(tmp.getSpeed().doubleValue()/1000.0));
                if (Constants.SWITCH.equals(hwTypeMap.get(tmp.getToNode()))) {
                    String vlan2 = portNameMap.get(tmp.getToNode()+"-"+tmp.getToPort()+"-vlan");
                    vo2.setVlan(StringUtils.isEmpty(vlan2) ? 1 : Integer.valueOf(vlan2));
                    vo2.setLink(tmp.getFromNode()+"."+fromPortName);
                    vo2.setType(Constants.SWITCH);
                }
                hwPortSet.add(vo2);
            }
            List<ExportHardwareVO> tmp = new ArrayList<>(hwPortSet).stream().sorted(Comparator.comparing(ExportHardwareVO::getHardware)
                    .thenComparing(ExportHardwareVO::getPort))
                    .collect(Collectors.toList());
            rList.addAll(tmp);
        } catch (Exception e) {
            Log.error("DataExportService findAllSwitches error.", e);
        }
        return rList;
    }

    /**
     * 查询指定仿真的消息配置
     * @param simId 仿真ID
     * @return  消息列表
     */
    public List<ExportMessageVO> findMessages(Integer simId) {
        List<ExportMessageVO> rList = new ArrayList<>();
        List<SimMessagePO> simMsgList = simService.findSimulationMsgsByExeId(simId);
        List<ExportMessageVO> tmpList = new ArrayList<>();
        for (SimMessagePO tmp : simMsgList) {
            ExportMessageVO vo = new ExportMessageVO();
            StringBuilder hw = new StringBuilder();
            hw.append(tmp.getHardware()).append("\nCPU").append(tmp.getCpu())
                    .append("\nCORE").append(tmp.getCore())
                    .append("\nPART").append(tmp.getPartition());
            vo.setApp(tmp.getApplication()).setHw(hw.toString()).setIp(tmp.getIp()).setPort(tmp.getPort())
                    .setDirect(tmp.getDirection()).setMsg(tmp.getMessage()).setType(tmp.getMsgtype())
                    .setLength(tmp.getMsgsize()).setPeriod(tmp.getPeriod())
                    .setTarget(StringUtils.isEmpty(tmp.getDestapp()) ? "—" : tmp.getDestapp());
            tmpList.add(vo);
        }
        List<ExportMessageVO> tmp = tmpList.stream().sorted(Comparator.comparing(ExportMessageVO::getDirect).reversed()
                .thenComparing(ExportMessageVO::getIp))
                .collect(Collectors.toList());
        rList.addAll(tmp);
        return rList;
    }

    /**
     * 查询设备的端口名称，返回映射表
     * @param hardwareName 硬件设备名称
     * @return Map key为hardware_portIndex，value为端口名称
     */
    protected Map<String, String> searchPortsByHwName(String hardwareName) {
        Map<String, String> portNameMap = new HashMap<>();
        List<HardwarePortPO> list = hdService.findPortsByHwName(hardwareName);
        for (HardwarePortPO tmp : list) {
            portNameMap.put(hardwareName+"-"+tmp.getPortIndex(), tmp.getName());
            portNameMap.put(hardwareName+"-"+tmp.getPortIndex()+"-vlan", tmp.getPvid());
        }
        return portNameMap;
    }

}
