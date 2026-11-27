package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.GraphicsEnvironment;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BooleanSupplier;

import javax.swing.SwingUtilities;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.ui.components.UITools;
import org.freeplane.core.util.TextUtils;
import org.freeplane.features.map.IMapChangeListener;
import org.freeplane.features.map.IMapLifeCycleListener;
import org.freeplane.features.map.IMapSelection;
import org.freeplane.features.map.IMapSelectionListener;
import org.freeplane.features.map.INodeSelectionListener;
import org.freeplane.features.map.MapClosingListener;
import org.freeplane.features.map.MapController;
import org.freeplane.features.map.MapModel;
import org.freeplane.features.map.NodeDeletionEvent;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.map.NodeMoveEvent;
import org.freeplane.features.map.mindmapmode.NodeDeletionInterceptor;
import org.freeplane.features.mode.Controller;
import org.freeplane.features.mode.ModeController;
import org.freeplane.plugin.ijm.dailyassistant.action.Command;
import org.freeplane.plugin.ijm.dailyassistant.action.Commands;
import org.freeplane.plugin.ijm.dailyassistant.action.NewDay;
import org.freeplane.plugin.ijm.dailyassistant.action.NodeRemoval;
import org.freeplane.plugin.ijm.dailyassistant.action.RecordFactory;
import org.freeplane.plugin.ijm.dailyassistant.action.WorkActions;
import org.freeplane.plugin.ijm.dailyassistant.gui.AssistantPanel;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.BoardSnapshot;
import org.freeplane.plugin.ijm.dailyassistant.persistence.BoardExtension;
import org.freeplane.plugin.ijm.dailyassistant.view.BoardView;

public final class Assistant {
	private static final String KEY_PREFIX = "IjmDailyAssistant.";

	private final ModeController modeController;
	private final Clock clock;
	private final BoardMaps boardMaps = new BoardMaps();
	private final NodeLooks looks;
	private final BoardTransaction transaction;
	private final Dialogs dialogs = new Dialogs();
	private final List<AssistantAction> actions = new ArrayList<>();
	private boolean deletingByUser;
	private AssistantPanel panel;
	private boolean panelRefreshPending;

	public Assistant(ModeController modeController, Clock clock) {
		this.modeController = modeController;
		this.clock = clock;
		this.looks = new NodeLooks(modeController);
		this.transaction = new BoardTransaction(modeController, this::boardChanged);
	}

	public void install() {
		registerActions();
		MapController mapController = modeController.getMapController();
		mapController.addMapLifeCycleListener(lifeCycleListener());
		mapController.addMapChangeListener(deletionListener());
		mapController.addNodeSelectionListener(selectionListener());
		Controller controller = modeController.getController();
		controller.getMapViewManager().addMapSelectionListener(new IMapSelectionListener() {
			@Override
			public void afterMapChange(MapModel oldMap, MapModel newMap) {
				boardChanged();
			}
		});
		modeController.addExtension(NodeDeletionInterceptor.class, (NodeDeletionInterceptor) this::interceptDeletion);
		controller.addExtension(MapClosingListener.class, (MapClosingListener) this::beforeMapClosing);
		mapController.addNodeChangeListener(event -> boardMapChanged(event.getNode().getMap()));
		if (!GraphicsEnvironment.isHeadless())
			installPanel();
	}

	private void installPanel() {
		panel = new AssistantPanel(() -> {
			if (canAddBoard())
				addBoard();
		});
		UITools.getFreeplaneTabbedPanel().addTab("",
				ResourceController.getResourceController()
						.getIcon("/images/panelTabs/ijmDailyAssistantTab.svg?useAccentColor=true"),
				panel, TextUtils.getText("ijm.dailyassistant.menu"));
		boardChanged();
	}

	private void boardMapChanged(MapModel map) {
		if (boardMaps.isBoardMap(map))
			schedulePanelRefresh();
	}

	private void boardChanged() {
		refreshActions();
		schedulePanelRefresh();
	}

	private void schedulePanelRefresh() {
		if (panel == null || panelRefreshPending)
			return;
		panelRefreshPending = true;
		SwingUtilities.invokeLater(() -> {
			panelRefreshPending = false;
			refreshPanel();
		});
	}

	private void refreshPanel() {
		Optional<MapModel> boardMap = boardMaps.boardMap();
		if (boardMap.isPresent()) {
			MapModel map = boardMap.get();
			Board board = boardMaps.board().get();
			panel.showBoard(board, BoardView.of(board, nodeId -> looks.itemOf(map, nodeId)));
			return;
		}
		MapModel map = currentMap();
		if (map == null)
			panel.showEmpty(AssistantPanel.EmptyState.NO_MAP, false);
		else if (map.getRootNode().getExtension(BoardExtension.class) != null)
			panel.showEmpty(AssistantPanel.EmptyState.UNREADABLE_BOARD, false);
		else
			panel.showEmpty(AssistantPanel.EmptyState.NO_BOARD, canAddBoard());
	}

	private void registerActions() {
		register("addBoard", this::canAddBoard, this::addBoard);
		register("newDay", this::canStartNewDay, this::startNewDay);
		for (Command command : Command.values())
			register("node." + nameOf(command), () -> isAvailableForSelection(command), () -> runForSelection(command));
		for (Command command : EnumSet.of(Command.PAUSE, Command.RESUME, Command.STOP, Command.FINISH, Command.GOTO))
			register("active." + nameOf(command), () -> isAvailableForActive(command), () -> runForActive(command));
	}

	private void register(String name, BooleanSupplier availability, Runnable command) {
		AssistantAction action = new AssistantAction(KEY_PREFIX + name, availability, command);
		actions.add(action);
		modeController.addAction(action);
	}

	private static String nameOf(Command command) {
		return command.name().toLowerCase(Locale.ROOT);
	}

	private void refreshActions() {
		actions.forEach(AssistantAction::refresh);
	}

	private boolean canAddBoard() {
		MapModel map = currentMap();
		return map != null && modeController.canEdit(map) && boardMaps.canAddBoardTo(map);
	}

	private void addBoard() {
		MapModel map = currentMap();
		map.getRootNode().addExtension(BoardExtension.of(new Board(clock)));
		boardMaps.add(map);
		modeController.getMapController().mapSaved(map, false);
		boardChanged();
	}

	private boolean canStartNewDay() {
		return editableBoardMap().isPresent();
	}

	private void startNewDay() {
		MapModel map = editableBoardMap().get();
		Board board = boardMaps.board().get();
		NewDay newDay = newDay(map, board);
		Optional<LocalDate> proposedDate = newDay.proposedDate();
		LocalDate date = null;
		if (proposedDate.isPresent()) {
			Optional<LocalDate> chosenDate = dialogs.askNewDayDate(proposedDate.get());
			if (!chosenDate.isPresent())
				return;
			date = chosenDate.get();
		}
		LocalDate confirmedDate = date;
		transaction.perform(map, board, () -> newDay.run(confirmedDate));
		refreshActions();
	}

	private NewDay newDay(MapModel map, Board board) {
		return new NewDay(board, clock, looks.recordFactory(map, board));
	}

	private boolean isAvailableForSelection(Command command) {
		Optional<NodeModel> node = selectedBoardNode();
		return node.isPresent() && commands().isAvailable(command, idOf(node.get()));
	}

	private void runForSelection(Command command) {
		selectedBoardNode().ifPresent(node -> run(command, node.createID()));
	}

	private boolean isAvailableForActive(Command command) {
		Optional<String> activeNodeId = activeNodeId();
		if (!activeNodeId.isPresent())
			return false;
		if (command == Command.GOTO)
			return boardMaps.boardMap().get().getNodeForID(activeNodeId.get()) != null;
		return editableBoardMap().isPresent() && commands().isAvailable(command, activeNodeId.get());
	}

	private void runForActive(Command command) {
		activeNodeId().ifPresent(nodeId -> run(command, nodeId));
	}

	private void run(Command command, String nodeId) {
		if (command == Command.GOTO) {
			goTo(nodeId);
			return;
		}
		MapModel map = editableBoardMap().get();
		Board board = boardMaps.board().get();
		remindOfNewDay(map, board);
		Commands commands = commands();
		if (!commands.isAvailable(command, nodeId) || commands.changesNothing(command, nodeId))
			return;
		Runnable change;
		if (command == Command.PAUSE) {
			Optional<Dialogs.Pause> pause = dialogs.askPause();
			if (!pause.isPresent())
				return;
			change = () -> commands.pause(nodeId, pause.get().reason, pause.get().note);
		}
		else
			change = () -> commands.execute(command, nodeId);
		transaction.perform(map, board, () -> {
			change.run();
			looks.apply(map, board, nodeId);
		});
		refreshActions();
	}

	private void remindOfNewDay(MapModel map, Board board) {
		NewDay newDay = newDay(map, board);
		if (!newDay.isReminderDue())
			return;
		newDay.reminderAsked();
		modeController.getMapController().mapSaved(map, false);
		if (dialogs.askNewDayReminder())
			startNewDay();
	}

	private void goTo(String nodeId) {
		MapModel map = boardMaps.boardMap().get();
		Controller controller = modeController.getController();
		controller.getMapViewManager().changeToMap(map);
		NodeModel node = map.getNodeForID(nodeId);
		MapController mapController = Controller.getCurrentModeController().getMapController();
		mapController.displayNode(node);
		mapController.select(node);
	}

	private Commands commands() {
		MapModel map = boardMaps.boardMap().get();
		Board board = boardMaps.board().get();
		RecordFactory records = looks.recordFactory(map, board);
		return new Commands(board, clock, records);
	}

	private Optional<String> activeNodeId() {
		return boardMaps.board().flatMap(board -> board.liveItems().activeNodeId());
	}

	private Optional<MapModel> editableBoardMap() {
		return boardMaps.boardMap().filter(modeController::canEdit);
	}

	private MapModel currentMap() {
		return Controller.getCurrentModeController() == modeController ? modeController.getController().getMap() : null;
	}

	private Optional<NodeModel> selectedBoardNode() {
		MapModel map = currentMap();
		if (map == null || !boardMaps.isBoardMap(map) || !modeController.canEdit(map))
			return Optional.empty();
		IMapSelection selection = modeController.getController().getSelection();
		if (selection == null || selection.size() != 1)
			return Optional.empty();
		return Optional.ofNullable(selection.getSelected());
	}

	private static String idOf(NodeModel node) {
		String id = node.getID();
		return id == null ? "" : id;
	}

	private IMapLifeCycleListener lifeCycleListener() {
		return new IMapLifeCycleListener() {
			@Override
			public void onCreate(MapModel map) {
				load(map);
			}

			@Override
			public void onRemove(MapModel map) {
				boardMaps.remove(map);
				boardChanged();
			}
		};
	}

	private void load(MapModel map) {
		BoardExtension extension = map.getRootNode().getExtension(BoardExtension.class);
		if (extension == null || !extension.board().isPresent())
			return;
		Board board = extension.board().get();
		if (!NodeSubtree.hidesLockedContent(map.getRootNode()))
			new NodeRemoval(board, clock, looks.recordFactory(map, board))
					.forgetMissing(nodeId -> map.getNodeForID(nodeId) != null);
		looks.applyOnLoad(map, board);
		boardMaps.add(map);
		boardChanged();
	}

	private INodeSelectionListener selectionListener() {
		return new INodeSelectionListener() {
			@Override
			public void onSelect(NodeModel node) {
				refreshActions();
			}

			@Override
			public void onSelectionSetChange(IMapSelection selection) {
				refreshActions();
			}
		};
	}

	private void interceptDeletion(List<NodeModel> nodes, Runnable deletion) {
		if (hasLiveItems(nodes) && !dialogs.confirmDeletion())
			return;
		deletingByUser = true;
		try {
			deletion.run();
		}
		finally {
			deletingByUser = false;
		}
		refreshActions();
	}

	private boolean hasLiveItems(List<NodeModel> nodes) {
		return nodes.stream()
				.filter(node -> boardMaps.isBoardMap(node.getMap()))
				.flatMap(node -> NodeSubtree.of(node).stream())
				.anyMatch(node -> boardMaps.board().get().liveItems().find(idOf(node)).isPresent());
	}

	private IMapChangeListener deletionListener() {
		return new IMapChangeListener() {
			@Override
			public void onPreNodeDelete(NodeDeletionEvent event) {
				beforeNodeDeletion(event.node);
			}

			@Override
			public void onNodeDeleted(NodeDeletionEvent event) {
				boardMapChanged(event.parent.getMap());
			}

			@Override
			public void onNodeInserted(NodeModel parent, NodeModel child, int newIndex) {
				boardMapChanged(parent.getMap());
			}

			@Override
			public void onNodeMoved(NodeMoveEvent event) {
				boardMapChanged(event.child.getMap());
			}
		};
	}

	private void beforeNodeDeletion(NodeModel deleted) {
		MapModel map = deleted.getMap();
		if (!boardMaps.isBoardMap(map))
			return;
		List<NodeModel> nodes = NodeSubtree.of(deleted);
		nodes.forEach(looks::remember);
		if (!deletingByUser || map.isUndoActionRunning())
			return;
		Board board = boardMaps.board().get();
		BoardSnapshot before = board.snapshot();
		NodeRemoval removal = new NodeRemoval(board, clock, looks.recordFactory(map, board));
		boolean changed = false;
		for (NodeModel node : nodes) {
			String id = idOf(node);
			if (board.liveItems().find(id).isPresent() || board.nodeEntries().find(id).isPresent()) {
				removal.delete(id);
				changed = true;
			}
		}
		if (changed)
			transaction.record(map, board, before);
	}

	private void beforeMapClosing(MapModel map) {
		if (!boardMaps.isBoardMap(map) || !modeController.canEdit(map))
			return;
		Board board = boardMaps.board().get();
		if (!board.liveItems().activeNodeId().isPresent() || board.liveItems().isPaused())
			return;
		WorkActions work = new WorkActions(board, clock, looks.recordFactory(map, board));
		transaction.perform(map, board, work::stopForClosing);
		refreshActions();
	}
}
