package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SwAclEntity extends BaseEntity{
    private StringProperty groupid = new SimpleStringProperty("");
    private StringProperty ruleid = new SimpleStringProperty("");
    private StringProperty action = new SimpleStringProperty("");
    private StringProperty protocoltype = new SimpleStringProperty("");
    private StringProperty srcany = new SimpleStringProperty("0");
    private StringProperty dstany = new SimpleStringProperty("0");
    private StringProperty srcipaddr = new SimpleStringProperty("");
    private StringProperty dstipaddr = new SimpleStringProperty("");
    private StringProperty srcipwildcard = new SimpleStringProperty("");
    private StringProperty dstipwildcard = new SimpleStringProperty("");
    private StringProperty srcport = new SimpleStringProperty("");
    private StringProperty dstport = new SimpleStringProperty("");
    private StringProperty srcmacaddress = new SimpleStringProperty("");
    private StringProperty dstmacaddress = new SimpleStringProperty("");
    private StringProperty srcmacmask = new SimpleStringProperty("");
    private StringProperty dstmacmask = new SimpleStringProperty("");
    private StringProperty vlanid = new SimpleStringProperty("");

    public SwAclEntity() {
    }

    public SwAclEntity(String gid, String groupid, String ruleid, String action, String protocoltype, String srcany, String dstany,
                       String srcipaddr, String dstipaddr, String srcipwildcard, String dstipwildcard, String srcPort,
                       String dstPort, String srcmacaddress, String dstmacaddress, String srcmacmask,
                       String dstmacmask, String vlanid) {
        setGid(gid);
        this.groupid.set(groupid);
        this.ruleid.set(ruleid);
        this.action.set(action);
        this.protocoltype.set(protocoltype);
        this.srcany.set(srcany);
        this.dstany.set(dstany);
        this.srcipaddr.set(srcipaddr);
        this.dstipaddr.set(dstipaddr);
        this.srcipwildcard.set(srcipwildcard);
        this.dstipwildcard.set(dstipwildcard);
        this.srcport.set(srcPort);
        this.dstport.set(dstPort);
        this.srcmacaddress.set(srcmacaddress);
        this.dstmacaddress.set(dstmacaddress);
        this.srcmacmask.set(srcmacmask);
        this.dstmacmask.set(dstmacmask);
        this.vlanid.set(vlanid);
    }

    public String getGroupid() {
        return groupid.get();
    }

    public void setGroupid(String groupid) {
        this.groupid.set(groupid);
    }

    public String getRuleid() {
        return ruleid.get();
    }

    public void setRuleid(String ruleid) {
        this.ruleid.set(ruleid);
    }

    public String getAction() {
        return action.get();
    }

    public void setAction(String action) {
        this.action.set(action);
    }

    public String getProtocoltype() {
        return protocoltype.get();
    }

    public void setProtocoltype(String protocoltype) {
        this.protocoltype.set(protocoltype);
    }

    public String getSrcany() {
        return srcany.get();
    }

    public void setSrcany(String srcany) {
        this.srcany.set(srcany);
    }

    public String getDstany() {
        return dstany.get();
    }

    public void setDstany(String dstany) {
        this.dstany.set(dstany);
    }

    public String getSrcipaddr() {
        return srcipaddr.get();
    }

    public void setSrcipaddr(String srcipaddr) {
        this.srcipaddr.set(srcipaddr);
    }

    public String getDstipaddr() {
        return dstipaddr.get();
    }

    public void setDstipaddr(String dstipaddr) {
        this.dstipaddr.set(dstipaddr);
    }

    public String getSrcipwildcard() {
        return srcipwildcard.get();
    }

    public void setSrcipwildcard(String srcipwildcard) {
        this.srcipwildcard.set(srcipwildcard);
    }

    public String getDstipwildcard() {
        return dstipwildcard.get();
    }

    public void setDstipwildcard(String dstipwildcard) {
        this.dstipwildcard.set(dstipwildcard);
    }

    public String getSrcport() {
        return srcport.get();
    }

    public void setSrcport(String srcport) {
        this.srcport.set(srcport);
    }

    public String getDstport() {
        return dstport.get();
    }

    public void setDstport(String dstport) {
        this.dstport.set(dstport);
    }

    public String getSrcmacaddress() {
        return srcmacaddress.get();
    }

    public void setSrcmacaddress(String srcmacaddress) {
        this.srcmacaddress.set(srcmacaddress);
    }

    public String getDstmacaddress() {
        return dstmacaddress.get();
    }

    public void setDstmacaddress(String dstmacaddress) {
        this.dstmacaddress.set(dstmacaddress);
    }

    public String getSrcmacmask() {
        return srcmacmask.get();
    }

    public void setSrcmacmask(String srcmacmask) {
        this.srcmacmask.set(srcmacmask);
    }

    public String getDstmacmask() {
        return dstmacmask.get();
    }

    public void setDstmacmask(String dstmacmask) {
        this.dstmacmask.set(dstmacmask);
    }

    public String getVlanid() {
        return vlanid.get();
    }

    public void setVlanid(String vlanid) {
        this.vlanid.set(vlanid);
    }
}
