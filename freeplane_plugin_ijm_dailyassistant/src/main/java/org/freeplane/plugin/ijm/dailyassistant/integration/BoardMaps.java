package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.freeplane.features.map.MapModel;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.persistence.BoardExtension;

final class BoardMaps {
	private final List<MapModel> maps = new ArrayList<>();

	void add(MapModel map) {
		if (boardOf(map).isPresent() && !maps.contains(map))
			maps.add(map);
	}

	void remove(MapModel map) {
		maps.remove(map);
	}

	Optional<MapModel> boardMap() {
		return maps.stream().findFirst();
	}

	Optional<Board> board() {
		return boardMap().flatMap(BoardMaps::boardOf);
	}

	boolean isBoardMap(MapModel map) {
		return boardMap().filter(boardMap -> boardMap == map).isPresent();
	}

	boolean canAddBoardTo(MapModel map) {
		return !boardMap().isPresent() && map.getRootNode().getExtension(BoardExtension.class) == null;
	}

	private static Optional<Board> boardOf(MapModel map) {
		BoardExtension extension = map.getRootNode().getExtension(BoardExtension.class);
		return extension == null ? Optional.empty() : extension.board();
	}
}
