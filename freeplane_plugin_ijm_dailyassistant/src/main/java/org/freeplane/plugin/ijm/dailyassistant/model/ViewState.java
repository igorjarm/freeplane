package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;

public final class ViewState {
	private final Set<Section> collapsedSections = EnumSet.of(Section.BOOKMARKS, Section.BACKLOG);
	private final Set<Year> expandedYears = new TreeSet<>();
	private final Set<YearMonth> expandedMonths = new TreeSet<>();
	private final Set<LocalDate> expandedDates = new TreeSet<>();

	ViewState(LocalDate today) {
		expandedYears.add(Year.from(today));
		expandedMonths.add(YearMonth.from(today));
	}

	public Set<Section> collapsedSections() {
		return collapsedSections;
	}

	public Set<Year> expandedYears() {
		return expandedYears;
	}

	public Set<YearMonth> expandedMonths() {
		return expandedMonths;
	}

	public Set<LocalDate> expandedDates() {
		return expandedDates;
	}
}
