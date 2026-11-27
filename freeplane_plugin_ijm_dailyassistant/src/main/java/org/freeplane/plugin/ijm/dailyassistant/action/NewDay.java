package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;

public final class NewDay {
	private final Board board;
	private final Clock clock;
	private final WorkSessions sessions;

	public NewDay(Board board, Clock clock, RecordFactory records) {
		this.board = board;
		this.clock = clock;
		this.sessions = new WorkSessions(board, clock, records);
	}

	public boolean isReminderDue() {
		LocalDate today = LocalDate.now(clock);
		return board.lastActionDate().filter(today::isAfter).isPresent();
	}

	public void reminderAsked() {
		Actions.markActionDate(board, clock);
	}

	public Optional<LocalDate> proposedDate() {
		if (board.records().topList().isEmpty() && !board.liveItems().activeNodeId().isPresent())
			return Optional.empty();
		return Optional.of(new ProposedDate(board, clock).date());
	}

	public void run(LocalDate date) {
		if (date == null && proposedDate().isPresent())
			throw new IllegalArgumentException("a date is needed for the top list");
		Actions.markActionDate(board, clock);
		if (board.liveItems().activeNodeId().isPresent())
			sessions.endActive();
		if (!board.records().topList().isEmpty()) {
			expandNewPeriods(date);
			board.records().moveTopListToHistory(date);
		}
		board.liveItems().all().stream()
				.map(LiveItem::nodeId)
				.filter(this::isFinished)
				.forEach(board.liveItems()::remove);
	}

	private void expandNewPeriods(LocalDate date) {
		List<LocalDate> existing = board.records().historyDates();
		if (existing.stream().noneMatch(other -> Year.from(other).equals(Year.from(date))))
			board.viewState().expandedYears().add(Year.from(date));
		if (existing.stream().noneMatch(other -> YearMonth.from(other).equals(YearMonth.from(date))))
			board.viewState().expandedMonths().add(YearMonth.from(date));
	}

	private boolean isFinished(String nodeId) {
		return board.nodeEntries().find(nodeId).flatMap(NodeEntry::status)
				.filter(status -> status == Status.DONE || status == Status.IRRELEVANT)
				.isPresent();
	}
}
