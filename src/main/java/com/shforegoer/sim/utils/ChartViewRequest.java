package com.shforegoer.sim.utils;

import com.google.gson.Gson;

import java.util.*;

/**
 * 图表视图对象
 */
public class ChartViewRequest {
	
	private String title;	//图表名称
	
	private String dataName;
	
	private String noDataMsg;	//错误信息

	private BarViewDef barViewDef;
	
	private PieViewDef pieViewDef;
	
	private LineViewDef lineViewDef;
	
	
	/**
	 * @return the noDataMsg
	 */
	public String getNoDataMsg() {
		return noDataMsg;
	}

	/**
	 * @param noDataMsg the noDataMsg to set
	 */
	public void setNoDataMsg(String noDataMsg) {
		this.noDataMsg = noDataMsg;
	}

	/**
	 * @return the title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * @param title the title to set
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * @return the dataName
	 */
	public String getDataName() {
		return dataName;
	}

	/**
	 * @param dataName the dataName to set
	 */
	public void setDataName(String dataName) {
		this.dataName = dataName;
	}

	/**
	 * @return the barViewDef
	 */
	public BarViewDef getBarViewDef() {
		return barViewDef;
	}

	/**
	 * @param barViewDef the barViewDef to set
	 */
	public void setBarViewDef(BarViewDef barViewDef) {
		this.barViewDef = barViewDef;
	}
	
	/**
	 * @return the lineViewDef
	 */
	public LineViewDef getLineViewDef() {
		return lineViewDef;
	}

	/**
	 * @param lineViewDef the lineViewDef to set
	 */
	public void setLineViewDef(LineViewDef lineViewDef) {
		this.lineViewDef = lineViewDef;
	}

	/**
	 * @return the pieViewDef
	 */
	public PieViewDef getPieViewDef() {
		return pieViewDef;
	}

	/**
	 * @param pieViewDef the pieViewDef to set
	 */
	public void setPieViewDef(PieViewDef pieViewDef) {
		this.pieViewDef = pieViewDef;
	}
	
	/**
	 * @author asieg
	 *
	 */
	static class PieViewData {
		
		private Double value;
		
		private String name;
		
		private String color;

		/**
		 * @return the value
		 */
		public Double getValue() {
			return value;
		}

		/**
		 * @param value the value to set
		 */
		public void setValue(Double value) {
			this.value = value;
		}

		/**
		 * @return the name
		 */
		public String getName() {
			return name;
		}

		/**
		 * @param name the name to set
		 */
		public void setName(String name) {
			this.name = name;
		}

		/**
		 * @return the color
		 */
		public String getColor() {
			return color;
		}

		/**
		 * @param color the color to set
		 */
		public void setColor(String color) {
			this.color = color;
		}
		
	}

	/**
	 * @author asieg
	 *
	 */
	static class BarViewData {
		
		private Double val;
		
		private String ind;
		
		private String dtl;

		/**
		 * @return the val
		 */
		public Double getVal() {
			return val;
		}

		/**
		 * @param val the val to set
		 */
		public void setVal(Double val) {
			if (val < 0) {
				this.val = 0d;
			} else {
				this.val = val;
			}
		}

		/**
		 * @return the ind
		 */
		public String getInd() {
			return ind;
		}

		/**
		 * @param ind the ind to set
		 */
		public void setInd(String ind) {
			this.ind = ind;
		}

		/**
		 * @return the dtl
		 */
		public String getDtl() {
			return dtl;
		}

		/**
		 * @param dtl the dtl to set
		 */
		public void setDtl(String dtl) {
			this.dtl = dtl;
		}
	}
	
	/**
	 * @author asieg
	 *
	 */
	static class BarViewDef {
		
		private Double upper = 0.4;
		
		private Double lower = 0.1;

		private String dataName;
		
		private Integer largeThreshold = 1000;

		private List<BarViewData> datum;
		
		private List<BarViewData> snatDatum;
		
		/**
		 * @return the largeThreshold
		 */
		public Integer getLargeThreshold() {
			return largeThreshold;
		}

		/**
		 * @param largeThreshold the largeThreshold to set
		 */
		public void setLargeThreshold(Integer largeThreshold) {
			this.largeThreshold = largeThreshold;
		}

		
		/**
		 * @return the snatDatum
		 */
		public List<BarViewData> getSnatDatum() {
			if (snatDatum == null) {
				snatDatum = new ArrayList<>();
			}
			return snatDatum;
		}

		/**
		 * @param snatDatum the snatDatum to set
		 */
		public void setSnatDatum(List<BarViewData> snatDatum) {
			this.snatDatum = snatDatum;
		}

		/**
		 * @return the datum
		 */
		public List<BarViewData> getDatum() {
			if (datum == null) {
				datum = new ArrayList<>();
			}
			return datum;
		}
		
		/**
		 * @param datum the datum to set
		 */
		public void setDatum(List<BarViewData> datum) {
			this.datum = datum;
		}

		/**
		 * @return the upper
		 */
		public Double getUpper() {
			return upper;
		}

		/**
		 * @param upper the upper to set
		 */
		public void setUpper(Double upper) {
			this.upper = upper;
		}

		/**
		 * @return the lower
		 */
		public Double getLower() {
			return lower;
		}

		/**
		 * @param lower the lower to set
		 */
		public void setLower(Double lower) {
			this.lower = lower;
		}

		/**
		 * @return the dataName
		 */
		public String getDataName() {
			return dataName;
		}

		/**
		 * @param dataName the dataName to set
		 */
		public void setDataName(String dataName) {
			this.dataName = dataName;
		}
		
	}
	
	/**
	 * @author asieg
	 *
	 */
	static class LineViewData {
		
		private String name;
		
		private List<Double> data;
		
		private Set<Double> tps;
		
		/**
		 * @return the tps
		 */
		public Set<Double> getTps() {
			if (tps == null) {
				tps = new TreeSet<>();
			}
			return tps;
		}

		/**
		 * @param tps the tps to set
		 */
		public void setTps(Set<Double> tps) {
			this.tps = tps;
		}

		/**
		 * @return the name
		 */
		public String getName() {
			return name;
		}

		/**
		 * @param name the name to set
		 */
		public void setName(String name) {
			this.name = name;
		}

		/**
		 * @return the data
		 */
		public List<Double> getData() {
			if (data == null) {
				data = new ArrayList<>();
			}
			return data;
		}

		/**
		 * @param data the data to set
		 */
		public void setData(List<Double> data) {
			this.data = data;
		}
		
	}
	
	/**
	 * @author asieg
	 *
	 */
	static class LineViewDef {
		
		private String dataName;	//数据series名称
		
		private List<Double> times;
		
		private List<LineViewData> datum;

		/**
		 * @return the dataName
		 */
		public String getDataName() {
			return dataName;
		}

		/**
		 * @param dataName the dataName to set
		 */
		public void setDataName(String dataName) {
			this.dataName = dataName;
		}

		/**
		 * @return the times
		 */
		public List<Double> getTimes() {
			if (this.times == null) {
				this.times = new ArrayList<>();
			}
			return times;
		}

		/**
		 * @param times the times to set
		 */
		public void setTimes(List<Double> times) {
			this.times = times;
		}

		/**
		 * @param lvd
		 */
		public void addData(LineViewData lvd) {
			this.getDatum().add(lvd);
			if (this.getTimes() == null) {
				this.setTimes(new ArrayList<>(lvd.getTps()));
			} else {
				Set<Double> times = new TreeSet<>();
				for(LineViewData l : this.getDatum()) {
					if (!l.getTps().isEmpty()) {
						times.addAll(l.getTps());
					}
				}
				this.setTimes(new ArrayList<>(times));
			}
		}
		
		/**
		 * @return the datum
		 */
		public List<LineViewData> getDatum() {
			if (datum == null) {
				datum = new ArrayList<>();
			}
			return datum;
		}

		/**
		 * @param datum the datum to set
		 */
		public void setDatum(List<LineViewData> datum) {
			this.datum = datum;
		}

	}

	/**
	 * @author asieg
	 *
	 */
	static class PieViewDef {
		
		private String dataName;

		private Integer radius;
		
		private List<PieViewData> datum;
		
		/**
		 * @return the radius
		 */
		public Integer getRadius() {
			return radius;
		}

		/**
		 * @param radius the radius to set
		 */
		public void setRadius(Integer radius) {
			this.radius = radius;
		}

		/**
		 * @return the dataName
		 */
		public String getDataName() {
			return dataName;
		}

		/**
		 * @param dataName the dataName to set
		 */
		public void setDataName(String dataName) {
			this.dataName = dataName;
		}

		/**
		 * @return the datum
		 */
		public List<PieViewData> getDatum() {
			if (datum == null) {
				datum = new ArrayList<>();
			}
			return datum;
		}

		/**
		 * @param datum the datum to set
		 */
		public void setDatum(List<PieViewData> datum) {
			this.datum = datum;
		}
		
	}
	
	public static void main(String[] str) {
		List<LineViewDef> lvds = new ArrayList<>();
		Random r = new Random();
		for (int j=0; j<3; j++) {
			LineViewDef lvd = new LineViewDef();
			lvd.setDataName("Series " + j);
			for (int i=0; i< 100; i++) {
				lvd.getTimes().add(Double.valueOf(r.nextInt(100)));
			}
			lvds.add(lvd);
		}
		System.out.println(new Gson().toJson(lvds));
	}
	
}
