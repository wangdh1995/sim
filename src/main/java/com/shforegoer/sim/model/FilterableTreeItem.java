package com.shforegoer.sim.model;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.control.TreeItem;

import java.util.function.Predicate;

/**
 * @author asieg
 *
 * @param <T>
 */
public class FilterableTreeItem<T> extends TreeItem<T> {

	private FilteredList<TreeItem<T>> filteredList;
	
	private boolean removing;
	
	private ObjectProperty<TreeItemPredicate<T>> predicate = new SimpleObjectProperty<TreeItemPredicate<T>>() {
		@Override
		protected void invalidated() {
			fireChildrenModificationEvent();
		}
	};
	
	/**
	 * @param value
	 */
	public FilterableTreeItem(final T value) {
		this(value, null);
	}
	
	/**
	 * @param value
	 * @param node
	 */
	public FilterableTreeItem(final T value, Node node) {
		super(value, node);
		this.filteredList = new FilteredList<>(this.getInternalChildren());
		this.filteredList.predicateProperty().bind(Bindings.createObjectBinding(() -> {
			return child -> {
				// Set the predicate of child items to force filtering
				if (child instanceof FilterableTreeItem) {
					FilterableTreeItem<T> filterableChild = (FilterableTreeItem<T>) child;
					filterableChild.setPredicate(this.predicate.get());
				}
				// If there is no predicate or there are children, keep this tree item
				if (this.predicate.get() == null || child.getChildren().size() > 0) {
					return true;
				}
				// Otherwise ask the TreeItemPredicate
				return isMatch(child, this.predicate.get());
			};
		}, this.predicate));
	}
	
	/**
	 * @param child
	 * @param predicate
	 * @return
	 */
	private boolean isMatch(TreeItem<T> child, TreeItemPredicate<T> predicate) {
		boolean result = this.predicate.get().test(this, child.getValue());
		if (!result && child.getParent() != null) {
			return isMatch(child.getParent(), predicate);
		}
		return result;
	}
	
	/**
	 * @param treeItemPredicate
	 */
	private void setPredicate(final TreeItemPredicate<T> treeItemPredicate) {
		this.predicate.set(treeItemPredicate);
	}
	
	/**
	 * @return
	 */
	public final ObjectProperty<TreeItemPredicate<T>> predicateProperty() {
	    return this.predicate;
	}

	/**
	 * 
	 */
	void fireChildrenModificationEvent() {
		TreeModificationEvent<T> event = new TreeModificationEvent<T>(TreeItem.childrenModificationEvent(), this);
		Event.fireEvent(this, event);
	}
	
	@Override
	public ObservableList<TreeItem<T>> getChildren() {
		if (this.removing) {
			this.filteredList = new FilteredList<>(this.getInternalChildren());
		}
		return this.filteredList;
	}

	
	/**
	 * @return
	 */
	public ObservableList<TreeItem<T>> getInternalChildren() {
		return super.getChildren();
	}
	
	
	/**
	 * @param child
	 */
	public void removeInternalChild(final TreeItem<T> child) { 
		removing = true;
		this.getInternalChildren().remove(child);
		this.fireChildrenModificationEvent();
		removing = false;
	}
	
	/**
	 * @param child
	 */
	public void addInternalChild(final TreeItem<T> child) {
		this.getInternalChildren().add(child);
		this.fireChildrenModificationEvent();
	}
	
	/**
	 * @author asieg
	 *
	 * @param <T>
	 */
	public static interface TreeItemPredicate<T> {

		/**
		 * @param parent
		 * @param value
		 * @return
		 */
		boolean test(TreeItem<T> parent, T value);

		/**
		 * @param predicate
		 * @return
		 */
		static <T> TreeItemPredicate<T> create(Predicate<T> predicate) {
			return (parent, value) -> predicate.test(value);
		}
		
	}

	
}
