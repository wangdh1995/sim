package com.shforegoer.sim.utils;

import com.shforegoer.sim.controller.executor.ExeDataMatrixViewCtrl;
import com.teamdev.jxbrowser.chromium.Browser;
import javafx.application.Platform;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import java.util.function.Function;

/**
 * 图表适配器
 */
public class ChartBridge {
	
	private MenuItem viewData = new MenuItem("查看数据");
	
	private MenuItem hideData = new MenuItem("隐藏数据");
	
	private CheckMenuItem hidePieView = new CheckMenuItem("隐藏概况分析");
	
	private MenuItem refresh = new MenuItem("重置图表");
	
	private CheckMenuItem showSnat = new CheckMenuItem("显示SNAT结果");

	private ExeDataMatrixViewCtrl edmVC;

	private ContextMenu contextMenu;
	
	private Browser browser;
	
	private Runnable hideContextMenu = new Runnable() {
		@Override
		public void run() {
			if (edmVC == null) {
				return;
			}
			if (contextMenu != null && contextMenu.isShowing()) {
				contextMenu.hide();
			}
		}
	}; 
	
	/**
	 * @return
	 */
	public boolean isHidePieView() {
		return this.hidePieView.isSelected();
	}
	
	/**
	 * @param saDG
	 */
	public ChartBridge(ExeDataMatrixViewCtrl saDG, Browser browser) {
		this.edmVC = saDG;
		this.refresh.setOnAction(evt -> {
			this.edmVC.refreshChart();
		});
		this.hidePieView.selectedProperty().addListener((ob, o, n) -> {
			this.edmVC.executeJSMethodJson("hidePieView", n.toString());
		});
//		this.showSnat.selectedProperty().addListener((ob, o, n) -> {
//			this.saDG.excuteJSMethodJson("showSnatData", n.toString());
//		});
		this.viewData.setOnAction(evt -> {
			this.edmVC.executeJSMethodJson("viewData");
		});
		this.hideData.setOnAction(evt -> {
			this.edmVC.executeJSMethodJson("hideDataView");
		});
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
	 * 
	 */
	public void loaded() {
//		System.out.println("Page loaded");
		if (this.onloadCallback != null) {
			this.onloadCallback.apply(null);
			this.onloadCallback = null;
		}
	}
	
	/**
	 * 隐藏右键菜单
	 */
	public void hideContextMenu() {
		Platform.runLater(this.hideContextMenu);
	}

	/**
	 * @param params
	 */
	@SuppressWarnings("unchecked")
	public void handleClick(String params) {
		if (this.edmVC != null) {
			Integer index = Integer.valueOf(params.split(":")[0]);
			Platform.runLater(() -> {
				this.edmVC.focusTableRow(index - 1);
			});
		}
	}

	/**
	 * 创建右键菜单
	 */
	public ContextMenu getContextMenu() {
		if (this.contextMenu == null) {
			this.contextMenu = new ContextMenu();
		}
		this.contextMenu.getItems().clear();
		if (this.edmVC != null) {
			boolean hasLineView  = this.edmVC.executeJSMethodJson("hasLineView").getNumberValue() > 0;
			if(hasLineView) {
				boolean isDataViewHidden = this.edmVC.executeJSMethodJson("isDataViewHidden").getBooleanValue();
				if (isDataViewHidden) {
					this.contextMenu.getItems().add(this.viewData);
				} else {
					this.contextMenu.getItems().add(this.hideData);
				}
			}
//			if (!hasLineView) {
//				this.contextMenu.getItems().add(this.hidePieView);
//			}
			this.contextMenu.getItems().add(this.refresh);
			return this.contextMenu;
		}
		return null;
	}
}
