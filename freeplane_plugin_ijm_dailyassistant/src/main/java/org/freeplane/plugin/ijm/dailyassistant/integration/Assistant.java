package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.event.MouseEvent;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.swing.SwingUtilities;

import org.freeplane.core.util.LogUtils;
import org.freeplane.features.icon.IStateIconProvider;
import org.freeplane.features.icon.IconController;
import org.freeplane.features.icon.UIIcon;
import org.freeplane.features.icon.factory.IconStoreFactory;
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
import org.freeplane.features.map.NodeOutlines;
import org.freeplane.features.map.mindmapmode.NodeDeletionInterceptor;
import org.freeplane.features.mode.Controller;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.ui.IMapViewManager;
import org.freeplane.plugin.ijm.dailyassistant.action.Availability;
import org.freeplane.plugin.ijm.dailyassistant.action.BoardAction;
import org.freeplane.plugin.ijm.dailyassistant.action.Command;
import org.freeplane.plugin.ijm.dailyassistant.action.Commands;
import org.freeplane.plugin.ijm.dailyassistant.action.Completion;
import org.freeplane.plugin.ijm.dailyassistant.action.HistoryDates;
import org.freeplane.plugin.ijm.dailyassistant.action.NewDay;
import org.freeplane.plugin.ijm.dailyassistant.action.NodeRemoval;
import org.freeplane.plugin.ijm.dailyassistant.action.RecordFactory;
import org.freeplane.plugin.ijm.dailyassistant.action.WorkActions;
import org.freeplane.plugin.ijm.dailyassistant.gui.AssistantPanel;
import org.freeplane.plugin.ijm.dailyassistant.gui.ToolButton;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.BoardSnapshot;
import org.freeplane.plugin.ijm.dailyassistant.model.Highlights;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.SessionTimes;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.freeplane.plugin.ijm.dailyassistant.persistence.BoardExtension;
import org.freeplane.plugin.ijm.dailyassistant.view.BoardView;
import org.freeplane.plugin.ijm.dailyassistant.view.Area;
import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;
import org.freeplane.plugin.ijm.dailyassistant.view.Selection;
import org.freeplane.plugin.ijm.dailyassistant.view.WorkSummary;

public final class Assistant {
	private static final String KEY_PREFIX = "IjmDailyAssistant.";
	private static final Set<Command> UNCOMPLETING_COMMANDS = EnumSet.of(Command.START, Command.REOPEN,
			Command.SET_TODO, Command.SET_INFORMATION, Command.CREATE_PENDING, Command.CREATE_RECURRING,
			Command.CREATE_BACKLOG, Command.CREATE_URGENT);

	private final ModeController modeController;
	private final Clock clock;
	private final BoardMaps boardMaps = new BoardMaps();
	private final NodeLooks looks;
	private final BoardTransaction transaction;
	private final Dialogs dialogs = new Dialogs();
	private final HighlightOutlines outlines = new HighlightOutlines();
	private final List<AssistantAction> actions = new ArrayList<>();
	private boolean deletingByUser;
	private AssistantPanel panel;
	private boolean panelRefreshPending;
	private Set<String> iconedBookmarks = new HashSet<>();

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
		installHighlights();
		installBookmarkIcons();
		modeController.addExtension(NodeDeletionInterceptor.class, (NodeDeletionInterceptor) this::interceptDeletion);
		controller.addExtension(MapClosingListener.class, (MapClosingListener) this::beforeMapClosing);
		mapController.addNodeChangeListener(event -> boardMapChanged(event.getNode().getMap()));
		if (!GraphicsEnvironment.isHeadless())
			installPanel();
	}

	private void installHighlights() {
		ShowHighlightsAction toggle = new ShowHighlightsAction(shown -> {
			outlines.show(shown);
			repaintMapViews();
		});
		modeController.addAction(toggle);
		outlines.show(ShowHighlightsAction.isShown());
		modeController.addExtension(NodeOutlines.class, outlines);
	}

	private void installBookmarkIcons() {
		UIIcon icon = IconStoreFactory.ICON_STORE.getUIIcon("node-bookmark.svg");
		modeController.getExtension(IconController.class).addStateIconProvider(new IStateIconProvider() {
			@Override
			public UIIcon getStateIcon(NodeModel node) {
				return isBookmarkedBoardNode(node) ? icon : null;
			}

			@Override
			public boolean mustIncludeInIconRegistry() {
				return false;
			}
		});
	}

	private boolean isBookmarkedBoardNode(NodeModel node) {
		return node.getID() != null && boardMaps.isBoardMap(node.getMap())
				&& boardMaps.board().filter(board -> board.bookmarks().contains(node.getID())).isPresent();
	}

	private void refreshBookmarkIcons() {
		Set<String> bookmarked = new HashSet<>(boardMaps.board().map(board -> board.bookmarks().all())
				.orElse(Collections.emptyList()));
		Set<String> changed = new HashSet<>(bookmarked);
		changed.addAll(iconedBookmarks);
		Set<String> unchanged = new HashSet<>(bookmarked);
		unchanged.retainAll(iconedBookmarks);
		changed.removeAll(unchanged);
		iconedBookmarks = bookmarked;
		MapModel map = boardMaps.boardMap().orElse(null);
		if (map == null)
			return;
		MapController mapController = modeController.getMapController();
		for (String nodeId : changed) {
			NodeModel node = map.getNodeForID(nodeId);
			if (node != null)
				mapController.nodeRefresh(node);
		}
	}

	private void updateHighlights() {
		outlines.update(boardMaps.boardMap().orElse(null),
				boardMaps.board().map(Highlights::of).orElse(Highlights.none()));
		repaintMapViews();
	}

	private void repaintMapViews() {
		IMapViewManager views = modeController.getController().getMapViewManager();
		if (views != null)
			views.getMapViews().forEach(Component::repaint);
	}

	private void installPanel() {
		panel = new AssistantPanel(new PanelController(this));
		Toolkit.getDefaultToolkit().addAWTEventListener(this::forgetSelectionOnMapClick, AWTEvent.MOUSE_EVENT_MASK);
		BoardArea.install(modeController, panel);
		boardChanged();
	}

	private void boardMapChanged(MapModel map) {
		if (boardMaps.isBoardMap(map))
			schedulePanelRefresh();
	}

	private void boardChanged() {
		updateHighlights();
		refreshBookmarkIcons();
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

	void refreshActions() {
		actions.forEach(AssistantAction::refresh);
		refreshTools();
	}

	void addBoardIfPossible() {
		if (canAddBoard())
			addBoard();
	}

	Board board() {
		return boardMaps.board().get();
	}

	boolean nodeExists(String nodeId) {
		return boardMaps.boardMap().filter(map -> map.getNodeForID(nodeId) != null).isPresent();
	}

	boolean hasLiveItem(String nodeId) {
		return nodeId != null
				&& boardMaps.board().filter(board -> board.liveItems().find(nodeId).isPresent()).isPresent();
	}

	void showSummary(LocalDate date) {
		Optional<MapModel> boardMap = boardMaps.boardMap();
		if (!boardMap.isPresent())
			return;
		MapModel map = boardMap.get();
		Board board = board();
		List<WorkRecord> records = date == null ? board.records().topList() : board.records().historyOf(date);
		Optional<WorkSummary.RunningWork> running = date == null ? runningWork(map, board) : Optional.empty();
		dialogs.showSummary(date, WorkSummary.of(records, running));
	}

	private Optional<WorkSummary.RunningWork> runningWork(MapModel map, Board board) {
		return board.liveItems().activeNodeId().flatMap(nodeId -> SessionTimes
				.runningSession(board.timeLog(), nodeId, clock.instant())
				.map(session -> new WorkSummary.RunningWork(nodeId, looks.titleOf(map, nodeId).orElse(null),
						session.workTime, board.liveItems().isPaused())));
	}

	boolean hasBookmark(String nodeId) {
		return nodeId != null
				&& boardMaps.board().filter(board -> board.bookmarks().contains(nodeId)).isPresent();
	}

	void bookmark(String nodeId, int index) {
		editableBoardMap().ifPresent(map -> {
			Commands commands = commands();
			if (commands.isAvailable(Command.BOOKMARK, nodeId))
				performBookmarkChange(map, () -> commands.bookmark(nodeId, index));
		});
	}

	void moveBookmark(String nodeId, int index) {
		editableBoardMap().ifPresent(map -> {
			if (!board().bookmarks().contains(nodeId) || board().bookmarks().indexOf(nodeId) == index)
				return;
			Commands commands = commands();
			performBookmarkChange(map, () -> commands.moveBookmark(nodeId, index));
		});
	}

	void revealBookmark(String nodeId) {
		if (panel == null || !hasBookmark(nodeId) || !nodeExists(nodeId))
			return;
		refreshPanel();
		panel.reveal(ItemRef.live(Area.BOOKMARKS, nodeId));
	}

	private void runBookmarkCommand(Command command, String nodeId) {
		editableBoardMap().ifPresent(map -> {
			Commands commands = commands();
			if (commands.changesNothing(command, nodeId))
				revealBookmark(nodeId);
			else if (commands.isAvailable(command, nodeId))
				performBookmarkChange(map, () -> commands.execute(command, nodeId));
		});
	}

	private void performBookmarkChange(MapModel map, Runnable change) {
		transaction.perform(map, board(), change);
		refreshActions();
	}

	boolean canMove(String nodeId) {
		return editableBoardMap().isPresent() && new Availability(board()).isAvailable(BoardAction.MOVE, nodeId);
	}

	boolean isEditableBoardNode(NodeModel node) {
		return editableBoardMap().filter(map -> map == node.getMap()).isPresent();
	}

	List<Command> commandsFor(ItemRef item) {
		List<Command> available = new ArrayList<>();
		if (item.area() == Area.BOOKMARKS) {
			if (nodeExists(item.nodeId()))
				available.add(Command.GOTO);
			if (editableBoardMap().isPresent() && hasBookmark(item.nodeId()))
				available.add(Command.REMOVE_BOOKMARK);
			return available;
		}
		if (editableBoardMap().isPresent() && nodeExists(item.nodeId())) {
			Commands commands = commands();
			for (Command command : Command.values())
				if (commands.isInContextMenu(command, item.nodeId(), item.isRecord()))
					available.add(command);
		}
		if (nodeExists(item.nodeId()))
			available.add(Command.GOTO);
		return available;
	}

	void reveal(String nodeId) {
		if (panel == null)
			return;
		MapModel map = boardMaps.boardMap().get();
		Selection.liveItem(BoardView.of(board(), id -> looks.itemOf(map, id)), nodeId).ifPresent(item -> {
			refreshPanel();
			panel.reveal(item);
		});
	}

	void move(String nodeId, Place place, int index) {
		if (board().liveItems().placeOf(nodeId).filter(place::equals).isPresent()
				&& board().liveItems().in(place).indexOf(nodeId) == index)
			return;
		change(nodeId, commands -> commands.isAvailable(Command.MOVE_TO_PENDING, nodeId),
				commands -> commands.move(nodeId, place, withinList(index, nodeId, place)));
	}

	void create(String nodeId, Place place, int index) {
		change(nodeId, commands -> !commands.changesNothing(Command.CREATE_PENDING, nodeId),
				commands -> commands.create(nodeId, place, withinList(index, nodeId, place)));
	}

	private int withinList(int index, String nodeId, Place place) {
		long others = board().liveItems().in(place).stream().filter(id -> !id.equals(nodeId)).count();
		return (int) Math.min(index, others);
	}

	void use(ToolButton button) {
		if (!enabledTools().contains(button))
			return;
		switch (button) {
		case START:
			run(Command.START, selectedWorkItem().get().nodeId());
			break;
		case PAUSE_RESUME:
			run(board().liveItems().isPaused() ? Command.RESUME : Command.PAUSE, activeNodeId().get());
			break;
		case STOP:
			run(Command.STOP, activeNodeId().get());
			break;
		case FINISH:
			runForActive(Command.FINISH);
			break;
		case GOTO:
			runForActive(Command.GOTO);
			break;
		case NEW_DAY:
			startNewDay();
			break;
		case CREATE_PENDING:
			runForSelectedNode(Command.CREATE_PENDING);
			break;
		case CREATE_BACKLOG:
			runForSelectedNode(Command.CREATE_BACKLOG);
			break;
		case CREATE_URGENT:
			runForSelectedNode(Command.CREATE_URGENT);
			break;
		default:
			throw new IllegalArgumentException("unknown button " + button);
		}
	}

	private Set<ToolButton> enabledTools() {
		Set<ToolButton> enabled = EnumSet.noneOf(ToolButton.class);
		if (!editableBoardMap().isPresent())
			return enabled;
		enabled.add(ToolButton.NEW_DAY);
		if (selectedWorkItem().filter(item -> isAvailableForItem(Command.START, item)).isPresent())
			enabled.add(ToolButton.START);
		if (activeNodeId().isPresent()) {
			enabled.add(ToolButton.PAUSE_RESUME);
			enabled.add(ToolButton.STOP);
		}
		if (isAvailableForActive(Command.FINISH))
			enabled.add(ToolButton.FINISH);
		if (isAvailableForActive(Command.GOTO))
			enabled.add(ToolButton.GOTO);
		if (selectedBoardNode().isPresent()) {
			enabled.add(ToolButton.CREATE_PENDING);
			enabled.add(ToolButton.CREATE_BACKLOG);
			enabled.add(ToolButton.CREATE_URGENT);
		}
		return enabled;
	}

	private void refreshTools() {
		if (panel != null)
			panel.showTools(enabledTools(),
					boardMaps.board().filter(board -> board.liveItems().isPaused()).isPresent());
	}

	private void forgetSelectionOnMapClick(AWTEvent event) {
		if (event.getID() != MouseEvent.MOUSE_PRESSED || !(event.getSource() instanceof Component))
			return;
		Component map = modeController.getController().getMapViewManager().getMapViewComponent();
		if (map != null && SwingUtilities.isDescendingFrom((Component) event.getSource(), map))
			panel.clearSelection();
	}

	private Optional<ItemRef> selectedItem() {
		return panel == null ? Optional.empty() : panel.selectedItem();
	}

	private Optional<ItemRef> selectedWorkItem() {
		return selectedItem().filter(item -> item.area() != Area.BOOKMARKS);
	}

	private Optional<ItemRef> selectedItemFor(Command command) {
		return command == Command.GOTO ? selectedItem() : selectedWorkItem();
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
		List<String> recordedNodeIds = board.records().topList().stream().map(WorkRecord::nodeId).collect(Collectors.toList());
		transaction.perform(map, board, () -> {
			newDay.run(confirmedDate);
			board.liveItems().in(Place.RECURRING).forEach(nodeId -> looks.apply(map, board, nodeId));
			completeFinished(map, board, recordedNodeIds, confirmedDate);
		});
		refreshActions();
	}

	private void completeFinished(MapModel map, Board board, List<String> recordedNodeIds, LocalDate date) {
		if (date == null)
			return;
		Completion completion = completion(map, board);
		completion.finishedButKept(recordedNodeIds)
				.forEach(nodeId -> LogUtils.info("ijm-daily-assistant: finished node " + nodeId
						+ " not completed: it has unfinished descendants or is in a completed branch"));
		for (String nodeId : completion.nodesToComplete(recordedNodeIds))
			completeNode(map, completion, nodeId, date);
	}

	private void completeNode(MapModel map, Completion completion, String nodeId, LocalDate date) {
		NodeModel node = map.getNodeForID(nodeId);
		String parentId = node.getParentNode().createID();
		new CompletedStructure(modeController).complete(node, date);
		completion.markCompleted(nodeId, parentId);
	}

	private void uncompleteIfCompleted(MapModel map, Board board, String nodeId) {
		Completion completion = completion(map, board);
		NodeModel node = map.getNodeForID(nodeId);
		NodeModel parent = completion.originalParentOf(nodeId).map(map::getNodeForID).orElse(null);
		if (node == null || parent == null)
			return;
		new CompletedStructure(modeController).uncomplete(node, parent);
		completion.markUncompleted(nodeId);
	}

	private Completion completion(MapModel map, Board board) {
		return new Completion(board, clock, new MapCompletionTree(map));
	}

	private NewDay newDay(MapModel map, Board board) {
		return new NewDay(board, clock, looks.recordFactory(map, board));
	}

	private boolean isAvailableForSelection(Command command) {
		if (isItemTargeted(command) && selectedWorkItem().isPresent())
			return isAvailableForItem(command, selectedWorkItem().get());
		Optional<NodeModel> node = selectedBoardNode();
		return node.isPresent() && commands().isAvailable(command, idOf(node.get()));
	}

	private void runForSelection(Command command) {
		if (isItemTargeted(command) && selectedWorkItem().isPresent())
			run(command, selectedWorkItem().get().nodeId());
		else
			runForSelectedNode(command);
	}

	private static boolean isItemTargeted(Command command) {
		return command == Command.START || command == Command.START_NEW;
	}

	private void runForSelectedNode(Command command) {
		selectedBoardNode().ifPresent(node -> run(command, node.createID()));
	}

	private boolean isAvailableForActive(Command command) {
		Optional<ItemRef> item = selectedItemFor(command);
		if (item.isPresent())
			return isAvailableForItem(command, item.get());
		Optional<String> activeNodeId = activeNodeId();
		if (!activeNodeId.isPresent())
			return false;
		if (command == Command.GOTO)
			return nodeExists(activeNodeId.get());
		return editableBoardMap().isPresent() && commands().isAvailable(command, activeNodeId.get());
	}

	private boolean isAvailableForItem(Command command, ItemRef item) {
		if (command == Command.GOTO)
			return nodeExists(item.nodeId());
		return !item.isRecord() && editableBoardMap().isPresent() && commands().isAvailable(command, item.nodeId());
	}

	private void runForActive(Command command) {
		Optional<String> target = selectedItemFor(command).map(ItemRef::nodeId);
		if (!target.isPresent())
			target = activeNodeId();
		target.ifPresent(nodeId -> run(command, nodeId));
	}

	void run(Command command, String nodeId) {
		if (command == Command.GOTO) {
			goTo(nodeId);
			return;
		}
		if (command == Command.START_NEW) {
			startNew(nodeId);
			return;
		}
		if (Commands.isBookmarkCommand(command)) {
			runBookmarkCommand(command, nodeId);
			return;
		}
		if (command == Command.COMPLETE) {
			change(nodeId, commands -> commands.isAvailable(command, nodeId), commands -> {
				MapModel map = boardMaps.boardMap().get();
				Completion completion = completion(map, board());
				completeNode(map, completion, nodeId, completion.dateOf(nodeId));
			});
			return;
		}
		if (command == Command.UNCOMPLETE) {
			change(nodeId, commands -> commands.isAvailable(command, nodeId),
					commands -> uncompleteIfCompleted(boardMaps.boardMap().get(), board(), nodeId));
			return;
		}
		if (command != Command.PAUSE) {
			change(nodeId, commands -> {
				if (commands.changesNothing(command, nodeId)) {
					reveal(nodeId);
					return false;
				}
				return commands.isAvailable(command, nodeId);
			}, commands -> {
				if (UNCOMPLETING_COMMANDS.contains(command))
					uncompleteIfCompleted(boardMaps.boardMap().get(), board(), nodeId);
				commands.execute(command, nodeId);
			});
			return;
		}
		MapModel map = editableBoardMap().get();
		remindOfNewDay(map, board());
		if (!commands().isAvailable(command, nodeId))
			return;
		dialogs.askPause().ifPresent(pause -> perform(map, nodeId,
				() -> commands().pause(nodeId, pause.reason, pause.note)));
	}

	boolean canRenameHistoryDate() {
		return editableBoardMap().isPresent();
	}

	void renameHistoryDate(LocalDate date) {
		if (!canRenameHistoryDate())
			return;
		MapModel map = editableBoardMap().get();
		Board board = board();
		HistoryDates dates = new HistoryDates(board, clock);
		Optional<LocalDate> newDate = dialogs.askHistoryDate(date, chosen -> dates.check(date, chosen));
		if (!newDate.isPresent() || dates.check(date, newDate.get()) != HistoryDates.Check.OK)
			return;
		transaction.perform(map, board, () -> dates.rename(date, newDate.get()));
		refreshActions();
		if (panel != null) {
			refreshPanel();
			panel.revealHistoryDate(newDate.get());
		}
	}

	private void startNew(String parentId) {
		MapModel map = editableBoardMap().get();
		remindOfNewDay(map, board());
		NodeModel parent = map.getNodeForID(parentId);
		if (parent == null)
			return;
		Optional<String> name = dialogs.askSubnodeName(looks.pathOf(parent));
		if (!name.isPresent())
			return;
		Board board = board();
		transaction.perform(map, board, () -> {
			uncompleteIfCompleted(map, board, parentId);
			String newId = new SubnodeCreator(modeController).createLastChild(parent, name.get()).createID();
			commands().startNew(newId);
			looks.apply(map, board, newId);
		});
		refreshActions();
	}

	private void change(String nodeId, Predicate<Commands> possible, Consumer<Commands> change) {
		MapModel map = editableBoardMap().get();
		remindOfNewDay(map, board());
		Commands commands = commands();
		if (possible.test(commands))
			perform(map, nodeId, () -> change.accept(commands));
	}

	private void perform(MapModel map, String nodeId, Runnable change) {
		Board board = board();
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
		return new Commands(board, clock, records, completion(map, board));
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
			if (board.liveItems().find(id).isPresent() || board.nodeEntries().find(id).isPresent()
						|| board.bookmarks().contains(id)) {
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
		transaction.perform(map, board, work::pauseForClosing);
		refreshActions();
	}
}
