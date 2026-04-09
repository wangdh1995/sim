package com.shforegoer.sim.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SwPortEntity extends BaseEntity{

    private StringProperty portindex = new SimpleStringProperty("");

    private StringProperty name = new SimpleStringProperty("");

    private StringProperty speed = new SimpleStringProperty("");

    private StringProperty medium = new SimpleStringProperty("");

    private StringProperty linkedhwname = new SimpleStringProperty("");

    private StringProperty linkedhwport = new SimpleStringProperty("");

    private StringProperty linktype = new SimpleStringProperty("");

    private StringProperty mac = new SimpleStringProperty("");

    private StringProperty state = new SimpleStringProperty("");

    private StringProperty aclgrouplist = new SimpleStringProperty("");

    private StringProperty trunkmode = new SimpleStringProperty("");

    private StringProperty pvid = new SimpleStringProperty("");

    private StringProperty lfc = new SimpleStringProperty("");

    private StringProperty pfc = new SimpleStringProperty("");

    private StringProperty pfctype = new SimpleStringProperty("");

    private StringProperty lfcthh = new SimpleStringProperty("");

    private StringProperty lfcthl = new SimpleStringProperty("");

    private StringProperty pfcthh0 = new SimpleStringProperty("");
    private StringProperty pfcthl0 = new SimpleStringProperty("");
    private StringProperty pfcthh1 = new SimpleStringProperty("");
    private StringProperty pfcthl1 = new SimpleStringProperty("");
    private StringProperty pfcthh2 = new SimpleStringProperty("");
    private StringProperty pfcthl2 = new SimpleStringProperty("");
    private StringProperty pfcthh3 = new SimpleStringProperty("");
    private StringProperty pfcthl3 = new SimpleStringProperty("");

    private StringProperty ecn = new SimpleStringProperty("");
    private StringProperty ecnthh = new SimpleStringProperty("");
    private StringProperty ecnthl = new SimpleStringProperty("");

    private StringProperty ptpmode = new SimpleStringProperty("");
    private StringProperty ptpperiod = new SimpleStringProperty("");
    private StringProperty ptpaccuracy = new SimpleStringProperty("");

    public SwPortEntity() {
    }

    public SwPortEntity(String gid, String portindex, String name, String speed, String medium, String linkedhwname,
                        String linkedhwport, String linktype, String mac, String state, String aclgrouplist,
                        String pvid, String trunkmode, String lfc, String pfc, String pfctype, String lfcThh,
                        String lfcThl, String pfcThh0, String pfcThl0, String pfcThh1, String pfcThl1,
                        String pfcThh2, String pfcThl2, String pfcThh3, String pfcThl3, String ecn, String ecnThh,
                        String ecnThl, String ptpMode, String ptpPeriod, String ptpAccuracy) {
        setGid(gid);
        this.portindex.set(portindex);
        this.name.set(name);
        this.speed.set(speed);
        this.medium.set(medium);
        this.linkedhwname.set(linkedhwname);
        this.linkedhwport.set(linkedhwport);
        this.linktype.set(linktype);
        this.mac.set(mac);
        this.state.set(state);
        this.aclgrouplist.set(aclgrouplist);
        this.pvid.set(pvid);
        this.trunkmode.set(trunkmode);
        this.lfc.set(lfc);
        this.pfc.set(pfc);
        this.pfctype.set(pfctype);
        this.lfcthh.set(lfcThh);
        this.lfcthl.set(lfcThl);
        this.pfcthh0.set(pfcThh0);
        this.pfcthl0.set(pfcThl0);
        this.pfcthh1.set(pfcThh1);
        this.pfcthl1.set(pfcThl1);
        this.pfcthh2.set(pfcThh2);
        this.pfcthl2.set(pfcThl2);
        this.pfcthh3.set(pfcThh3);
        this.pfcthl3.set(pfcThl3);
        this.ecn.set(ecn);
        this.ecnthh.set(ecnThh);
        this.ecnthl.set(ecnThl);
        this.ptpmode.set(ptpMode);
        this.ptpperiod.set(ptpPeriod);
        this.ptpaccuracy.set(ptpAccuracy);
    }

    public String getPortindex() {
        return portindex.get();
    }

    public void setPortindex(String portindex) {
        this.portindex.set(portindex);
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getSpeed() {
        return speed.get();
    }

    public void setSpeed(String speed) {
        this.speed.set(speed);
    }

    public String getMedium() {
        return medium.get();
    }

    public void setMedium(String medium) {
        this.medium.set(medium);
    }

    public String getLinkedhwname() {
        return linkedhwname.get();
    }

    public void setLinkedhwname(String linkedhwname) {
        this.linkedhwname.set(linkedhwname);
    }

    public String getLinkedhwport() {
        return linkedhwport.get();
    }

    public void setLinkedhwport(String linkedhwport) {
        this.linkedhwport.set(linkedhwport);
    }

    public String getLinktype() {
        return linktype.get();
    }

    public void setLinktype(String linktype) {
        this.linktype.set(linktype);
    }

    public String getMac() {
        return mac.get();
    }

    public void setMac(String mac) {
        this.mac.set(mac);
    }

    public String getState() {
        return state.get();
    }

    public void setState(String state) {
        this.state.set(state);
    }

    public String getAclgrouplist() {
        return aclgrouplist.get();
    }

    public void setAclgrouplist(String aclgrouplist) {
        this.aclgrouplist.set(aclgrouplist);
    }

    public String getTrunkmode() {
        return trunkmode.get();
    }

    public void setTrunkmode(String trunkmode) {
        this.trunkmode.set(trunkmode);
    }

    public String getPvid() {
        return pvid.get();
    }

    public void setPvid(String pvid) {
        this.pvid.set(pvid);
    }

    public String getLfc() {
        return lfc.get();
    }

    public void setLfc(String lfc) {
        this.lfc.set(lfc);
    }

    public String getPfc() {
        return pfc.get();
    }

    public void setPfc(String pfc) {
        this.pfc.set(pfc);
    }

    public String getPfctype() {
        return pfctype.get();
    }

    public void setPfctype(String pfctype) {
        this.pfctype.set(pfctype);
    }

    public String getLfcthh() {
        return lfcthh.get();
    }

    public void setLfcthh(String lfcthh) {
        this.lfcthh.set(lfcthh);
    }

    public String getLfcthl() {
        return lfcthl.get();
    }

    public void setLfcthl(String lfcthl) {
        this.lfcthl.set(lfcthl);
    }

    public String getPfcthh0() {
        return pfcthh0.get();
    }

    public void setPfcthh0(String pfcthh0) {
        this.pfcthh0.set(pfcthh0);
    }

    public String getPfcthl0() {
        return pfcthl0.get();
    }

    public void setPfcthl0(String pfcthl0) {
        this.pfcthl0.set(pfcthl0);
    }

    public String getPfcthh1() {
        return pfcthh1.get();
    }

    public void setPfcthh1(String pfcthh1) {
        this.pfcthh1.set(pfcthh1);
    }

    public String getPfcthl1() {
        return pfcthl1.get();
    }

    public void setPfcthl1(String pfcthl1) {
        this.pfcthl1.set(pfcthl1);
    }

    public String getPfcthh2() {
        return pfcthh2.get();
    }

    public void setPfcthh2(String pfcthh2) {
        this.pfcthh2.set(pfcthh2);
    }

    public String getPfcthl2() {
        return pfcthl2.get();
    }

    public void setPfcthl2(String pfcthl2) {
        this.pfcthl2.set(pfcthl2);
    }

    public String getPfcthh3() {
        return pfcthh3.get();
    }

    public void setPfcthh3(String pfcthh3) {
        this.pfcthh3.set(pfcthh3);
    }

    public String getPfcthl3() {
        return pfcthl3.get();
    }

    public void setPfcthl3(String pfcthl3) {
        this.pfcthl3.set(pfcthl3);
    }

    public String getEcn() {
        return ecn.get();
    }

    public void setEcn(String ecn) {
        this.ecn.set(ecn);
    }

    public String getEcnthh() {
        return ecnthh.get();
    }

    public void setEcnthh(String ecnthh) {
        this.ecnthh.set(ecnthh);
    }

    public String getEcnthl() {
        return ecnthl.get();
    }

    public void setEcnthl(String ecnthl) {
        this.ecnthl.set(ecnthl);
    }

    public String getPtpmode() {
        return ptpmode.get();
    }

    public void setPtpmode(String ptpmode) {
        this.ptpmode.set(ptpmode);
    }

    public String getPtpperiod() {
        return ptpperiod.get();
    }

    public void setPtpperiod(String ptpperiod) {
        this.ptpperiod.set(ptpperiod);
    }

    public String getPtpaccuracy() {
        return ptpaccuracy.get();
    }

    public void setPtpaccuracy(String ptpaccuracy) {
        this.ptpaccuracy.set(ptpaccuracy);
    }
}
