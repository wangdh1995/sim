package com.shforegoer.sim.model;

public class StatisticPortEntity extends BaseEntity{
    private String timestamp;

    private String hardware;

    private String port;

    private String portindex;

    private String sendpktnum;

    private String recvpktnum;

    private String sendnum;

    private String receivenum;

    private String sendbandwidth;
    private String receivebandwidth;

    private String p0sendnum;
    private String p0recvnum;

    private String p1sendnum;
    private String p1recvnum;

    private String p2sendnum;
    private String p2recvnum;

    private String p3sendnum;
    private String p3recvnum;

    private String p4sendnum;
    private String p4recvnum;

    private String p5sendnum;
    private String p5recvnum;

    private String p6sendnum;
    private String p6recvnum;

    private String p7sendnum;
    private String p7recvnum;

    private String pausenum;
    private String backlog;
    private String dropnum;

    public StatisticPortEntity() {
    }

    public StatisticPortEntity(String timestamp, String hardware, String port, String sendbandwidth, String receivebandwidth) {
        this.timestamp = timestamp;
        this.hardware = hardware;
        this.port = port;
        this.sendbandwidth = sendbandwidth;
        this.receivebandwidth = receivebandwidth;
    }

    public StatisticPortEntity(String gid, String hardware, String port, String sendnum, String receivenum, String sendbandwidth, String receivebandwidth) {
        this.setGid(gid);
        this.hardware = hardware;
        this.port = port;
        this.sendnum = sendnum;
        this.receivenum = receivenum;
        this.sendbandwidth = sendbandwidth;
        this.receivebandwidth = receivebandwidth;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getHardware() {
        return hardware;
    }

    public void setHardware(String hardware) {
        this.hardware = hardware;
    }

    public String getPort() {
        return port;
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getPortindex() {
        return portindex;
    }

    public void setPortindex(String portindex) {
        this.portindex = portindex;
    }

    public String getSendpktnum() {
        return sendpktnum;
    }

    public void setSendpktnum(String sendpktnum) {
        this.sendpktnum = sendpktnum;
    }

    public String getRecvpktnum() {
        return recvpktnum;
    }

    public void setRecvpktnum(String recvpktnum) {
        this.recvpktnum = recvpktnum;
    }

    public String getSendnum() {
        return sendnum;
    }

    public void setSendnum(String sendnum) {
        this.sendnum = sendnum;
    }

    public String getReceivenum() {
        return receivenum;
    }

    public void setReceivenum(String receivenum) {
        this.receivenum = receivenum;
    }

    public String getSendbandwidth() {
        return sendbandwidth;
    }

    public void setSendbandwidth(String sendbandwidth) {
        this.sendbandwidth = sendbandwidth;
    }

    public String getReceivebandwidth() {
        return receivebandwidth;
    }

    public void setReceivebandwidth(String receivebandwidth) {
        this.receivebandwidth = receivebandwidth;
    }

    public String getP0sendnum() {
        return p0sendnum;
    }

    public void setP0sendnum(String p0sendnum) {
        this.p0sendnum = p0sendnum;
    }

    public String getP0recvnum() {
        return p0recvnum;
    }

    public void setP0recvnum(String p0recvnum) {
        this.p0recvnum = p0recvnum;
    }

    public String getP1sendnum() {
        return p1sendnum;
    }

    public void setP1sendnum(String p1sendnum) {
        this.p1sendnum = p1sendnum;
    }

    public String getP1recvnum() {
        return p1recvnum;
    }

    public void setP1recvnum(String p1recvnum) {
        this.p1recvnum = p1recvnum;
    }

    public String getP2sendnum() {
        return p2sendnum;
    }

    public void setP2sendnum(String p2sendnum) {
        this.p2sendnum = p2sendnum;
    }

    public String getP2recvnum() {
        return p2recvnum;
    }

    public void setP2recvnum(String p2recvnum) {
        this.p2recvnum = p2recvnum;
    }

    public String getP3sendnum() {
        return p3sendnum;
    }

    public void setP3sendnum(String p3sendnum) {
        this.p3sendnum = p3sendnum;
    }

    public String getP3recvnum() {
        return p3recvnum;
    }

    public void setP3recvnum(String p3recvnum) {
        this.p3recvnum = p3recvnum;
    }

    public String getP4sendnum() {
        return p4sendnum;
    }

    public void setP4sendnum(String p4sendnum) {
        this.p4sendnum = p4sendnum;
    }

    public String getP4recvnum() {
        return p4recvnum;
    }

    public void setP4recvnum(String p4recvnum) {
        this.p4recvnum = p4recvnum;
    }

    public String getP5sendnum() {
        return p5sendnum;
    }

    public void setP5sendnum(String p5sendnum) {
        this.p5sendnum = p5sendnum;
    }

    public String getP5recvnum() {
        return p5recvnum;
    }

    public void setP5recvnum(String p5recvnum) {
        this.p5recvnum = p5recvnum;
    }

    public String getP6sendnum() {
        return p6sendnum;
    }

    public void setP6sendnum(String p6sendnum) {
        this.p6sendnum = p6sendnum;
    }

    public String getP6recvnum() {
        return p6recvnum;
    }

    public void setP6recvnum(String p6recvnum) {
        this.p6recvnum = p6recvnum;
    }

    public String getP7sendnum() {
        return p7sendnum;
    }

    public void setP7sendnum(String p7sendnum) {
        this.p7sendnum = p7sendnum;
    }

    public String getP7recvnum() {
        return p7recvnum;
    }

    public void setP7recvnum(String p7recvnum) {
        this.p7recvnum = p7recvnum;
    }

    public String getPausenum() {
        return pausenum;
    }

    public void setPausenum(String pausenum) {
        this.pausenum = pausenum;
    }

    public String getBacklog() {
        return backlog;
    }

    public void setBacklog(String backlog) {
        this.backlog = backlog;
    }

    public String getDropnum() {
        return dropnum;
    }

    public void setDropnum(String dropnum) {
        this.dropnum = dropnum;
    }
}
