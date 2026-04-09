package com.shforegoer.sim.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MatrixObjEntity {

    public final static String TYPE_ES = "ENDSYSTEM";

    public final static String TYPE_SW = "SWITCH";

    public final static String TYPE_ES_PORT = "AESPHYSPORT";

    public final static String TYPE_SW_PORT = "ASWPHYSPORT";

    public final static String TYPE_APP = "APP";

    public final static String TYPE_MESSAGE = "MESSAGE";

    public final static String TYPE_SWPORT = "SWITCHPORT";
    public final static String TYPE_SWVLAN = "SWITCHVLAN";
    public final static String TYPE_SWVLAN_MACGROUP = "SWITCHVLANMACGROUP";
    public final static String TYPE_SWVLAN_GROUPMAP = "SWITCHVLANGROUPMAP";
    public final static String TYPE_SWQOS = "SWITCHQOS";
    public final static String TYPE_SWACL = "SWITCHACL";
    public final static String TYPE_SWBASICACL = "SWITCHBASICACL";
    public final static String TYPE_SWADVACL = "SWITCHADVACL";
    public final static String TYPE_SWMACACL = "SWITCHMACACL";

    public final static String TYPE_CHART_PORT = "CHARTPORT";
    public final static String TYPE_CHART_MSG = "CHARTMSG";

    private static Map<String, MatrixObject> MX_OBJ_MAP = new ConcurrentHashMap<>();

    private static List<MatrixObject> ALL_MX_OBJS = new ArrayList<>();

    static {
        put(esMXObject());
        put(swMXObject());
        put(appMXObject());
        put(msgMXObject());
        put(swportMXObject());
        put(swvlanMXObject());
        put(swqosMXObject());
        put(swaclMXObject());
        put(swBasicAclMXObject());
        put(swAdvanceAclMXObject());
        put(swMacAclMXObject());
    }

    public static void put(MatrixObject mxObj) {
        if (!MX_OBJ_MAP.containsKey(mxObj.getType())) {
            MX_OBJ_MAP.put(mxObj.getType(), mxObj);
            ALL_MX_OBJS.add(mxObj);
        }
    }

    /**
     * @return MatrixObject list
     */
    public static List<MatrixObject> getAllMxObjects() {
        return new ArrayList<>(ALL_MX_OBJS);
    }

    public static boolean isEndSystem(String type) {
        return TYPE_ES.equalsIgnoreCase(type);
    }

    public static boolean isSwitch(String type) {
        return TYPE_SW.equalsIgnoreCase(type);
    }

    public static boolean isHwPort(String type) {
        return TYPE_SW_PORT.equalsIgnoreCase(type) || TYPE_ES_PORT.equalsIgnoreCase(type);
    }

    public static boolean isApp(String type) {
        return TYPE_APP.equalsIgnoreCase(type);
    }

    public static boolean isChart(String type) {
        return TYPE_CHART_PORT.equalsIgnoreCase(type) || TYPE_CHART_MSG.equalsIgnoreCase(type);
    }

    public static MatrixObject esMXObject() {
        MatrixObject mxObj = new MatrixObject("End System", TYPE_ES, "NAME", "POSITION");
        return mxObj;
    }

    public static MatrixObject swMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch", TYPE_SW, "NAME", "POSITION");
        return mxObj;
    }

    public static MatrixObject appMXObject() {
        MatrixObject mxObj = new MatrixObject("Application", TYPE_APP, "NAME", "APPID", "HARDWARE", "CPU", "CORE", "PARTITIONID", "IPADDRESS", "MACADDRESS");
        mxObj.add(new ColumnObject("NAME","名称","String"))
//                .add(new ColumnObject("APPID","应用GUID","String"))
                .add(new ColumnObject("HARDWARE","设备名称","String"))
                .add(new ColumnObject("CPU","CPU","Integer"))
                .add(new ColumnObject("CORE","CORE","Integer"))
                .add(new ColumnObject("PARTITIONID","分区号","Integer"))
                .add(new ColumnObject("IPADDRESS","IP地址","String"))
                .add(new ColumnObject("MACADDRESS","MAC地址","String"));
        return mxObj;
    }

    public static MatrixObject msgMXObject() {
        MatrixObject mxObj = new MatrixObject("Message", TYPE_MESSAGE,
                "NAME", "MSGSIZE", "MSGTYPE", "QPTYPE", "QPN", "PRIORITY", "PERIOD", "TRANSINTERVALMIN",
                "PORTNAME", "PORTID", "SENDTYPE", "DESTIP", "DESTMAC", "RECEIVEMODE", "DESTAPP", "DESTESNAME",
                "DESTPORT", "DESTCPU", "DESTCORE", "DESTPARTITION", "DESTQPN");
        mxObj.add(new ColumnObject("NAME","消息名称","String"))
                .add(new ColumnObject("MSGSIZE","长度(bytes)","String"))
                .add(new ColumnObject("MSGTYPE","类型","Enum"))
                .add(new ColumnObject("QPTYPE","QP类型","Enum"))
                .add(new ColumnObject("QPN","QPN","Integer"))
                .add(new ColumnObject("PRIORITY","优先级","Enum"))
                .add(new ColumnObject("PERIOD","周期(us)","Integer"))
                .add(new ColumnObject("TRANSINTERVALMIN","最小传输间隔","Integer"))
                .add(new ColumnObject("PORTNAME","端口名","String"))
                .add(new ColumnObject("PORTID","端口号","Integer"))
                .add(new ColumnObject("SENDTYPE","发送类型","Enum"))
                .add(new ColumnObject("DESTESNAME","目标终端","Enum"))
                .add(new ColumnObject("DESTPORT","目标端口号","String"))
                .add(new ColumnObject("DESTAPP","目标APP","Enum"))
                .add(new ColumnObject("DESTCPU","目标CPU","Integer"))
                .add(new ColumnObject("DESTCORE","目标Core","Integer"))
                .add(new ColumnObject("DESTPARTITION","目标分区","Integer"))
                .add(new ColumnObject("DESTIP","目标IP","String"))
                .add(new ColumnObject("DESTMAC","目标MAC","String"))
                .add(new ColumnObject("RECEIVEMODE","接收模式","String"))
                .add(new ColumnObject("DESTQPN","目标QPN","Integer"));
        return mxObj;
    }

    public static MatrixObject swportMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch Port", TYPE_SWPORT,
                "PORTINDEX", "NAME", "SPEED", "MEDIUM", "LINKEDHWNAME", "LINKEDHWPORT",
                "LINKTYPE", "STATE", "ACLGROUPLIST", "TRUNKMODE", "PVID", "LFC", "PFC", "PFCTYPE", "LFCTHH", "LFCTHL",
                "PFCTHH0", "PFCTHL0", "PFCTHH1", "PFCTHL1", "PFCTHH2", "PFCTHL2", "PFCTHH3", "PFCTHL3",
                "ECN", "ECNTHH", "ECNTHL", "PTPMODE", "PTPPERIOD", "PTPACCURACY");
        mxObj.add(new ColumnObject("PORTINDEX","端口号","Integer"))
                .add(new ColumnObject("NAME","名称","String"))
                .add(new ColumnObject("SPEED","速率Mbps","Integer"))
                .add(new ColumnObject("MEDIUM","介质","String"))
                .add(new ColumnObject("LINKEDHWNAME","连接设备名称","Enum"))
                .add(new ColumnObject("LINKEDHWPORT","连接端口名称","Enum"))
                .add(new ColumnObject("LINKTYPE","链路模式","String"))
                .add(new ColumnObject("STATE","状态","Enum"))
                .add(new ColumnObject("ACLGROUPLIST","ACLGroup列表","String"))
                .add(new ColumnObject("TRUNKMODE","Trunk模式","Enum"))
                .add(new ColumnObject("PVID","VLAN","Enum"))
                .add(new ColumnObject("LFC","LFC状态","Enum"))
                .add(new ColumnObject("PFC","PFC状态","String"))
                .add(new ColumnObject("PFCTYPE","PFC类型","Enum"))
                .add(new ColumnObject("LFCTHH","LFC上界","Double"))
                .add(new ColumnObject("LFCTHL","LFC下界","Double"))
                .add(new ColumnObject("PFCTHH0","PFC0_上界","Double"))
                .add(new ColumnObject("PFCTHL0","PFC0_下界","Double"))
                .add(new ColumnObject("PFCTHH1","PFC1_上界","Double"))
                .add(new ColumnObject("PFCTHL1","PFC1_下界","Double"))
                .add(new ColumnObject("PFCTHH2","PFC2_上界","Double"))
                .add(new ColumnObject("PFCTHL2","PFC2_下界","Double"))
                .add(new ColumnObject("PFCTHH3","PFC3_上界","Double"))
                .add(new ColumnObject("PFCTHL3","PFC3_下界","Double"))
                .add(new ColumnObject("ECN","ECN状态","Enum"))
                .add(new ColumnObject("ECNTHH","ECN上界","Double"))
                .add(new ColumnObject("ECNTHL","ECN下界","Double"))
                .add(new ColumnObject("PTPMODE","PTP模式","Enum"))
                .add(new ColumnObject("PTPPERIOD","PTP周期(ms)","Integer"))
                .add(new ColumnObject("PTPACCURACY","PTP精度(ms)","Float"));
        return mxObj;
    }

    public static MatrixObject swvlanMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch VLAN", TYPE_SWVLAN, "VID", "NAME", "STATE");
        mxObj.add(new ColumnObject("VID","VLAN号","Integer"))
                .add(new ColumnObject("NAME","VLAN名称","String"))
                .add(new ColumnObject("STATE","状态","Enum"));
        return mxObj;
    }

    public static MatrixObject swvlanmacgroupMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch VLAN MACGROUP", TYPE_SWVLAN_MACGROUP, "MAC", "MASK", "GROUPID");
        mxObj.add(new ColumnObject("MAC","MAC地址","String"))
                .add(new ColumnObject("MASK","前缀掩码长度","Integer"))
                .add(new ColumnObject("GROUPID","组号","Integer"));
        return mxObj;
    }

    public static MatrixObject swvlangroupmapMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch VLAN GROUPMAP", TYPE_SWVLAN_GROUPMAP, "GROUPID", "VLANID");
        mxObj.add(new ColumnObject("GROUPID","组号","Enum"))
                .add(new ColumnObject("VLANID","VLAN号","Enum"));
        return mxObj;
    }

    public static MatrixObject swqosMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch QoS", TYPE_SWQOS, "SWNAME", "HQOSMODE", "L4GROUPNODESCHEME", "L4QUEUEGROUPSCHEME", "L2NODESCHEME", "L1NODESCHEME", "L0NODESCHEME", "MAXQUEUELEN");
        return mxObj;
    }

    public static MatrixObject swaclMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch ACL", TYPE_SWACL, "GROUPID","RULEID","ACTION",
                "PROTOCOLTYPE", "SRCANY", "DSTANY", "SRCIPADDR", "DSTIPADDR", "SRCIPWILDCARD", "DSTIPWILDCARD",
                "SRCPORT", "DSTPORT", "SRCMACADDRESS", "DSTMACADDRESS", "SRCMACMASK", "DSTMACMASK", "VLANID");
        mxObj.add(new ColumnObject("GROUPID","组ID","Integer"))
                .add(new ColumnObject("RULEID","Rule ID","Integer"))
                .add(new ColumnObject("ACTION","动作","Enum"))
                .add(new ColumnObject("PROTOCOLTYPE","协议类型","Enum"))
                .add(new ColumnObject("SRCANY","任意源IP","Enum"))
                .add(new ColumnObject("DSTANY","任意目的IP","Enum"))
                .add(new ColumnObject("SRCIPADDR","源IP地址","String"))
                .add(new ColumnObject("DSTIPADDR","目的IP地址","String"))
                .add(new ColumnObject("SRCIPWILDCARD","源IP掩码","String"))
                .add(new ColumnObject("DSTIPWILDCARD","目的IP掩码","String"))
                .add(new ColumnObject("SRCPORT","源端口号","String"))
                .add(new ColumnObject("DSTPORT","目的端口号","String"))
                .add(new ColumnObject("SRCMACADDRESS","源MAC地址","Integer"))
                .add(new ColumnObject("DSTMACADDRESS","目的MAC地址","String"))
                .add(new ColumnObject("SRCMACMASK","源MAC掩码","String"))
                .add(new ColumnObject("DSTMACMASK","目的MAC掩码","String"))
                .add(new ColumnObject("VLANID","VLAN号","Enum"));
        return mxObj;
    }

    public static MatrixObject swBasicAclMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch Basic ACL", TYPE_SWBASICACL, "GROUPID","RULEID","ACTION",
                "SRCANY", "SRCIPADDR", "SRCIPWILDCARD");
        mxObj.add(new ColumnObject("GROUPID","组ID","Integer"))
                .add(new ColumnObject("RULEID","Rule ID","Integer"))
                .add(new ColumnObject("ACTION","动作","Enum"))
                .add(new ColumnObject("SRCANY","任意源IP","Enum"))
                .add(new ColumnObject("SRCIPADDR","源IP地址","String"))
                .add(new ColumnObject("SRCIPWILDCARD","源IP掩码","String"));
        return mxObj;
    }

    public static MatrixObject swAdvanceAclMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch Advance ACL", TYPE_SWADVACL, "GROUPID","RULEID","ACTION",
                "PROTOCOLTYPE", "SRCANY", "DSTANY", "SRCIPADDR", "DSTIPADDR", "SRCIPWILDCARD", "DSTIPWILDCARD",
                "SRCPORT", "DSTPORT");
        mxObj.add(new ColumnObject("GROUPID","组ID","Integer"))
                .add(new ColumnObject("RULEID","Rule ID","Integer"))
                .add(new ColumnObject("ACTION","动作","Enum"))
                .add(new ColumnObject("PROTOCOLTYPE","协议类型","Enum"))
                .add(new ColumnObject("SRCANY","任意源IP","Enum"))
                .add(new ColumnObject("DSTANY","任意目的IP","Enum"))
                .add(new ColumnObject("SRCIPADDR","源IP地址","String"))
                .add(new ColumnObject("DSTIPADDR","目的IP地址","String"))
                .add(new ColumnObject("SRCIPWILDCARD","源IP掩码","String"))
                .add(new ColumnObject("DSTIPWILDCARD","目的IP掩码","String"))
                .add(new ColumnObject("SRCPORT","源端口号","Integer"))
                .add(new ColumnObject("DSTPORT","目的端口号","Integer"));
        return mxObj;
    }

    public static MatrixObject swMacAclMXObject() {
        MatrixObject mxObj = new MatrixObject("Switch Mac ACL", TYPE_SWMACACL, "GROUPID","RULEID","ACTION",
                "SRCMACADDRESS", "DSTMACADDRESS", "SRCMACMASK", "DSTMACMASK", "VLANID");
        mxObj.add(new ColumnObject("GROUPID","组ID","Integer"))
                .add(new ColumnObject("RULEID","Rule ID","Integer"))
                .add(new ColumnObject("ACTION","动作","Enum"))
                .add(new ColumnObject("SRCMACADDRESS","源MAC地址","Integer"))
                .add(new ColumnObject("DSTMACADDRESS","目的MAC地址","String"))
                .add(new ColumnObject("SRCMACMASK","源MAC掩码","String"))
                .add(new ColumnObject("DSTMACMASK","目的MAC掩码","String"))
                .add(new ColumnObject("VLANID","VLAN号","Enum"));
        return mxObj;
    }

    public static MatrixObject chartPortMXObject() {
        MatrixObject mxObj = new MatrixObject("Statistic Port", TYPE_CHART_PORT, "HARDWARE","PORT",
                "SENDNUM", "RECEIVENUM", "SENDBANDWIDTH", "RECEIVEBANDWIDTH",
                "PAUSENUM", "BACKLOG", "DROPNUM");
        mxObj.add(new ColumnObject("HARDWARE","设备","String"))
                .add(new ColumnObject("PORT","端口","String"))
                .add(new ColumnObject("SENDPKTNUM","发送包数量","Integer"))
                .add(new ColumnObject("RECVPKTNUM","接收包数量","Integer"))
                .add(new ColumnObject("SENDNUM","发送帧数量","Integer"))
                .add(new ColumnObject("RECEIVENUM","接收帧数量","Integer"))
                .add(new ColumnObject("SENDBANDWIDTH","发送带宽(Gbps)","Double"))
                .add(new ColumnObject("RECEIVEBANDWIDTH","接收带宽(Gbps)","Double"))
                .add(new ColumnObject("PAUSENUM","接收Pause帧数","Integer"))
                .add(new ColumnObject("BACKLOG","积压帧数","Integer"))
                .add(new ColumnObject("DROPNUM","丢帧数","Integer"));
        return mxObj;
    }

    public static MatrixObject chartMessageMXObject() {
//        MatrixObject mxObj = new MatrixObject("Statistic Message", TYPE_CHART_MSG, "MESSAGE","MESSAGEID","SENDES","SWITCHNAME","RECVES", "ENDTOENDDELAY",
//                 "SENDCOMDELAY", "SENDMACDELAY", "SENDPORTDELAY", "SWITCHDELAY", "RECVPORTDELAY", "RECVMACDELAY", "RECVCOMDELAY", "BANDWIDTH");
        MatrixObject mxObj = new MatrixObject("Statistic Message", TYPE_CHART_MSG, "MESSAGE", "SENDES",
                "SWITCHNAME", "RECVES", "ENDTOENDDELAY", "ENDTOENDJITTER", "SENDSCHDELAY", "SENDBUFDELAY", "SENDPORTDELAY",
                "SWITCHDELAY", "RECVPORTDELAY", "RECVAPPDELAY");
        mxObj.add(new ColumnObject("MESSAGE","消息名称","String"))
                .add(new ColumnObject("SENDES","发送终端","String"))
                .add(new ColumnObject("SWITCHNAME","网络路由","String"))
                .add(new ColumnObject("RECVES","接收终端","String"))
                .add(new ColumnObject("ENDTOENDDELAY","最大端到端延迟(us)","Double"))
                .add(new ColumnObject("ENDTOENDJITTER","端到端抖动(us)","Double"))
                .add(new ColumnObject("SENDSCHDELAY","最大发送调度延迟(us)","Double"))
                .add(new ColumnObject("SENDBUFDELAY","最大发送缓存延迟(us)","Double"))
                .add(new ColumnObject("SENDPORTDELAY","最大发送端口延迟(us)","Double"))
                .add(new ColumnObject("SWITCHDELAY","最大网络延迟(us)","String"))
                .add(new ColumnObject("RECVPORTDELAY","最大接收端口延迟(us)","Double"))
                .add(new ColumnObject("RECVAPPDELAY","最大应用接收延迟(us)","Double"));
        return mxObj;
    }
}
