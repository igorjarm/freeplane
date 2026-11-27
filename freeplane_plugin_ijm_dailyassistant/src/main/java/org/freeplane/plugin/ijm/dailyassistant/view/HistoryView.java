package org.freeplane.plugin.ijm.dailyassistant.view;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.freeplane.plugin.ijm.dailyassistant.model.Records;

public final class HistoryView {
	private HistoryView() {
	}

	public static Map<Year, Map<YearMonth, List<LocalDate>>> of(Records records) {
		Map<Year, Map<YearMonth, List<LocalDate>>> years = new LinkedHashMap<>();
		for (LocalDate date : records.historyDates())
			years.computeIfAbsent(Year.from(date), year -> new LinkedHashMap<>())
					.computeIfAbsent(YearMonth.from(date), month -> new ArrayList<>())
					.add(date);
		return years;
	}
}
