package org.freeplane.plugin.ijm.dailyassistant.view;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.SessionTimes;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public final class BoardView {
	private final List<ItemView> topList;
	private final List<ItemView> bottomList;
	private final List<ItemView> pending;
	private final List<ItemView> recurring;
	private final List<ItemView> backlog;
	private final List<ItemView> urgent;
	private final List<ItemView> bookmarks;

	private BoardView(Board board, Function<String, Optional<ItemView>> nodes, Clock clock) {
		LocalDate today = LocalDate.now(clock);
		topList = board.records().topList().stream().map(record -> of(record, today, clock.getZone()))
				.collect(Collectors.toList());
		bottomList = liveItems(board, board.liveItems().in(Place.BOTTOM_LIST), nodes, clock);
		pending = liveItems(board, board.liveItems().in(Place.PENDING), nodes, clock);
		recurring = liveItems(board, board.liveItems().in(Place.RECURRING), nodes, clock);
		backlog = liveItems(board, board.liveItems().in(Place.BACKLOG), nodes, clock);
		urgent = liveItems(board, board.liveItems().urgent(), nodes, clock);
		bookmarks = board.bookmarks().all().stream().map(nodes).filter(Optional::isPresent).map(Optional::get)
				.collect(Collectors.toList());
	}

	public static BoardView of(Board board, Function<String, Optional<ItemView>> nodes) {
		return new BoardView(board, nodes, Clock.systemDefaultZone());
	}

	public static BoardView of(Board board, Function<String, Optional<ItemView>> nodes, Clock clock) {
		return new BoardView(board, nodes, clock);
	}

	public static ItemView of(WorkRecord record, LocalDate filedUnder, ZoneId zone) {
		return new ItemView(record.nodeId(), record.title(), record.icons(), record.backgroundColor().orElse(null),
				record.textColor().orElse(null), false, SessionHint.of(record, filedUnder, zone).orElse(null));
	}

	public static ItemView of(WorkRecord record) {
		return new ItemView(record.nodeId(), record.title(), record.icons(), record.backgroundColor().orElse(null),
				record.textColor().orElse(null), false);
	}

	public List<ItemView> topList() {
		return topList;
	}

	public List<ItemView> bottomList() {
		return bottomList;
	}

	public Optional<String> activeTitle() {
		return bottomList.stream().filter(ItemView::isActive).map(ItemView::title).findFirst();
	}

	public List<ItemView> pending() {
		return pending;
	}

	public List<ItemView> recurring() {
		return recurring;
	}

	public List<ItemView> backlog() {
		return backlog;
	}

	public List<ItemView> urgent() {
		return urgent;
	}

	public List<ItemView> bookmarks() {
		return bookmarks;
	}

	private static List<ItemView> liveItems(Board board, List<String> nodeIds,
			Function<String, Optional<ItemView>> nodes, Clock clock) {
		String activeNodeId = board.liveItems().activeNodeId().orElse(null);
		return nodeIds.stream()
				.map(nodes)
				.filter(Optional::isPresent)
				.map(Optional::get)
				.map(item -> Objects.equals(item.nodeId(), activeNodeId) ? item.asActive(() -> runningHint(board, item.nodeId(), clock)) : item)
				.collect(Collectors.toList());
	}

	private static Optional<SessionHint> runningHint(Board board, String nodeId, Clock clock) {
		LocalDate today = LocalDate.now(clock);
		return SessionTimes.runningSession(board.timeLog(), nodeId, clock.instant())
				.map(session -> SessionHint.of(session.start, session.workTime, today, clock.getZone()));
	}
}
