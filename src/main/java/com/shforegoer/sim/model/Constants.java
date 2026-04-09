package com.shforegoer.sim.model;

public interface Constants {

    String ENDSYSTEM = "EndSystem";

    String SWITCH = "Switch";

    String HWTYPE_GPM = "GPM";

    String HWTYPE_LRU = "LRU";

    String LOGTYPE_DROP = "DISCARD";

    String MSGTYPE_APP = "APP";

    String MSGTYPE_PAUSE = "PAUSE";

    String MSGTYPE_CNP = "CNP";

    String HWTYPE_ES = "ES";

    String HWTYPE_SW = "SW";

    String NULL = "null";

    String EMPTY = "N/A";

    /**
     * 交换机优先级队列默认深度，视拓扑节点规模大小不可设置太小（至少大于100），否则ARP Request/Reply包可能因排队丢包
     */
    Integer DEFAULT_SW_QUEUE_DEPTH = 1024;

    String ICD_VERSION = "1.0";

    String SOFT_VERSION_INFO = "High Speed Network Simulation Analysis System\n(Ver 1.2.0)";
}
