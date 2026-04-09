package com.shforegoer.sim.utils;

import com.sun.javafx.application.PlatformImpl;
import com.sun.javafx.scene.control.skin.TableHeaderRow;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

@SuppressWarnings("restriction")
public class BdkeJfxUtils {

	public static SimpleDateFormat DEFAULT_DATE_FORMATTER = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	/**
	 * @param tab
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static TreeTableView getTTV(Tab tab) {
		Node node = tab.getContent();
		if (node instanceof AnchorPane) {
			ObservableList<Node> children = ((AnchorPane) node).getChildren();
			if (!children.isEmpty()) {
				Node first = children.get(0);
				if (first instanceof TreeTableView) {
					return (TreeTableView) first;
				}
			}
		}
		return null;
	}
	
	/**
	 * @param node
	 * @return controller
	 */
	public static Object getController(Node node) {
		Object controller = null;
		while (controller == null && node != null) {
			controller = node.getProperties().get("ctrl");
			node = node.getParent();
		}
		return controller;
	}
	
	/**
	 * @param message
	 * @return
	 */
	public static void showWarningAlert(String message) {
		Alert alert = new Alert(AlertType.WARNING);
		alert.setTitle("Warning Dialog");
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}
	
	/**
	 * @param message
	 */
	public static void showInfoAlert(String message) {
		Alert alert = new Alert(AlertType.INFORMATION);
//		alert.setTitle("Information Dialog");
		alert.setTitle("信息提示");
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	/**
	 * @param message
	 */
	public static void showInfoAlert(Window stage, String message) {
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle("Information Dialog");
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.initOwner(stage);
		alert.showAndWait();
	}
	
	/**
	 * @param message
	 */
	public static Alert showConfirmAlert(String message) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setTitle("Confirmation Dialog");
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
		return alert;
	}
	
	/**
	 * @param message
	 */
	public static boolean showConfirmAlertWithResult(String message) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
//		alert.setTitle("Confirmation Dialog");
		alert.setTitle("确认对话框");
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
		return BdkeJfxUtils.isButtonOkDone(alert.getResult());
	}
	
	/**
	 * @param dialog
	 */
	public static void showDialog(Dialog<?> dialog) {
		if (!dialog.isShowing()) {
			dialog.show();
		}
		Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();
		stage.toFront();
	}
	
	/**
	 * @param title
	 * @param text
	 * @return
	 */
	public static TextInputDialog showTextInputDialog(String title, String text) {
		TextInputDialog dialog = new TextInputDialog();
		dialog.setTitle(title);
		dialog.setHeaderText(null);
		dialog.setContentText(text);
		return dialog;
	}
	
	/**
	 * @param title
	 * @param text
	 * @param defaultValue
	 * @return
	 */
	public static TextInputDialog showTextInputDialog(String title, String text, String defaultValue) {
		TextInputDialog dialog = new TextInputDialog(defaultValue);
		dialog.setTitle(title);
		dialog.setHeaderText(null);
		dialog.setContentText(text);
		return dialog;
	}
	
	/**
	 * @param title
	 * @param text
	 * @return
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static ChoiceDialog showChoiceDialog(String title, String text, Object defaultChoice, Object...choices) {
		ChoiceDialog dialog = new ChoiceDialog(defaultChoice, choices);
		dialog.setTitle(title);
		dialog.setHeaderText(null);
		dialog.setContentText(text);
		return dialog;
	}
	
	/**
	 * @param ap
	 * @param node
	 */
	public static void addToAP(AnchorPane ap, Node node) {
		ap.getChildren().add(node);
		AnchorPane.setRightAnchor(node, 0.0);
		AnchorPane.setLeftAnchor(node, 0.0);
		AnchorPane.setTopAnchor(node, 0.0);
		AnchorPane.setBottomAnchor(node, 0.0);
	}

	/**
	 * @param ap
	 * @param node
	 */
	public static void refillAP(AnchorPane ap, Node node) {
		ap.getChildren().clear();
		addToAP(ap, node);
	}
	
	/**
	 * @param texts
	 */
	public static void copyToClipboard(ObservableList<String> texts) {
		Clipboard clipboard = Clipboard.getSystemClipboard();
		ClipboardContent content = new ClipboardContent();
		StringBuilder sb = new StringBuilder();
		for (String text : texts) {
			sb.append(text).append("\r\n");
		}
		content.putString(sb.toString());
		clipboard.setContent(content);
	}
	
	/**
	 * @param texts
	 */
	public static void copyToClipboard(List<String> texts) {
		Clipboard clipboard = Clipboard.getSystemClipboard();
		ClipboardContent content = new ClipboardContent();
		StringBuilder sb = new StringBuilder();
		for (String text : texts) {
			sb.append(text).append("\r\n");
		}
		content.putString(sb.toString());
		clipboard.setContent(content);
	}
	
	/**
	 * @param parent
	 */
	@SuppressWarnings("rawtypes")
	public static void expandAll(TreeItem parent) {
		if (parent == null) {
			return;
		}
		if (!parent.isExpanded()) {
			parent.setExpanded(true);
		}
		if (!parent.getChildren().isEmpty()) {
			for (Object child : parent.getChildren()) {
				expandAll((TreeItem)child);
			}
		}
	}
	
	/**
	 * @param parent
	 */
	@SuppressWarnings("rawtypes")
	public static void collapseAll(TreeItem parent) {
		if (parent == null) {
			return;
		}
		if (parent.isExpanded()) {
			parent.setExpanded(false);
		}
		if (!parent.getChildren().isEmpty()) {
			for (Object child : parent.getChildren()) {
				collapseAll((TreeItem)child);
			}
		}
	}
	
	/**
	 * @param bt
	 * @return
	 */
	public static boolean isButtonOkDone(final ButtonType bt) {
		return bt.getButtonData().equals(ButtonBar.ButtonData.OK_DONE);
	}
	
	/**
	 * 
	 */
	public static boolean isButtonCancelColse(final ButtonType bt) {
		return bt.getButtonData().equals(ButtonBar.ButtonData.CANCEL_CLOSE);
	}
	
	/**
	 * @param listView
	 * @return ScrollBar of the listView
	 */
	public static ScrollBar getListViewScrollBar(ListView<?> listView) {
	    ScrollBar scrollbar = null;
	    for (Node node : listView.lookupAll(".scroll-bar")) {
	        if (node instanceof ScrollBar) {
	            ScrollBar bar = (ScrollBar) node;
	            if (bar.getOrientation().equals(Orientation.VERTICAL)) {
	                scrollbar = bar;
	            }
	        }
	    }
	    return scrollbar;
	}
	
	/**
	 * @param func
	 * @param start
	 * @return
	 */
	public static TreeItem<?> wrapSearchTree(Function<Object, Boolean> func, TreeItem<?> range, TreeItem<?> start) {
		if (!start.getChildren().isEmpty()) {
			for (TreeItem<?> child : start.getChildren()) {
				TreeItem<?> result = searchTree(func, child);
				if (result != null) {
					return result;
				}
			}
		}
		return wrapSearchTreeFrom(func, range, start.getParent(), start);
	}
	
	/**
	 * @param func
	 * @param start
	 * @return
	 */
	public static TreeItem<?> wrapSearchTree(Function<Object, Boolean> func, TreeItem<?> start) {
		return wrapSearchTree(func, null, start);
	}
	
	/**
	 * @param func
	 * @param parent
	 * @param start
	 * @return
	 */
	protected static TreeItem<?> wrapSearchTreeFrom(Function<Object, Boolean> func, TreeItem<?> range, TreeItem<?> parent,  TreeItem<?> start) {
		if (parent == null) {
			return searchTree(func, start);
		}
		if (range != null && 
				parent == range.getParent()) {
			return searchTree(func, range);
		}
		int index = parent.getChildren().indexOf(start);
		for (int i=index+1; i<parent.getChildren().size(); i++) {
			TreeItem<?> result = searchTree(func, parent.getChildren().get(i));
			if (result != null) {
				return result;
			}
		}
		return parent.getParent() != null ?
				wrapSearchTreeFrom(func, range, parent.getParent(), parent) 
				: searchTree(func, parent);
	}
	
	/**
	 * @param func
	 * @param parent
	 * @param start
	 * @return
	 */
	protected static TreeItem<?> wrapSearchTreeFrom(Function<Object, Boolean> func, TreeItem<?> parent,  TreeItem<?> start) {
		return wrapSearchTreeFrom(func, null, parent.getParent(), parent);
	}
	
	/**
	 * @param func
	 * @param ti
	 * @return
	 */
	public static TreeItem<?> searchTree(Function<Object, Boolean> func, TreeItem<?> ti) {
		if (ti == null) {
			return null;
		}
		TreeItem<?> matched = null;
		Object item = ti.getValue();
		if (ti.getParent() != null) {
			if (func.apply(item)) {
				return ti;
			}
		}
		if (!ti.getChildren().isEmpty()) {
			for (TreeItem<?> child : ti.getChildren()) {
				matched = searchTree(func, child);
				if (matched != null) {
					return matched;
				}
			}
		}
		return null;
	}

	@SuppressWarnings("rawtypes")
	public static int getRow(TreeItem item, TreeView tv) {
		TreeItem root = tv.getRoot();
		if (item == root) {
			if (tv.isShowRoot()) {
				return 0;
			} else {
				return -1;
			}
		}
		return getRow(tv.getRoot(), item, tv.isShowRoot() ? 0 : -1);
	}
	
	@SuppressWarnings("rawtypes")
	public static int getRow(TreeItem parent, TreeItem target, int start) {
		int row = start;
		int size = parent.getChildren().size();
		if (size > 0) {
			int index = 0;
			while (index < size) {
				TreeItem child = (TreeItem)parent.getChildren().get(index++);
				row++;
				if (child == target) {
					return row;
				}
				if (!child.getChildren().isEmpty() && child.isExpanded()) {
					int result = getRow(child, target, row);
					if (result != -1) {
						return result;
					} else {
						row += getChildrenSize(child);
					};
				}
			}
		}
		return -1;
	}
	
	/**
	 * @param parent
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public static int getChildrenSize(TreeItem parent) {
		int size = 0;
		if (!parent.getChildren().isEmpty() && parent.isExpanded()) {
			for (Object child : parent.getChildren()) {
				TreeItem ti = (TreeItem)child;
				size++;
				if (ti.isExpanded() && !ti.getChildren().isEmpty()) {
					size += getChildrenSize(ti);
				}
			}
		}
		return size;
	}
	
	/**
	 * @param tv
	 */
	public static void selectRoot(TreeView<?> tv) {
		if (tv.isShowRoot() && tv.getRoot() != null) {
			tv.getSelectionModel().select(0);
			tv.scrollTo(0);
		}
	}
	
	@SuppressWarnings({ "rawtypes"})
	public static boolean selectTreeItem(TreeItem item, TreeView<?> tv) {
		if (item == null) return false;
		TreeItem p = item.getParent();
		while (p != null) {
			p.setExpanded(true);
			p = p.getParent();
		}
		int row = getRow(item, tv);
		if (row > 0) {
			tv.getSelectionModel().select(row);
			tv.scrollTo(row);
			return true;
		}
		return false;
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static boolean selectTreeTableItem(TreeItem item, TreeTableView<?> treeTable) {
		if (item == null) return false;
		TreeItem p = item.getParent();
		while (p != null) {
			p.setExpanded(true);
			p = p.getParent();
		}
		int row = treeTable.getRow(item);
		if (row > 0) {
			treeTable.getSelectionModel().clearAndSelect(row);
			treeTable.scrollTo(row);
			return true;
		}
		return false;
	}

	/**
	 *
	 */
	public static void endContextMenuRequest(ContextMenu cm) {
		if (cm != null) {
			if (cm.getItems().isEmpty()) {
				cm.getItems().add(new MenuItem());
				cm.hide();
			}
		}
	}

	/**
	 * @param tableView
	 */
	public static void preventTableColumnReorder(final TableView<? extends Object> tableView) {
		TableHeaderRow headerRow = (TableHeaderRow)tableView.lookup("TableHeaderRow");
		//TableHeaderRow is created only after the CSS is applied for TableView, so give it a shot
		if (headerRow == null) {
			tableView.applyCss();
			headerRow = (TableHeaderRow)tableView.lookup("TableHeaderRow");
		}
		if (headerRow != null) {
			TableHeaderRow rowInLamda = headerRow;
			headerRow.reorderingProperty().addListener(new ChangeListener<Boolean>() {
				
				@Override
				public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
					if (newValue) {
						rowInLamda.setReordering(false);
					}
				}
			
			});
		}
	}
	
	/**
	 * @param tp
	 */
	public static void enableTitledPane(TitledPane tp) {
		tp.setDisable(false);
		tp.setExpanded(true);
	}
	
	/**
	 * @param tp
	 */
	public static void disableTitledPane(TitledPane tp) {
		tp.setDisable(true);
		tp.setExpanded(false);
	}
	
	 /**
	 * @param ownerStage
	 * @param toastMsg
	 * @param toastDelay
	 * @param fadeInDelay
	 * @param fadeOutDelay
	 */
	public static void makeText(Stage ownerStage, String toastMsg, int toastDelay, int fadeInDelay, int fadeOutDelay)
	    {
	        Stage toastStage=new Stage();
	        toastStage.initOwner(ownerStage);
	        toastStage.setResizable(false);
	        toastStage.initStyle(StageStyle.TRANSPARENT);

	        Text text = new Text(toastMsg);
	        text.setFont(Font.font(20));
	        //FontFactory.COURIER
//	        text.setFont(Font.font("Verdana", 20));
	        text.setFill(Color.BLACK);

	        StackPane root = new StackPane(text);
	        root.setStyle("-fx-background-radius: 10; -fx-background-color: rgba(0, 0, 0, 0.2); -fx-padding: 10px;");
	        root.setOpacity(0);

	        Scene scene = new Scene(root);
	        scene.setFill(Color.TRANSPARENT);
	        toastStage.setScene(scene);
	        toastStage.show();

	        Timeline fadeInTimeline = new Timeline();
	        KeyFrame fadeInKey1 = new KeyFrame(Duration.millis(fadeInDelay), new KeyValue (toastStage.getScene().getRoot().opacityProperty(), 1)); 
	        fadeInTimeline.getKeyFrames().add(fadeInKey1);   
	        fadeInTimeline.setOnFinished((ae) -> 
	        {
	            new Thread(() -> {
	                try
	                {
	                    Thread.sleep(toastDelay);
	                }
	                catch (InterruptedException e)
	                {
	                    e.printStackTrace();
	                }
	                   Timeline fadeOutTimeline = new Timeline();
	                    KeyFrame fadeOutKey1 = new KeyFrame(Duration.millis(fadeOutDelay), new KeyValue (toastStage.getScene().getRoot().opacityProperty(), 0)); 
	                    fadeOutTimeline.getKeyFrames().add(fadeOutKey1);   
	                    fadeOutTimeline.setOnFinished((aeb) -> toastStage.close()); 
	                    fadeOutTimeline.play();
	            }).start();
	        }); 
	        fadeInTimeline.play();
	    }
	
	/**
	 * @param tabName
	 * @param content
	 * @param closable
	 * @return
	 */
	public static Tab buildNewTab(String tabName, Node content, boolean closable) {
		Tab tab = new Tab(tabName);
		AnchorPane ap = new AnchorPane();
		ap.getChildren().add(content);
		AnchorPane.setBottomAnchor(content, 0d);
		AnchorPane.setLeftAnchor(content, 0d);
		AnchorPane.setRightAnchor(content, 0d);
		AnchorPane.setTopAnchor(content, 0d);
		tab.setContent(ap);
		tab.setClosable(closable);
		return tab;
	}
	
	/**
	 * @param tabName
	 * @param content
	 * @return
	 */
	public static Tab buildNewTab(String tabName, Node content) {
		return buildNewTab(tabName, content, true);
	}

	/**
	 * @return
	 */
	public static String getTimeStamp() {
		Date date = new Date();
		String timeStamp = DEFAULT_DATE_FORMATTER.format(date);
		return timeStamp;
	}

	/**
	 * @param message
	 * @param owner
	 * @param width
	 * @param height
	 * @return Alert
	 */
	private static Alert getWorkerAlert(StringProperty message, Window owner, int width, int height) {
		Alert alert = new Alert(AlertType.NONE);
		alert.setTitle("");
		alert.setHeaderText(null);
		alert.setContentText(message.get());
		message.addListener((ob, o, n) -> {
			alert.setContentText(n);
		});
//		decorate(alert, owner);
		alert.getDialogPane().setMinWidth(width);
		alert.getDialogPane().setMinHeight(height);
		alert.getButtonTypes().add(ButtonType.CANCEL);
		return alert;
	}

	/**
	 * @param callback
	 * @return service instance
	 */
	public static <R> Service<R> getService(Alert alert, Supplier<R> callback, boolean showDone) {
		return new Service<R>() {
			@Override
			protected Task<R> createTask() {
				return new Task<R>(){
					@Override
					protected R call() throws Exception {
						R r = callback.get();
						PlatformImpl.runAndWait(() -> {
							if (!this.isCancelled() && showDone) {
								showInfoAlert("Task done.");
							}
						});
						return r;
					}
				};
			}
		};
	}

	/**
	 * @param <R>
	 * @param message
	 * @param callback
	 * @param stateConsumer
	 * @param window
	 * @param showDone
	 * @param width
	 * @param height
	 * @return Service
	 */
	public static <R> Service<R> showWorkerAlert(StringProperty message, Supplier<R> callback,
												 BiConsumer<Worker.State, R> stateConsumer, Window window, boolean showDone, int width, int height) {
		Alert alert = getWorkerAlert(message, window, width, height);
		Service<R> service = getService(alert, callback, showDone);
		service.stateProperty().addListener((ob, o, n) -> {
			if (stateConsumer != null) {
				stateConsumer.accept(n, service.getValue());
			}
			if (n == Worker.State.SUCCEEDED || n == Worker.State.FAILED || n == Worker.State.CANCELLED) {
				alert.close();
			}
		});
		alert.setOnCloseRequest(evt -> {
			if (service.isRunning()) {
				service.cancel();
			}
		});
		alert.show();
		service.start();
		return service;
	}

	/**
	 * @param message
	 * @param callback
	 * @param stateConsumer
	 * @return Service
	 */
	public static <R> Service<R> showWorkerAlert(StringProperty message, Supplier<R> callback,
												 BiConsumer<Worker.State, R> stateConsumer) {
		return showWorkerAlert(message, callback, stateConsumer, null, false, 300, 100);
	}

}
