package com.shforegoer.sim.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * IP地址配置管理
 */
public class IpAddressUtils {

	/**
	 * key为设备名称，value为驻留App的IP地址
	 */
	public Map<String, List<String>> nicConfigs;
	public Map<String, List<String>> rdmaConfigs;
	/**
	 * 已使用的IP段设备号
	 */
	public int[] ipArray;

	public IpAddressUtils() {
		nicConfigs = new HashMap<>();
		rdmaConfigs = new HashMap<>();
		ipArray = new int[255];
	}

	public void addNicIp(String hwName, String ip) {
		addIp(nicConfigs, hwName, ip);
	}

	public void addRdmaIp(String hwName, String ip) {
		addIp(rdmaConfigs, hwName, ip);
	}

	private void addIp(Map<String, List<String>> config, String hwName, String ip) {
		List<String> list = config.get(hwName);
		if (null == list) {
			list = new ArrayList<>();
			config.put(hwName, list);
		}
		list.add(ip);
		fillIpArray(ip);
	}

	private void fillIpArray(String ip) {
		String deviceNo = ip.substring(ip.lastIndexOf(".") + 1);
		Integer index = Integer.valueOf(deviceNo);
		ipArray[index] = 1;
	}

	/**
	 * 判断指定设备是否驻留应用
	 * 0-无
	 * 1-只有NIC
	 * 2-只有RDMA
	 * 3-NIC和RDMA
	 * @param hwName
	 * @return
	 */
	public int hasAppOnHw(String hwName) {
		if (nicConfigs.containsKey(hwName)) {
			if (rdmaConfigs.containsKey(hwName)) {
				return 3;
			}
			return 1;
		}
		else if (rdmaConfigs.containsKey(hwName)) {
			return 2;
		}
		return 0;
	}

	/**
	 * 获取指定设备的NIC IP
	 * @param hwName
	 * @return
	 */
	public String getOneNicIpByHwName(String hwName) {
		List<String> list = nicConfigs.get(hwName);
		if (null == list) {
			return "";
		}
		return list.get(0);
	}

	/**
	 * 获取指定设备的RDMA IP
	 * @param hwName
	 * @return
	 */
	public String getOneRdmaIpByHwName(String hwName) {
		List<String> list = rdmaConfigs.get(hwName);
		if (null == list) {
			return "";
		}
		return list.get(0);
	}

	/**
	 * 获取指定设备的任意一个IP
	 * @param hwName
	 * @return
	 */
	public String getOneIpByHwName(String hwName) {
		String ip = getOneNicIpByHwName(hwName);
		if (StringUtils.isEmpty(ip)) {
			ip = getOneRdmaIpByHwName(hwName);
		}
		return ip;
	}

	/**
	 * 获取下一个可用的IP，网段与给定的设备所在的网段一致，若设备无IP，则随机
	 * @param hwName
	 * @return
	 */
	public String getFreeIpByHwName(String hwName) {
		int freeNo = 0;
		for (int i = 1; i < 255; i++) {
			if (0 == ipArray[i]) {
				freeNo = i;
				ipArray[i] = 1;
				break;
			}
		}
		List<String> list = nicConfigs.get(hwName);
		if (null == list) {
			list = rdmaConfigs.get(hwName);
		}
		if (null == list) {
			Set<Map.Entry<String, List<String>>> set = nicConfigs.entrySet();
			if (set.isEmpty()) {
				set = rdmaConfigs.entrySet();
			}
			if (set.isEmpty()) {
				return "";
			}
			list = set.iterator().next().getValue();
		}
		String ipNet = list.get(0).substring(0, list.get(0).lastIndexOf("."));
		return ipNet + "." + freeNo;
	}
	
	public static void main(String[] str) {
		IpAddressUtils util = new IpAddressUtils();
		util.addNicIp("ES0", "10.33.1.11");
		util.addNicIp("ES0", "10.33.1.10");
		util.addNicIp("ES1", "10.33.2.12");
		String ip = util.getFreeIpByHwName("ES0");
		System.out.println("Free IP: " + ip);
		ip = util.getFreeIpByHwName("ES0");
		System.out.println("Free IP: " + ip);
		ip = util.getFreeIpByHwName("ES1");
		System.out.println("Free IP: " + ip);
		ip = util.getFreeIpByHwName("ES2");
		System.out.println("Free IP: " + ip);
//		ConfigUtils.clearConfig();
//		ConfigUtils.save();
//		ConfigUtils.setConfigValue("version", "1.0.0");
//		ConfigUtils.save();
//		for (String key : ConfigUtils.getAllConfigKeys()) {
//			System.out.println(key);
//		}
	}
	
}
