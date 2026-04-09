package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.Constants;
import com.shforegoer.sim.model.SwitchParamBO;
import org.apache.commons.lang3.StringUtils;

public class QosConfigDO extends BaseDO {
    private String hqosMode;

    private String l0nodeScheme;

    private String l1nodeScheme;

    private String l2nodeScheme;

    private String l3nodeScheme;

    private String l4groupNodeScheme;

    private String l4queueGroupScheme;

    private String priorityQueueDepth1;

    private String priorityQueueDepth2;

    private String priorityQueueDepth3;

    private String priorityQueueDepth4;

    private String priorityQueueDepth5;

    private String ingressScheduleScheme;

    private String egressScheduleScheme;

    private String ingressPriorityQueueDepth1;
    private String ingressPriorityQueueDepth2;
    private String ingressPriorityQueueDepth3;
    private String ingressPriorityQueueDepth4;
    private String ingressPriorityQueueDepth5;
    private String ingressPriorityQueueDepth6;
    private String ingressPriorityQueueDepth7;
    private String ingressPriorityQueueDepth8;

    private String egressPriorityQueueDepth1;
    private String egressPriorityQueueDepth2;
    private String egressPriorityQueueDepth3;
    private String egressPriorityQueueDepth4;
    private String egressPriorityQueueDepth5;
    private String egressPriorityQueueDepth6;
    private String egressPriorityQueueDepth7;
    private String egressPriorityQueueDepth8;

    private String ingressPriorityQueueCapacity;
    private String egressPriorityQueueCapacity;

    public QosConfigDO() {
    }

    public QosConfigDO(SwitchParamBO switchParamBO) {
        if (null == switchParamBO) {
            this.hqosMode = "1";
            this.l0nodeScheme = "SP";
            this.l1nodeScheme = "SP";
            this.l2nodeScheme = "SP";
            this.l3nodeScheme = "SP";
            this.l4groupNodeScheme = "SP";
            this.l4queueGroupScheme = "SP";
            this.priorityQueueDepth1 = "1000";
            this.priorityQueueDepth2 = "1000";
            this.priorityQueueDepth3 = "1000";
            this.priorityQueueDepth4 = "1000";
            this.priorityQueueDepth5 = "1000";
            this.ingressScheduleScheme = "SP";
            this.egressScheduleScheme = "SP";
        } else {
            this.hqosMode = StringUtils.isBlank(switchParamBO.getHqosmode()) ? "1" : switchParamBO.getHqosmode();
            this.l0nodeScheme = StringUtils.isBlank(switchParamBO.getL0nodescheme()) ? "SP" : switchParamBO.getL0nodescheme();
            this.l1nodeScheme = StringUtils.isBlank(switchParamBO.getL1nodescheme()) ? "SP" : switchParamBO.getL1nodescheme();
            this.l2nodeScheme = StringUtils.isBlank(switchParamBO.getL2nodescheme()) ? "SP" : switchParamBO.getL2nodescheme();
            this.l3nodeScheme = StringUtils.isBlank(switchParamBO.getL3nodescheme()) ? "SP" : switchParamBO.getL3nodescheme();
            this.l4groupNodeScheme = StringUtils.isBlank(switchParamBO.getL4groupnodescheme()) ? "SP" : switchParamBO.getL4groupnodescheme();
            this.l4queueGroupScheme = StringUtils.isBlank(switchParamBO.getL4queuegroupscheme()) ? "SP" : switchParamBO.getL4queuegroupscheme();
            this.priorityQueueDepth1 = StringUtils.isBlank(switchParamBO.getPriorityqueuedepth1()) ? "1000" : switchParamBO.getPriorityqueuedepth1();
            this.priorityQueueDepth2 = StringUtils.isBlank(switchParamBO.getPriorityqueuedepth2()) ? "1000" : switchParamBO.getPriorityqueuedepth2();
            this.priorityQueueDepth3 = StringUtils.isBlank(switchParamBO.getPriorityqueuedepth3()) ? "1000" : switchParamBO.getPriorityqueuedepth3();
            this.priorityQueueDepth4 = StringUtils.isBlank(switchParamBO.getPriorityqueuedepth4()) ? "1000" : switchParamBO.getPriorityqueuedepth4();
            this.priorityQueueDepth5 = StringUtils.isBlank(switchParamBO.getPriorityqueuedepth5()) ? "1000" : switchParamBO.getPriorityqueuedepth5();
            this.ingressScheduleScheme = StringUtils.isBlank(switchParamBO.getIngressschedulescheme()) ? "SP" : switchParamBO.getIngressschedulescheme();
            this.egressScheduleScheme = StringUtils.isBlank(switchParamBO.getEgressschedulescheme()) ? "SP" : switchParamBO.getEgressschedulescheme();
            this.ingressPriorityQueueDepth1 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth1()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth1();
            this.ingressPriorityQueueDepth2 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth2()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth2();
            this.ingressPriorityQueueDepth3 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth3()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth3();
            this.ingressPriorityQueueDepth4 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth4()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth4();
            this.ingressPriorityQueueDepth5 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth5()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth5();
            this.ingressPriorityQueueDepth6 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth6()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth6();
            this.ingressPriorityQueueDepth7 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth7()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth7();
            this.ingressPriorityQueueDepth8 = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuedepth8()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getIngresspriorityqueuedepth8();
            this.egressPriorityQueueDepth1 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth1()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth1();
            this.egressPriorityQueueDepth2 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth2()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth2();
            this.egressPriorityQueueDepth3 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth3()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth3();
            this.egressPriorityQueueDepth4 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth4()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth4();
            this.egressPriorityQueueDepth5 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth5()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth5();
            this.egressPriorityQueueDepth6 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth6()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth6();
            this.egressPriorityQueueDepth7 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth7()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth7();
            this.egressPriorityQueueDepth8 = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuedepth8()) ? ""+Constants.DEFAULT_SW_QUEUE_DEPTH : switchParamBO.getEgresspriorityqueuedepth8();
            this.ingressPriorityQueueCapacity = StringUtils.isEmpty(switchParamBO.getIngresspriorityqueuecapacity()) ? "1000000" : switchParamBO.getIngresspriorityqueuecapacity();
            this.egressPriorityQueueCapacity = StringUtils.isEmpty(switchParamBO.getEgresspriorityqueuecapacity()) ? "1000000" : switchParamBO.getEgresspriorityqueuecapacity();
        }
    }

    public String getHqosMode() {
        return hqosMode;
    }

    public String getL0nodeScheme() {
        return l0nodeScheme;
    }

    public String getL1nodeScheme() {
        return l1nodeScheme;
    }

    public String getL2nodeScheme() {
        return l2nodeScheme;
    }

    public String getL3nodeScheme() {
        return l3nodeScheme;
    }

    public String getL4groupNodeScheme() {
        return l4groupNodeScheme;
    }

    public String getL4queueGroupScheme() {
        return l4queueGroupScheme;
    }

    public String getPriorityQueueDepth1() {
        return priorityQueueDepth1;
    }

    public String getPriorityQueueDepth2() {
        return priorityQueueDepth2;
    }

    public String getPriorityQueueDepth3() {
        return priorityQueueDepth3;
    }

    public String getPriorityQueueDepth4() {
        return priorityQueueDepth4;
    }

    public String getPriorityQueueDepth5() {
        return priorityQueueDepth5;
    }

    public String getIngressScheduleScheme() {
        return ingressScheduleScheme;
    }

    public String getEgressScheduleScheme() {
        return egressScheduleScheme;
    }

    public String getIngressPriorityQueueDepth1() {
        return ingressPriorityQueueDepth1;
    }

    public String getIngressPriorityQueueDepth2() {
        return ingressPriorityQueueDepth2;
    }

    public String getIngressPriorityQueueDepth3() {
        return ingressPriorityQueueDepth3;
    }

    public String getIngressPriorityQueueDepth4() {
        return ingressPriorityQueueDepth4;
    }

    public String getIngressPriorityQueueDepth5() {
        return ingressPriorityQueueDepth5;
    }

    public String getIngressPriorityQueueDepth6() {
        return ingressPriorityQueueDepth6;
    }

    public String getIngressPriorityQueueDepth7() {
        return ingressPriorityQueueDepth7;
    }

    public String getIngressPriorityQueueDepth8() {
        return ingressPriorityQueueDepth8;
    }

    public String getEgressPriorityQueueDepth1() {
        return egressPriorityQueueDepth1;
    }

    public String getEgressPriorityQueueDepth2() {
        return egressPriorityQueueDepth2;
    }

    public String getEgressPriorityQueueDepth3() {
        return egressPriorityQueueDepth3;
    }

    public String getEgressPriorityQueueDepth4() {
        return egressPriorityQueueDepth4;
    }

    public String getEgressPriorityQueueDepth5() {
        return egressPriorityQueueDepth5;
    }

    public String getEgressPriorityQueueDepth6() {
        return egressPriorityQueueDepth6;
    }

    public String getEgressPriorityQueueDepth7() {
        return egressPriorityQueueDepth7;
    }

    public String getEgressPriorityQueueDepth8() {
        return egressPriorityQueueDepth8;
    }

    public String getIngressPriorityQueueCapacity() {
        return ingressPriorityQueueCapacity;
    }

    public String getEgressPriorityQueueCapacity() {
        return egressPriorityQueueCapacity;
    }
}
