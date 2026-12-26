package org.freeplane.plugin.ijm.dailyassistant.action;

public enum Command {
	START(BoardAction.START),
	START_NEW(null),
	PAUSE(BoardAction.PAUSE),
	RESUME(BoardAction.RESUME),
	STOP(BoardAction.STOP),
	BLOCK(BoardAction.BLOCK),
	UNBLOCK(BoardAction.UNBLOCK),
	FINISH(BoardAction.FINISH),
	REOPEN(BoardAction.REOPEN),
	UNDETERMINE(BoardAction.UNDETERMINE),
	SET_TODO(BoardAction.SET_TODO),
	MARK_IRRELEVANT(BoardAction.MARK_IRRELEVANT),
	SET_INFORMATION(BoardAction.SET_INFORMATION),
	CREATE_PENDING(BoardAction.CREATE),
	CREATE_RECURRING(BoardAction.CREATE),
	CREATE_BACKLOG(BoardAction.CREATE),
	CREATE_URGENT(BoardAction.CREATE),
	MOVE_TO_PENDING(BoardAction.MOVE),
	MOVE_TO_RECURRING(BoardAction.MOVE),
	MOVE_TO_BACKLOG(BoardAction.MOVE),
	MARK_URGENT(BoardAction.MARK_URGENT),
	UNMARK_URGENT(BoardAction.UNMARK_URGENT),
	REMOVE(BoardAction.REMOVE),
	COMPLETE(null),
	UNCOMPLETE(null),
	BOOKMARK(null),
	REMOVE_BOOKMARK(null),
	GOTO(null);

	private final BoardAction action;

	Command(BoardAction action) {
		this.action = action;
	}

	BoardAction action() {
		return action;
	}
}
