package com.shforegoer.sim.utils;

import com.teamdev.jxbrowser.chromium.ContextMenuHandler;
import com.teamdev.jxbrowser.chromium.ContextMenuParams;
import com.teamdev.jxbrowser.chromium.javafx.BrowserView;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import java.awt.*;

/**
 * 内嵌浏览器右键菜单栏
 */
public class BrowserContextMenuHandler implements ContextMenuHandler {

	private final BrowserView pane;

	private ChartBridge bridge;

	public BrowserContextMenuHandler(BrowserView pane, ChartBridge bridge) {
		this.pane = pane;
		this.bridge = bridge;
		init();
	}

	private void init() {
		
	}

	@Override
	public void showContextMenu(ContextMenuParams params) {
		Platform.runLater(new Runnable() {

			@Override
			public void run() {
				ContextMenu contextMenu = bridge.getContextMenu();
				if (contextMenu == null) {
					return;
				}
				if (contextMenu.isShowing()) {
					contextMenu.hide();
				}
				boolean show = false;
				for (MenuItem mi : contextMenu.getItems()) {
					if (mi.isVisible()) {
						show = true;
						break;
					}
				}
				if (show) {
					Point location = params.getLocation();
					Point2D screenLocation = pane.localToScreen(location.x, location.y);
					contextMenu.show(pane, screenLocation.getX(), screenLocation.getY());
				}
			}
		});
	}
}
