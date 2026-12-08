package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.ViewState;

public final class HistoryDates {
	public enum Check {
		OK, UNCHANGED, IN_THE_FUTURE, ALREADY_EXISTS
	}

	private final Board board;
	private final Clock clock;

	public HistoryDates(Board board, Clock clock) {
		this.board = board;
		this.clock = clock;
	}

	public Check check(LocalDate from, LocalDate to) {
		if (to.equals(from))
			return Check.UNCHANGED;
		if (to.isAfter(LocalDate.now(clock)))
			return Check.IN_THE_FUTURE;
		if (board.records().historyDates().contains(to))
			return Check.ALREADY_EXISTS;
		return Check.OK;
	}

	public void rename(LocalDate from, LocalDate to) {
		if (!board.records().historyDates().contains(from))
			throw new IllegalStateException("no history for " + from);
		Check check = check(from, to);
		if (check != Check.OK)
			throw new IllegalStateException("can't rename " + from + " to " + to + ": " + check);
		board.records().renameHistoryDate(from, to);
		ViewState view = board.viewState();
		if (view.expandedDates().remove(from))
			view.expandedDates().add(to);
		view.expandedYears().add(Year.from(to));
		view.expandedMonths().add(YearMonth.from(to));
	}
}
