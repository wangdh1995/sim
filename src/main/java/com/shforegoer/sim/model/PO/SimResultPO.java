package com.shforegoer.sim.model.PO;

public class SimResultPO extends BaseModel {
    /**
     * 仿真时刻，精确到小数点后9位
     */
    double time;
    /**
     * 日志类型，INFO、DISCARD
     */
    String logType;
    /**
     * BaseModel.type: 设备类型
     * BaseModel.name：设备名称
     */
    /**
     * 终端中间节点名称，如tcp、udp、switch、port等
     */
    String node;
    /**
     * 设备端口号
     */
    Integer port;
    /**
     * 收发类型：send、recv
     */
    String direction;
    /**
     * 消息协议类型：tcp、udp、rdma
     */
    String protocol;
    /**
     * 消息名称
     */
    String message;
    /**
     * 消息长度，包括协议包头，单位字节
     */
    Integer msgSize;
    /**
     * 消息序号，用于区分周期性发送消息
     */
    String sequence;
    /**
     * 消息是否分片
     */
    Integer isSegment;
    /**
     * 消息分片序号
     */
    Integer segSeq;
    /**
     * 消息分类：
     * APP=普通业务消息
     * PAUSE=流控消息帧
     * CNP=ECN拥塞通知
     */
    String msgType;
    /**
     * 消息优先级
     */
    Integer priority;
    /**
     * 源设备IP
     */
    String srcIp;
    /**
     * 源设备端口
     */
    Integer srcPort;
    /**
     * 目的设备IP
     */
    String dstIp;
    /**
     * 目的设备端口
     */
    Integer dstPort;
    /**
     * 真实源IP
     */
    String realSrcIp;
    /**
     * 真实源端口
     */
    Integer realSrcPort;
    /**
     * 真实目的IP
     */
    String realDstIp;
    /**
     * 真实目的端口
     */
    Integer realDstPort;
    /**
     * 外键，关联仿真记录
     */
    Integer exeId;

    public SimResultPO() {
    }

    public SimResultPO(double time, String logType, String type, String name, String node, Integer port,
                       String direction, String protocol, String message, Integer msgSize, String sequence,
                       Integer isSegment, Integer segSeq, String msgType,
                       Integer priority, String srcIp, Integer srcPort, String dstIp, Integer dstPort,
                       String realSrcIp, Integer realSrcPort, String realDstIp, Integer realDstPort) {
        super(name, type);
        this.time = time;
        this.logType = logType;
        this.node = node;
        this.port = port;
        this.direction = direction;
        this.protocol = protocol;
        this.message = message;
        this.msgSize = msgSize;
        this.sequence = sequence;
        this.isSegment = isSegment;
        this.segSeq = segSeq;
        this.msgType = msgType;
        this.priority = priority;
        this.srcIp = srcIp;
        this.srcPort = srcPort;
        this.dstIp = dstIp;
        this.dstPort = dstPort;
        this.realSrcIp = realSrcIp;
        this.realSrcPort = realSrcPort;
        this.realDstIp = realDstIp;
        this.realDstPort = realDstPort;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public String getNode() {
        return node;
    }

    public void setNode(String node) {
        this.node = node;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getMsgSize() {
        return msgSize;
    }

    public void setMsgSize(Integer msgSize) {
        this.msgSize = msgSize;
    }

    public String getSequence() {
        return sequence;
    }

    public void setSequence(String sequence) {
        this.sequence = sequence;
    }

    public Integer getIsSegment() {
        return isSegment;
    }

    public void setIsSegment(Integer isSegment) {
        this.isSegment = isSegment;
    }

    public Integer getSegSeq() {
        return segSeq;
    }

    public void setSegSeq(Integer segSeq) {
        this.segSeq = segSeq;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getSrcIp() {
        return srcIp;
    }

    public void setSrcIp(String srcIp) {
        this.srcIp = srcIp;
    }

    public Integer getSrcPort() {
        return srcPort;
    }

    public void setSrcPort(Integer srcPort) {
        this.srcPort = srcPort;
    }

    public String getDstIp() {
        return dstIp;
    }

    public void setDstIp(String dstIp) {
        this.dstIp = dstIp;
    }

    public Integer getDstPort() {
        return dstPort;
    }

    public void setDstPort(Integer dstPort) {
        this.dstPort = dstPort;
    }

    public String getRealSrcIp() {
        return realSrcIp;
    }

    public void setRealSrcIp(String realSrcIp) {
        this.realSrcIp = realSrcIp;
    }

    public Integer getRealSrcPort() {
        return realSrcPort;
    }

    public void setRealSrcPort(Integer realSrcPort) {
        this.realSrcPort = realSrcPort;
    }

    public String getRealDstIp() {
        return realDstIp;
    }

    public void setRealDstIp(String realDstIp) {
        this.realDstIp = realDstIp;
    }

    public Integer getRealDstPort() {
        return realDstPort;
    }

    public void setRealDstPort(Integer realDstPort) {
        this.realDstPort = realDstPort;
    }

    public Integer getExeId() {
        return exeId;
    }

    public void setExeId(Integer exeId) {
        this.exeId = exeId;
    }
}
