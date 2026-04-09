package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class MsgEntity extends BaseEntity{

    private StringProperty name = new SimpleStringProperty("");

    private StringProperty msgsize = new SimpleStringProperty("");

    private StringProperty msgtype = new SimpleStringProperty("");

    private StringProperty qptype = new SimpleStringProperty("");

    private StringProperty qpn = new SimpleStringProperty("");

    private StringProperty priority = new SimpleStringProperty("");

    private StringProperty period = new SimpleStringProperty("");

    private StringProperty transintervalmin = new SimpleStringProperty("");

    private StringProperty portname = new SimpleStringProperty("");

    private StringProperty portid = new SimpleStringProperty("");

    private StringProperty sendtype = new SimpleStringProperty("");

    private StringProperty appid = new SimpleStringProperty("");

    private StringProperty destip = new SimpleStringProperty("");

    private StringProperty destmac = new SimpleStringProperty("");

    private StringProperty receivemode = new SimpleStringProperty("");

    private StringProperty destapp = new SimpleStringProperty("");

    private StringProperty destesname = new SimpleStringProperty("");

    private StringProperty destport = new SimpleStringProperty("");

    private StringProperty destcpu = new SimpleStringProperty("");

    private StringProperty destcore = new SimpleStringProperty("");

    private StringProperty destpartition = new SimpleStringProperty("");

    private StringProperty destqpn = new SimpleStringProperty("");

    public MsgEntity() {
    }

    public MsgEntity(String gid, String name, String msgsize, String msgtype, String qptype, String qpn, String priority,
                     String period, String transintervalmin, String portname, String portid, String sendtype, String destip,
                     String destmac, String receivemode, String destapp, String destesname, String destport,
                     String destcpu, String destcore, String destpartition, String destqpn) {
        setGid(gid);
        this.name.set(name);
        this.msgsize.set(msgsize);
        this.msgtype.set(msgtype);
        this.qptype.set(qptype);
        this.qpn.set(qpn);
        this.priority.set(priority);
        this.period.set(period);
        this.transintervalmin.set(transintervalmin);
        this.portname.set(portname);
        this.portid.set(portid);
        this.sendtype.set(sendtype);
        this.destip.set(destip);
        this.destmac.set(destmac);
        this.receivemode.set(receivemode);
        this.destapp.set(destapp);
        this.destesname.set(destesname);
        this.destport.set(destport);
        this.destcpu.set(destcpu);
        this.destcore.set(destcore);
        this.destpartition.set(destpartition);
        this.destqpn.set(destqpn);
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getMsgsize() {
        return msgsize.get();
    }

    public void setMsgsize(String msgsize) {
        this.msgsize.set(msgsize);
    }

    public String getMsgtype() {
        return msgtype.get();
    }

    public void setMsgtype(String msgtype) {
        this.msgtype.set(msgtype);
    }

    public String getQptype() {
        return qptype.get();
    }

    public void setQptype(String qptype) {
        this.qptype.set(qptype);
    }

    public String getQpn() {
        return qpn.get();
    }

    public void setQpn(String qpn) {
        this.qpn.set(qpn);
    }

    public String getPriority() {
        return priority.get();
    }

    public void setPriority(String priority) {
        this.priority.set(priority);
    }

    public String getPeriod() {
        return period.get();
    }

    public void setPeriod(String period) {
        this.period.set(period);
    }

    public String getTransintervalmin() {
        return transintervalmin.get();
    }

    public void setTransintervalmin(String transintervalmin) {
        this.transintervalmin.set(transintervalmin);
    }

    public String getPortname() {
        return portname.get();
    }

    public void setPortname(String portname) {
        this.portname.set(portname);
    }

    public String getPortid() {
        return portid.get();
    }

    public void setPortid(String portid) {
        this.portid.set(portid);
    }

    public String getSendtype() {
        return sendtype.get();
    }

    public void setSendtype(String sendType) {
        this.sendtype.set(sendType);
    }

    public String getAppid() {
        return appid.get();
    }

    public void setAppid(String appid) {
        this.appid.set(appid);
    }

    public String getDestip() {
        return destip.get();
    }

    public void setDestip(String destip) {
        this.destip.set(destip);
    }

    public String getDestmac() {
        return destmac.get();
    }

    public void setDestmac(String destmac) {
        this.destmac.set(destmac);
    }

    public String getReceivemode() {
        return receivemode.get();
    }

    public void setReceivemode(String receivemode) {
        this.receivemode.set(receivemode);
    }

    public String getDestapp() {
        return destapp.get();
    }

    public void setDestapp(String destapp) {
        this.destapp.set(destapp);
    }

    public String getDestesname() {
        return destesname.get();
    }

    public void setDestesname(String destesname) {
        this.destesname.set(destesname);
    }

    public String getDestport() {
        return destport.get();
    }

    public void setDestport(String destport) {
        this.destport.set(destport);
    }

    public String getDestcpu() {
        return destcpu.get();
    }

    public void setDestcpu(String destcpu) {
        this.destcpu.set(destcpu);
    }

    public String getDestcore() {
        return destcore.get();
    }

    public void setDestcore(String destcore) {
        this.destcore.set(destcore);
    }

    public String getDestpartition() {
        return destpartition.get();
    }

    public void setDestpartition(String destpartition) {
        this.destpartition.set(destpartition);
    }

    public String getDestqpn() {
        return destqpn.get();
    }

    public void setDestqpn(String destqpn) {
        this.destqpn.set(destqpn);
    }
}
