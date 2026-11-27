package org.freeplane.plugin.ijm.dailyassistant.integration;

import org.freeplane.core.undo.IActor;
import org.freeplane.core.undo.IUndoHandler;
import org.freeplane.features.map.MapModel;
import org.freeplane.features.mode.ModeController;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.BoardSnapshot;

final class BoardTransaction {
	private final ModeController modeController;
	private final Runnable boardChanged;

	BoardTransaction(ModeController modeController, Runnable boardChanged) {
		this.modeController = modeController;
		this.boardChanged = boardChanged;
	}

	void perform(MapModel map, Board board, Runnable change) {
		IUndoHandler undoHandler = map.getExtension(IUndoHandler.class);
		BoardSnapshot before = board.snapshot();
		if (undoHandler != null)
			undoHandler.startTransaction();
		try {
			change.run();
			record(map, board, before);
		}
		catch (RuntimeException e) {
			if (undoHandler != null)
				undoHandler.rollback();
			board.restore(before);
			throw e;
		}
		if (undoHandler != null)
			undoHandler.commit();
	}

	void record(MapModel map, Board board, BoardSnapshot before) {
		BoardSnapshot after = board.snapshot();
		modeController.execute(new IActor() {
			@Override
			public void act() {
				restore(after);
			}

			@Override
			public void undo() {
				restore(before);
			}

			@Override
			public String getDescription() {
				return "dailyAssistant";
			}

			private void restore(BoardSnapshot snapshot) {
				board.restore(snapshot);
				modeController.getMapController().mapSaved(map, false);
				boardChanged.run();
			}
		}, map);
	}
}
