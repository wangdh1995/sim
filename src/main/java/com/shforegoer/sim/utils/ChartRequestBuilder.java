package com.shforegoer.sim.utils;

import java.util.*;
import java.util.function.Function;

import com.shforegoer.sim.model.BaseEntity;
import com.shforegoer.sim.model.StatisticMsgEntity;
import com.shforegoer.sim.model.StatisticPortEntity;
import com.shforegoer.sim.utils.ChartViewRequest.BarViewData;
import com.shforegoer.sim.utils.ChartViewRequest.BarViewDef;
import com.shforegoer.sim.utils.ChartViewRequest.PieViewData;
import com.shforegoer.sim.utils.ChartViewRequest.PieViewDef;
import com.shforegoer.sim.utils.ChartViewRequest.LineViewData;
import com.shforegoer.sim.utils.ChartViewRequest.LineViewDef;

public class ChartRequestBuilder {

//    static double[] thresholds = new double[] { 0.05, 0.1, 0.2, 0.4 };

//    static String[] COLORS = new String[] {"green", "pink", "orange", "blue", "yellow", "red" };
//    static String[] COLORS = new String[] {"#337328", "#08A018", "#E29253", "#86888A", "#9F6D5F", "#9F5A57"};

    /**
     * @param results
     * @param showPieView
     * @return
     */
    public static ChartViewRequest buildPortBandWidthRequest(List<StatisticPortEntity> results, boolean showPieView) {
        return buildBandWidthRequest("端口收发带宽", "发送", results,
                showPieView ? new double[] { 10.0, 100.0 } : null, result -> {
                    StatisticPortEntity entity = (StatisticPortEntity) result;
                    return entity.getGid() + ":" + entity.getHardware() + "." + entity.getPort();
                });
    }

    /**
     * @param results
     * @param showPieView
     * @return
     */
    public static ChartViewRequest buildMessageDelayRequest(List<StatisticMsgEntity> results, boolean showPieView) {
        return buildDelayRequest("消息端到端延迟", "延迟(us)", results,
                showPieView ? new double[] { 100.0, 50.0, 10.0, 0.0 } : null, result -> {
                    StatisticMsgEntity entity = (StatisticMsgEntity) result;
                    return entity.getGid() + ":" + entity.getMessage();
                });
    }

    public static ChartViewRequest buildPortBandwidthSequenceRequest(List<StatisticPortEntity> results) {
        ChartViewRequest cvr = new ChartViewRequest();
        cvr.setTitle("端口收发带宽");
        LineViewDef lvd = new LineViewDef();
        List<Double> times = new ArrayList<>();

        LineViewData send = new LineViewData();
        LineViewData recv = new LineViewData();
        send.setName("SendBandwidth(Gbps)");
        recv.setName("RecvBandwidth(Gbps)");
        for (StatisticPortEntity tmp : results) {
            times.add(Double.valueOf(tmp.getTimestamp()));
            send.getData().add(Double.valueOf(tmp.getSendbandwidth()));
            recv.getData().add(Double.valueOf(tmp.getReceivebandwidth()));
        }
        lvd.getDatum().add(send);
        lvd.getDatum().add(recv);
        lvd.setTimes(times);
        cvr.setLineViewDef(lvd);
        return cvr;
    }

    public static ChartViewRequest buildMessageDelaySequenceRequest(List<StatisticMsgEntity> results) {
        ChartViewRequest cvr = new ChartViewRequest();
        cvr.setTitle("消息端到端延迟");
        LineViewDef lvd = new LineViewDef();
        List<Double> times = new ArrayList<>();

        LineViewData ld = new LineViewData();
        ld.setName("EndtoEnd(us)");
        for (StatisticMsgEntity tmp : results) {
            times.add(Double.valueOf(tmp.getTimestamp()));
            ld.getData().add(Double.valueOf(tmp.getEndtoenddelay()));
        }
        lvd.getDatum().add(ld);
        lvd.setTimes(times);
        cvr.setLineViewDef(lvd);
        return cvr;
    }

    /**
     *
     * @param title
     * @param dataName
     * @param results
     * @param perc
     * @param labelFunc
     * @return
     */
    protected static ChartViewRequest buildBandWidthRequest(String title, String dataName, List<StatisticPortEntity> results,
                                                     double[] perc, Function<BaseEntity, String> labelFunc) {
        List<BaseEntity> baseResults = new ArrayList<>();
        for (StatisticPortEntity tmp : results) {
            baseResults.add(tmp);
        }
        return buildBvRequest(title, dataName, baseResults, perc, result -> {
            List<BarViewData> list = new ArrayList<>();
            StatisticPortEntity entity = (StatisticPortEntity) result;
            Double sendBw = null, recvBw = null;
            try {
                sendBw = Double.valueOf(entity.getSendbandwidth());
                recvBw = Double.valueOf(entity.getReceivebandwidth());
            } catch (NumberFormatException nfe) {
                if (null == sendBw) sendBw = 0.0;
                if (null == recvBw) recvBw = 0.0;
            }
            BarViewData data = new BarViewData();
            data.setInd(entity.getGid());
            data.setVal(sendBw);
            list.add(data);
            BarViewData receive = new BarViewData();
            receive.setInd(entity.getGid());
            receive.setVal(recvBw);
            list.add(receive);
            return list;
        }, labelFunc);
    }

    /**
     *
     * @param title
     * @param dataName
     * @param results
     * @param perc
     * @param labelFunc
     * @return
     */
    public static ChartViewRequest buildDelayRequest(String title, String dataName, List<StatisticMsgEntity> results,
                                                     double[] perc, Function<BaseEntity, String> labelFunc) {
        List<BaseEntity> baseResults = new ArrayList<>();
        for (StatisticMsgEntity tmp : results) {
            baseResults.add(tmp);
        }
        return buildBvRequest(title, dataName, baseResults, perc, result -> {
            List<BarViewData> list = new ArrayList<>();
            BarViewData data = new BarViewData();
            StatisticMsgEntity entity = (StatisticMsgEntity) result;
            data.setInd(entity.getGid());
            data.setVal(Double.valueOf(entity.getEndtoenddelay()));
            list.add(data);
            return list;
        }, labelFunc);
    }

    /**
     *
     * @param title
     * @param dataName
     * @param results
     * @param perc
     * @param valFunc
     * @param labelFunc
     * @return
     */
    protected static ChartViewRequest buildBvRequest(String title, String dataName, List<BaseEntity> results, double[] perc,
                                                     Function<BaseEntity, List<BarViewData>> valFunc,
                                                     Function<BaseEntity, String> labelFunc) {
        ChartViewRequest cvr = new ChartViewRequest();
        cvr.setTitle(title);
        BarViewDef bvd = new BarViewDef();
        bvd.setDataName(dataName);
        cvr.setBarViewDef(bvd);
        if (perc != null) {
            if (perc.length > 1) {
                bvd.setUpper(perc[perc.length - 1]);
                if (perc.length > 2) {
                    bvd.setLower(perc[1]);
                } else {
                    bvd.setLower(perc[0]);
                }
            }
        }
        for (BaseEntity result : results) {
            List<BarViewData> datas = valFunc.apply(result);
            if (datas != null) {
                if (labelFunc != null) {
                    for (BarViewData tmp : datas) {
                        tmp.setDtl(labelFunc.apply(result));
                    }
                }
                bvd.getDatum().add(datas.get(0));
                if (datas.size() > 1) {
                    bvd.getSnatDatum().add(datas.get(1));
                }
            }
        }
        if (perc != null) {
            cvr.setPieViewDef(getPieViewDef("概况", bvd.getDatum(), perc));
        }
        return cvr;
    }

    /**
     * @param title
     * @param dataList
     * @param perc
     * @return
     */
    protected static PieViewDef getPieViewDef(String title, List<BarViewData> dataList, double[] perc) {
        Map<Double, Integer> map = new LinkedHashMap<>();
        for (double i : perc) {
            map.put(i, 0);
        }
        for (BarViewData data : dataList) {
            for (Map.Entry<Double, Integer> entry : map.entrySet()) {
                if (data.getVal() > entry.getKey()) {
                    entry.setValue(entry.getValue() + 1);
                    break;
                }
            }
        }
        PieViewDef pvd = new PieViewDef();
        pvd.setDataName(title);
        pvd.setRadius(55);
//         int index = 0;
        int total = 0;
        for (Map.Entry<Double, Integer> entry : map.entrySet()) {
            PieViewData pvdata = new PieViewData();
            pvdata.setName(">" + entry.getKey());
//            pvdata.setColor(COLORS[index++]);
            pvdata.setValue(entry.getValue().doubleValue());
            pvd.getDatum().add(pvdata);
            total += pvdata.getValue();
        }
        if (total < dataList.size()) {
            PieViewData pvdata = new PieViewData();
            pvdata.setName("Other");
//            pvdata.setColor(COLORS[index++]);
            pvdata.setValue(new Double(dataList.size() - total));
            pvd.getDatum().add(pvdata);
        }
        return pvd;
    }
}
