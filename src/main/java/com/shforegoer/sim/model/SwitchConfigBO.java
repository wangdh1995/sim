package com.shforegoer.sim.model;

public class SwitchConfigBO extends BaseEntity{

    private String hwtype;

    private String vlanmode;

    private String acl;

    private String aclstarttime;

    private String aclendtime;

    private String learnenable;

    private String status;

    public SwitchConfigBO() {
    }

    public String getModel() {
        return hwtype;
    }

    public SwitchConfigBO setModel(String model) {
        this.hwtype = model;
        return this;
    }

    public String getVlanmode() {
        return vlanmode;
    }

    public SwitchConfigBO setVlanmode(String vlanmode) {
        this.vlanmode = vlanmode;
        return this;
    }

    public String getAcl() {
        return acl;
    }

    public SwitchConfigBO setAcl(String acl) {
        this.acl = acl;
        return this;
    }

    public String getAclStartTime() {
        return aclstarttime;
    }

    public SwitchConfigBO setAclStartTime(String aclStartTime) {
        this.aclstarttime = aclStartTime;
        return this;
    }

    public String getAclEndTime() {
        return aclendtime;
    }

    public SwitchConfigBO setAclEndTime(String aclEndTime) {
        this.aclendtime = aclEndTime;
        return this;
    }

    public String getLearnEnable() {
        return learnenable;
    }

    public SwitchConfigBO setLearnEnable(String learnEnable) {
        this.learnenable = learnEnable;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public SwitchConfigBO setStatus(String status) {
        this.status = status;
        return this;
    }
}
