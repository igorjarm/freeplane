package org.freeplane.plugin.ijm.dailyassistant.persistence;

import java.util.Objects;
import java.util.Optional;

import org.freeplane.core.extension.IExtension;
import org.freeplane.n3.nanoxml.XMLElement;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;

public final class BoardExtension implements IExtension {
	private final Board board;
	private final XMLElement unreadableContent;

	private BoardExtension(Board board, XMLElement unreadableContent) {
		this.board = board;
		this.unreadableContent = unreadableContent;
	}

	public static BoardExtension of(Board board) {
		return new BoardExtension(Objects.requireNonNull(board), null);
	}

	static BoardExtension unreadable(XMLElement content) {
		return new BoardExtension(null, Objects.requireNonNull(content));
	}

	public Optional<Board> board() {
		return Optional.ofNullable(board);
	}

	Optional<XMLElement> unreadableContent() {
		return Optional.ofNullable(unreadableContent);
	}
}
