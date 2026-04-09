package com.shforegoer.sim.model.export;

import com.shforegoer.sim.model.SwitchParamBO;

public class PtpConfigDO extends BaseDO {
    private String ptpmode;

    private String ptpip;

    private String ptpport;

    private String ptpperiod;

    private String ptpaccuracy;

    public PtpConfigDO() {
    }

    public PtpConfigDO(SwitchParamBO switchParamBO) {
//        this.ptpmode = switchParamBO.getPtpmode();
//        this.ptpip = switchParamBO.getPtpip();
//        this.ptpport = switchParamBO.getPtpport();
//        this.ptpperiod = switchParamBO.getPtpperiod();
//        this.ptpaccuracy = switchParamBO.getPtpaccuracy();
    }

    public String getPtpmode() {
        return ptpmode;
    }

    public String getPtpip() {
        return ptpip;
    }

    public String getPtpport() {
        return ptpport;
    }

    public String getPtpperiod() {
        return ptpperiod;
    }

    public String getPtpaccuracy() {
        return ptpaccuracy;
    }
}
