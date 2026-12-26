package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.SwingUtilities;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.util.TextUtils;
import org.freeplane.plugin.ijm.dailyassistant.action.Alerts;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.Section;
import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.BoardView;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;
import org.freeplane.plugin.ijm.dailyassistant.view.PaneHeights;
import org.freeplane.plugin.ijm.dailyassistant.view.Selection;

public class AssistantPanel extends JPanel {
	public enum EmptyState {
		NO_MAP, NO_BOARD, UNREADABLE_BOARD
	}

	private static final long serialVersionUID = 1L;
	private static final String PANE_HEIGHTS = "ijm_dailyassistant.pane_heights";
	private static final String BOARD_CARD = "board";
	private static final String EMPTY_CARD = "empty";

	private final CardLayout cards = new CardLayout();
	private final JLabel explanation = new JLabel();
	private final JButton addBoard = new JButton(text("add_board"));
	private final transient PanelListener listener;
	private final transient RowRegistry rows;
	private final AssistantToolBar toolBar;
	private final HistoryTree history;
	private final RowPanel urgent = new RowPanel();
	private final RowPanel recurring = new RowPanel();
	private final RowPanel bookmarks = new RowPanel();
	private final ItemSection execution;
	private final ItemSection pending;
	private final ItemSection backlog;
	private final SubPane historyPane;
	private final SubPane bookmarksPane;
	private final SubPane urgentPane;
	private final SubPane recurringPane;
	private final SubPane workPane;
	private transient ItemRef selected;
	private final transient AlertFlasher flasher;
	private transient Board shownBoard;
	private transient List<Object> shownHistory;

	public AssistantPanel(PanelListener listener) {
		this.listener = listener;
		rows = new RowRegistry(listener, this::select);
		toolBar = new AssistantToolBar(listener::use);
		history = new HistoryTree(this::select, listener);
		execution = section("execution", Area.EXECUTION, Section.EXECUTION);
		pending = section("pending", Area.PENDING, Section.PENDING);
		backlog = section("backlog", Area.BACKLOG, Section.BACKLOG);
		historyPane = new SubPane(text("history"), history, c -> remember(Section.HISTORY, c));
		WidthTrackingPanel bookmarkRows = new WidthTrackingPanel();
		bookmarks.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
		bookmarkRows.add(bookmarks);
		bookmarksPane = new SubPane(text("bookmarks"), bookmarkRows, c -> remember(Section.BOOKMARKS, c));
		DropArea.install(bookmarksPane, bookmarks, Area.BOOKMARKS, listener, bookmarks::showInsertionAt);
		WidthTrackingPanel urgentRows = new WidthTrackingPanel();
		urgent.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
		urgentRows.add(urgent);
		urgentPane = new SubPane(text("urgent"), urgentRows, c -> remember(Section.URGENT, c));
		DropArea.install(urgentPane, urgent, Area.URGENT, listener, urgent::showInsertionAt);
		WidthTrackingPanel recurringRows = new WidthTrackingPanel();
		recurring.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
		recurringRows.add(recurring);
		recurringPane = new SubPane(text("recurring"), recurringRows, c -> remember(Section.RECURRING, c));
		DropArea.install(recurringPane, recurring, Area.RECURRING, listener, recurring::showInsertionAt);
		setLayout(cards);
		WidthTrackingPanel work = new WidthTrackingPanel();
		work.add(execution);
		work.add(pending);
		work.add(backlog);
		workPane = new SubPane(text("work"), work, c -> remember(Section.WORK, c));
		flasher = new AlertFlasher(this, urgentPane, workPane);
		addBoard.addActionListener(event -> listener.addBoard());
		add(boardCard(), BOARD_CARD);
		add(emptyCard(), EMPTY_CARD);
		showEmpty(EmptyState.NO_MAP, false);
	}

	public Optional<ItemRef> selectedItem() {
		return isShowing() ? Optional.ofNullable(selected) : Optional.empty();
	}

	public void clearSelection() {
		if (selected != null) {
			history.clearSelection();
			select(null);
		}
	}

	public void showTools(Set<ToolButton> enabled, boolean paused) {
		toolBar.show(enabled, paused);
	}

	public void reveal(ItemRef item) {
		if (shownBoard == null)
			return;
		Set<Section> collapsed = shownBoard.viewState().collapsedSections();
		if (item.area() == Area.BOOKMARKS)
			collapsed.remove(Section.BOOKMARKS);
		else if (item.area() == Area.URGENT)
			collapsed.remove(Section.URGENT);
		else if (item.area() == Area.RECURRING)
			collapsed.remove(Section.RECURRING);
		else {
			collapsed.remove(Section.WORK);
			collapsed.remove(Section.valueOf(item.area().name()));
		}
		applyCollapsedSections(collapsed);
		revalidate();
		select(item);
		SwingUtilities.invokeLater(() -> {
			validate();
			rows.find(item)
					.ifPresent(row -> row.scrollRectToVisible(new Rectangle(0, 0, row.getWidth(), row.getHeight())));
		});
	}

	public void revealHistoryDate(java.time.LocalDate date) {
		SwingUtilities.invokeLater(() -> history.reveal(date));
	}

	private void select(ItemRef item) {
		selected = item;
		rows.highlight(item);
		if (item != null && item.area() != Area.HISTORY)
			history.clearSelection();
		listener.selectionChanged();
	}

	private ItemSection section(String name, Area area, Section section) {
		return new ItemSection(text(name), area, rows, listener, c -> remember(section, c));
	}

	public void showEmpty(EmptyState state, boolean canAddBoard) {
		if (flasher != null)
			flasher.show(Collections.emptySet());
		selected = null;
		shownBoard = null;
		shownHistory = null;
		explanation.setText("<html><div style='text-align:center;width:180px'>"
				+ text("empty." + state.name().toLowerCase(Locale.ROOT)) + "</div></html>");
		addBoard.setVisible(state == EmptyState.NO_BOARD);
		addBoard.setEnabled(canAddBoard);
		cards.show(this, EMPTY_CARD);
	}

	public void showBoard(Board board, BoardView view) {
		boolean opened = board != shownBoard;
		shownBoard = board;
		applyCollapsedSections(board.viewState().collapsedSections());
		if (opened)
			selected = null;
		rows.clear();
		bookmarks.removeAll();
		view.bookmarks().forEach(item -> bookmarks.add(rows.row(ItemRef.live(Area.BOOKMARKS, item.nodeId()), item)));
		bookmarks.revalidate();
		urgent.removeAll();
		view.urgent().forEach(item -> urgent.add(rows.row(ItemRef.live(Area.URGENT, item.nodeId()), item)));
		urgent.revalidate();
		recurring.removeAll();
		view.recurring().forEach(item -> recurring.add(rows.row(ItemRef.live(Area.RECURRING, item.nodeId()), item)));
		recurring.revalidate();
		execution.show(view.topList(), view.bottomList(), opened);
		pending.show(view.pending());
		backlog.show(view.backlog());
		workPane.showDetail(view.activeTitle().orElse(null));
		if (selected != null && selected.area() != Area.HISTORY)
			selected = Selection.follow(selected, view).orElse(null);
		rows.highlight(selected);
		showHistory(board, opened);
		cards.show(this, BOARD_CARD);
		flasher.show(Alerts.of(board));
		revalidate();
		repaint();
	}

	private void showHistory(Board board, boolean opened) {
		List<Object> content = board.records().historyDates().stream()
				.map(date -> date + ":" + board.records().historyOf(date).size())
				.collect(Collectors.toList());
		if (!opened && content.equals(shownHistory))
			return;
		shownHistory = content;
		if (selected != null && selected.area() == Area.HISTORY)
			selected = null;
		history.show(board.records(), board.viewState());
		SwingUtilities.invokeLater(() -> {
			JScrollBar scrollBar = historyPane.scrollPane().getVerticalScrollBar();
			historyPane.scrollPane().validate();
			scrollBar.setValue(scrollBar.getMaximum());
		});
	}

	private JPanel boardCard() {
		PaneHeights heights = PaneHeights.parse(
				ResourceController.getResourceController().getProperty(PANE_HEIGHTS, ""), new double[] { 3, 2, 2, 2, 5 });
		StackedPanes panes = new StackedPanes(heights,
				resized -> ResourceController.getResourceController().setProperty(PANE_HEIGHTS, resized.format()),
				historyPane, bookmarksPane, urgentPane, recurringPane, workPane);
		JLabel statusBar = new JLabel(" ");
		statusBar.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
		JPanel card = new JPanel(new BorderLayout());
		card.add(toolBar, BorderLayout.NORTH);
		card.add(panes, BorderLayout.CENTER);
		card.add(statusBar, BorderLayout.SOUTH);
		return card;
	}

	private JPanel emptyCard() {
		JPanel card = new JPanel(new GridBagLayout());
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.gridx = 0;
		constraints.insets.bottom = 10;
		card.add(explanation, constraints);
		card.add(addBoard, constraints);
		return card;
	}

	private void applyCollapsedSections(Set<Section> collapsed) {
		Set<Section> sections = collapsed.isEmpty() ? EnumSet.noneOf(Section.class) : EnumSet.copyOf(collapsed);
		historyPane.setCollapsed(sections.contains(Section.HISTORY));
		bookmarksPane.setCollapsed(sections.contains(Section.BOOKMARKS));
		urgentPane.setCollapsed(sections.contains(Section.URGENT));
		recurringPane.setCollapsed(sections.contains(Section.RECURRING));
		workPane.setCollapsed(sections.contains(Section.WORK));
		execution.setCollapsed(sections.contains(Section.EXECUTION));
		pending.setCollapsed(sections.contains(Section.PENDING));
		backlog.setCollapsed(sections.contains(Section.BACKLOG));
	}

	private void remember(Section section, boolean collapsed) {
		flasher.update();
		if (shownBoard == null)
			return;
		if (collapsed)
			shownBoard.viewState().collapsedSections().add(section);
		else
			shownBoard.viewState().collapsedSections().remove(section);
	}

	private static String text(String key) {
		return TextUtils.getText("ijm.dailyassistant.panel." + key);
	}
}
