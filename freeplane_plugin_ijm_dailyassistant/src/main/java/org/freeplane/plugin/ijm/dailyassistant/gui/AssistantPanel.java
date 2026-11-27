package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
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
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.Section;
import org.freeplane.plugin.ijm.dailyassistant.view.BoardView;
import org.freeplane.plugin.ijm.dailyassistant.view.PaneHeights;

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
	private final HistoryTree history = new HistoryTree();
	private final WidthTrackingPanel urgent = new WidthTrackingPanel();
	private final ItemSection execution = new ItemSection(text("execution"), c -> remember(Section.EXECUTION, c));
	private final ItemSection pending = new ItemSection(text("pending"), c -> remember(Section.PENDING, c));
	private final ItemSection backlog = new ItemSection(text("backlog"), c -> remember(Section.BACKLOG, c));
	private final SubPane historyPane = new SubPane(text("history"), history, c -> remember(Section.HISTORY, c));
	private final SubPane urgentPane = new SubPane(text("urgent"), urgent, c -> remember(Section.URGENT, c));
	private final SubPane workPane;
	private transient Board shownBoard;
	private transient List<Object> shownHistory;

	public AssistantPanel(Runnable onAddBoard) {
		setLayout(cards);
		WidthTrackingPanel work = new WidthTrackingPanel();
		work.add(execution);
		work.add(pending);
		work.add(backlog);
		workPane = new SubPane(text("work"), work, c -> remember(Section.WORK, c));
		addBoard.addActionListener(event -> onAddBoard.run());
		add(boardCard(), BOARD_CARD);
		add(emptyCard(), EMPTY_CARD);
		showEmpty(EmptyState.NO_MAP, false);
	}

	public void showEmpty(EmptyState state, boolean canAddBoard) {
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
		urgent.removeAll();
		view.urgent().forEach(item -> {
			ItemRow row = new ItemRow(item, false);
			row.setAlignmentX(Component.CENTER_ALIGNMENT);
			urgent.add(row);
		});
		urgent.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
		urgent.revalidate();
		execution.show(view.topList(), view.bottomList());
		pending.show(view.pending());
		backlog.show(view.backlog());
		showHistory(board, opened);
		cards.show(this, BOARD_CARD);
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
		history.show(board.records(), board.viewState());
		SwingUtilities.invokeLater(() -> {
			JScrollBar scrollBar = historyPane.scrollPane().getVerticalScrollBar();
			historyPane.scrollPane().validate();
			scrollBar.setValue(scrollBar.getMaximum());
		});
	}

	private JPanel boardCard() {
		PaneHeights heights = PaneHeights.parse(
				ResourceController.getResourceController().getProperty(PANE_HEIGHTS, ""), new double[] { 3, 2, 5 });
		StackedPanes panes = new StackedPanes(heights,
				resized -> ResourceController.getResourceController().setProperty(PANE_HEIGHTS, resized.format()),
				historyPane, urgentPane, workPane);
		JLabel statusBar = new JLabel(" ");
		statusBar.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
		JPanel card = new JPanel(new BorderLayout());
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
		urgentPane.setCollapsed(sections.contains(Section.URGENT));
		workPane.setCollapsed(sections.contains(Section.WORK));
		execution.setCollapsed(sections.contains(Section.EXECUTION));
		pending.setCollapsed(sections.contains(Section.PENDING));
		backlog.setCollapsed(sections.contains(Section.BACKLOG));
	}

	private void remember(Section section, boolean collapsed) {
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
