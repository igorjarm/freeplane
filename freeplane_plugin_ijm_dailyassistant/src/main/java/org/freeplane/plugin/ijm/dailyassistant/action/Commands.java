package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.util.Set;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;

public final class Commands {
	private final Board board;
	private final Availability availability;
	private final WorkActions work;
	private final BoardActions boardActions;
	private final Completion completion;

	public Commands(Board board, Clock clock, RecordFactory records) {
		this(board, clock, records, null);
	}

	public Commands(Board board, Clock clock, RecordFactory records, Completion completion) {
		this.board = board;
		this.completion = completion;
		this.availability = new Availability(board);
		this.work = new WorkActions(board, clock, records);
		this.boardActions = new BoardActions(board, clock);
	}

	public boolean isAvailable(Command command, String nodeId) {
		if (command == Command.GOTO)
			return board.liveItems().find(nodeId).isPresent();
		if (command == Command.START_NEW)
			return true;
		if (command == Command.START && board.liveItems().isRecurring(nodeId))
			return false;
		if (command == Command.BOOKMARK)
			return !board.bookmarks().contains(nodeId);
		if (command == Command.REMOVE_BOOKMARK)
			return board.bookmarks().contains(nodeId);
		if (command == Command.COMPLETE)
			return completion != null && completion.canComplete(nodeId);
		if (command == Command.UNCOMPLETE)
			return completion != null && completion.canUncomplete(nodeId);
		if (command == Command.MOVE_TO_RECURRING && !canMoveIntoRecurring(nodeId))
			return false;
		return availability.isAvailable(command.action(), nodeId);
	}

	public boolean isInContextMenu(Command command, String nodeId, boolean record) {
		if (record)
			return (command == Command.REOPEN || command == Command.COMPLETE || command == Command.UNCOMPLETE)
					&& isAvailable(command, nodeId);
		return command != Command.GOTO && !isBookmarkCommand(command) && command.action() != BoardAction.CREATE
				&& isAvailable(command, nodeId);
	}

	public static boolean isBookmarkCommand(Command command) {
		return command == Command.BOOKMARK || command == Command.REMOVE_BOOKMARK;
	}

	public boolean changesNothing(Command command, String nodeId) {
		if (command == Command.BOOKMARK)
			return board.bookmarks().contains(nodeId);
		return command.action() == BoardAction.CREATE && board.liveItems().find(nodeId).isPresent();
	}

	public void execute(Command command, String nodeId) {
		switch (command) {
		case START:
			work.start(nodeId);
			break;
		case RESUME:
			work.resume(nodeId);
			break;
		case STOP:
			work.stop(nodeId);
			break;
		case BLOCK:
			work.block(nodeId);
			break;
		case UNBLOCK:
			work.unblock(nodeId);
			break;
		case FINISH:
			work.finish(nodeId);
			break;
		case REOPEN:
			work.reopen(nodeId);
			break;
		case UNDETERMINE:
			work.undetermine(nodeId);
			break;
		case SET_TODO:
			work.setTodo(nodeId);
			break;
		case MARK_IRRELEVANT:
			work.markIrrelevant(nodeId);
			break;
		case SET_INFORMATION:
			work.setInformation(nodeId);
			break;
		case CREATE_PENDING:
			boardActions.create(nodeId, CreateTarget.PENDING);
			break;
		case CREATE_RECURRING:
			boardActions.create(nodeId, CreateTarget.RECURRING);
			break;
		case CREATE_BACKLOG:
			boardActions.create(nodeId, CreateTarget.BACKLOG);
			break;
		case CREATE_URGENT:
			boardActions.create(nodeId, CreateTarget.URGENT);
			break;
		case MOVE_TO_PENDING:
			moveToEnd(nodeId, Place.PENDING);
			break;
		case MOVE_TO_RECURRING:
			moveToEnd(nodeId, Place.RECURRING);
			break;
		case MOVE_TO_BACKLOG:
			moveToEnd(nodeId, Place.BACKLOG);
			break;
		case MARK_URGENT:
			boardActions.markUrgent(nodeId);
			break;
		case UNMARK_URGENT:
			boardActions.unmarkUrgent(nodeId);
			break;
		case REMOVE:
			boardActions.remove(nodeId);
			break;
		case BOOKMARK:
			board.bookmarks().add(nodeId);
			break;
		case REMOVE_BOOKMARK:
			board.bookmarks().remove(nodeId);
			break;
		default:
			throw new IllegalArgumentException("not a board change: " + command);
		}
	}

	public void startNew(String newNodeId) {
		work.start(newNodeId);
	}

	public void pause(String nodeId, String reason, String note) {
		work.pause(nodeId, reason, note);
	}

	public void move(String nodeId, Place place, int index) {
		boardActions.move(nodeId, place, index);
	}

	public void create(String nodeId, Place place, int index) {
		boardActions.create(nodeId, place, index);
	}

	public void bookmark(String nodeId, int index) {
		if (board.bookmarks().contains(nodeId))
			throw new IllegalStateException("already bookmarked: " + nodeId);
		board.bookmarks().add(nodeId, index);
	}

	public void moveBookmark(String nodeId, int index) {
		board.bookmarks().move(nodeId, index);
	}

	private boolean canMoveIntoRecurring(String nodeId) {
		Set<Place> places = board.liveItems().placesOf(nodeId);
		return !places.contains(Place.RECURRING) || places.contains(Place.BOTTOM_LIST);
	}

	private void moveToEnd(String nodeId, Place place) {
		if (place == Place.RECURRING && board.liveItems().isRecurring(nodeId)) {
			boardActions.move(nodeId, place, board.liveItems().in(place).indexOf(nodeId));
			return;
		}
		int others = (int) board.liveItems().in(place).stream().filter(id -> !id.equals(nodeId)).count();
		boardActions.move(nodeId, place, others);
	}
}
