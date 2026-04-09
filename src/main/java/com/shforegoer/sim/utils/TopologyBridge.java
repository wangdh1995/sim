package com.shforegoer.sim.utils;

import com.shforegoer.sim.controller.TopologyCtrl;
import com.teamdev.jxbrowser.chromium.Browser;

import java.util.function.Function;

/**
 * 拓扑展示适配器
 */
public class TopologyBridge {

	private TopologyCtrl topoCtrl;

	private Browser browser;

	/**
	 * @param saDG
	 */
	public TopologyBridge(TopologyCtrl saDG, Browser browser) {
		this.topoCtrl = saDG;
		this.browser = browser;
	}
	
	private Function<String, Void> onloadCallback;

	/**
	 *
	 * @param url
	 * @param onloadCallback
	 */
	public void loadURL(String url, Function<String, Void> onloadCallback) {
		this.browser.loadURL(url);
		this.onloadCallback = onloadCallback;
	}

	/**
	 * HTML页面回调方法
	 */
	public void loaded() {
		if (this.onloadCallback != null) {
			this.onloadCallback.apply(null);
			this.onloadCallback = null;
		}
	}
}
