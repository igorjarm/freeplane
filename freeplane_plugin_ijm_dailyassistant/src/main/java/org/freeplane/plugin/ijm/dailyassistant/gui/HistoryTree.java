package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPopupMenu;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.plaf.basic.BasicTreeUI;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import org.freeplane.plugin.ijm.dailyassistant.model.Records;
import org.freeplane.plugin.ijm.dailyassistant.model.ViewState;
import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.BoardView;
import org.freeplane.plugin.ijm.dailyassistant.view.HistoryView;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemView;

class HistoryTree extends JTree {
	private static final long serialVersionUID = 1L;
	private static final int RIGHT_MARGIN = 6;

	private transient ViewState viewState;
	private boolean restoring;

	HistoryTree(Consumer<ItemRef> onSelect, PanelListener listener) {
		super(new DefaultTreeModel(new DefaultMutableTreeNode()));
		setRootVisible(false);
		setShowsRootHandles(true);
		setRowHeight(0);
		setCellRenderer(new Renderer());
		ToolTipManager.sharedInstance().registerComponent(this);
		installSelection(onSelect, listener);
		addTreeExpansionListener(new TreeExpansionListener() {
			@Override
			public void treeExpanded(TreeExpansionEvent event) {
				remember(event.getPath(), true);
			}

			@Override
			public void treeCollapsed(TreeExpansionEvent event) {
				remember(event.getPath(), false);
			}
		});
	}

	private void installSelection(Consumer<ItemRef> onSelect, PanelListener listener) {
		getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
		addTreeSelectionListener(event -> {
			if (event.isAddedPath())
				onSelect.accept(refOf(event.getPath()).orElse(null));
		});
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				showMenu(e);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				showMenu(e);
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				TreePath path = getPathForLocation(e.getX(), e.getY());
				if (path != null && e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e))
					refOf(path).ifPresent(listener::goTo);
			}

			private void showMenu(MouseEvent e) {
				TreePath path = getPathForLocation(e.getX(), e.getY());
				if (path == null || !e.isPopupTrigger())
					return;
				setSelectionPath(path);
				Object shown = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
				if (shown instanceof LocalDate) {
					JPopupMenu menu = listener.menuForHistoryDate((LocalDate) shown);
					if (menu.getComponentCount() > 0)
						menu.show(HistoryTree.this, e.getX(), e.getY());
					return;
				}
				LocalDate date = dateOf(path);
				refOf(path).ifPresent(ref -> {
					JPopupMenu menu = listener.menuForHistoryRecord(ref, date);
					if (menu.getComponentCount() > 0)
						menu.show(HistoryTree.this, e.getX(), e.getY());
				});
			}
		});
	}

	private static LocalDate dateOf(TreePath path) {
		for (Object component : path.getPath()) {
			Object shown = ((DefaultMutableTreeNode) component).getUserObject();
			if (shown instanceof LocalDate)
				return (LocalDate) shown;
		}
		return null;
	}

	private Optional<ItemRef> refOf(TreePath path) {
		DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
		if (!(node.getUserObject() instanceof ItemView))
			return Optional.empty();
		ItemView item = (ItemView) node.getUserObject();
		return Optional.of(ItemRef.record(Area.HISTORY, item.nodeId(), getRowForPath(path)));
	}

	void show(Records records, ViewState shownViewState) {
		viewState = shownViewState;
		DefaultMutableTreeNode root = new DefaultMutableTreeNode();
		for (Map.Entry<Year, Map<YearMonth, List<LocalDate>>> year : HistoryView.of(records).entrySet()) {
			DefaultMutableTreeNode yearNode = new DefaultMutableTreeNode(year.getKey());
			root.add(yearNode);
			for (Map.Entry<YearMonth, List<LocalDate>> month : year.getValue().entrySet()) {
				DefaultMutableTreeNode monthNode = new DefaultMutableTreeNode(month.getKey());
				yearNode.add(monthNode);
				for (LocalDate date : month.getValue()) {
					DefaultMutableTreeNode dateNode = new DefaultMutableTreeNode(date);
					monthNode.add(dateNode);
					records.historyOf(date)
							.forEach(record -> dateNode.add(new DefaultMutableTreeNode(BoardView.of(record, date, java.time.ZoneId.systemDefault()), false)));
				}
			}
		}
		restoring = true;
		try {
			setModel(new DefaultTreeModel(root));
			restoreExpansion(new TreePath(root));
		}
		finally {
			restoring = false;
		}
	}

	void reveal(LocalDate date) {
		DefaultMutableTreeNode root = (DefaultMutableTreeNode) getModel().getRoot();
		java.util.Enumeration<?> nodes = root.depthFirstEnumeration();
		while (nodes.hasMoreElements()) {
			DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodes.nextElement();
			if (date.equals(node.getUserObject())) {
				TreePath path = new TreePath(node.getPath());
				setSelectionPath(path);
				scrollPathToVisible(path);
				return;
			}
		}
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	private void restoreExpansion(TreePath path) {
		DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
		for (int i = 0; i < node.getChildCount(); i++) {
			DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(i);
			if (child.getUserObject() instanceof ItemView)
				continue;
			TreePath childPath = path.pathByAddingChild(child);
			restoreExpansion(childPath);
			if (expandedSet(child.getUserObject()).contains(child.getUserObject()))
				expandPath(childPath);
			else
				collapsePath(childPath);
		}
	}

	@SuppressWarnings("unchecked")
	private Set<Object> expandedSet(Object period) {
		Set<?> set = period instanceof Year ? viewState.expandedYears()
				: period instanceof YearMonth ? viewState.expandedMonths() : viewState.expandedDates();
		return (Set<Object>) set;
	}

	private void remember(TreePath path, boolean expanded) {
		if (restoring || viewState == null)
			return;
		Object period = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
		if (expanded)
			expandedSet(period).add(period);
		else
			expandedSet(period).remove(period);
	}

	private final class Renderer implements TreeCellRenderer {
		private final DefaultTreeCellRenderer periods = new DefaultTreeCellRenderer();
		private final RecordRow record = new RecordRow();

		@Override
		public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded,
				boolean leaf, int row, boolean hasFocus) {
			DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
			if (node.getUserObject() instanceof ItemView) {
				record.show((ItemView) node.getUserObject(), false);
				record.level = node.getLevel();
				record.setSelected(selected);
				return record;
			}
			JLabel label = (JLabel) periods.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row,
					hasFocus);
			label.setIcon(null);
			return label;
		}
	}

	private final class RecordRow extends ItemRow {
		private static final long serialVersionUID = 1L;

		private int level;

		@Override
		int paintedWidth() {
			BasicTreeUI ui = (BasicTreeUI) HistoryTree.this.getUI();
			int indent = level * (ui.getLeftChildIndent() + ui.getRightChildIndent());
			int visible = HistoryTree.this.getWidth() - indent - RIGHT_MARGIN;
			return Math.min(getWidth(), Math.max(0, visible));
		}
	}
}
