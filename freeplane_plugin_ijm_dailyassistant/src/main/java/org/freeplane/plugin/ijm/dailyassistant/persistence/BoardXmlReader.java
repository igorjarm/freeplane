package org.freeplane.plugin.ijm.dailyassistant.persistence;

import static org.freeplane.plugin.ijm.dailyassistant.persistence.BoardFormat.*;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.freeplane.n3.nanoxml.XMLElement;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Section;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.ViewState;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

class BoardXmlReader {
	private final Clock clock;

	BoardXmlReader(Clock clock) {
		this.clock = clock;
	}

	Board read(XMLElement element) {
		String version = required(element, FORMAT_VERSION);
		if (!Integer.toString(VERSION).equals(version))
			throw new IllegalArgumentException("unsupported board format version " + version);
		Board board = new Board(clock);
		optional(element, LAST_ACTION_DATE, LocalDate::parse).ifPresent(board::setLastActionDate);
		readNodeEntries(board, section(element, NODE_ENTRIES));
		readLiveItems(board, element);
		readActiveItem(board, element);
		children(section(element, TOP_LIST), RECORD)
				.forEach(record -> board.records().addToTopList(readRecord(record)));
		readHistory(board, section(element, HISTORY));
		readCompletedNodes(board, element);
		boolean hasBookmarks = element.getFirstChildNamed(BOOKMARKS) != null;
		if (hasBookmarks)
			children(section(element, BOOKMARKS), BOOKMARK).forEach(bookmark -> board.bookmarks().add(required(bookmark, NODE_ID)));
		section(element, TIME_LOG).getChildren()
				.forEach(entry -> board.addTimeLogEntry(readTimeLogEntry(entry)));
		readViewState(board.viewState(), section(element, VIEW_STATE));
		if (!hasBookmarks)
			board.viewState().collapsedSections().add(Section.BOOKMARKS);
		return board;
	}

	private void readCompletedNodes(Board board, XMLElement element) {
		if (element.getFirstChildNamed(COMPLETED_NODES) == null)
			return;
		for (XMLElement completed : children(section(element, COMPLETED_NODES), COMPLETED_NODE))
			board.completedNodes().add(required(completed, NODE_ID), required(completed, ORIGINAL_PARENT_ID));
	}

	private void readNodeEntries(Board board, XMLElement parent) {
		for (XMLElement element : children(parent, NODE_ENTRY)) {
			board.nodeEntries().restore(new NodeEntry(required(element, NODE_ID),
					optional(element, STATUS, Status::valueOf).orElse(null),
					optional(element, STATUS_BEFORE_BLOCK, Status::valueOf).orElse(null),
					optional(element, URGENT_SINCE, Instant::parse).orElse(null)));
		}
	}

	private void readLiveItems(Board board, XMLElement element) {
		readPlace(board, Place.BACKLOG, section(element, BACKLOG));
		readPlace(board, Place.PENDING, section(element, PENDING));
		if (element.getFirstChildNamed(RECURRING) != null)
			readPlace(board, Place.RECURRING, section(element, RECURRING));
		readPlace(board, Place.BOTTOM_LIST, section(element, BOTTOM_LIST));
		children(section(element, WITHOUT_PLACE), LIVE_ITEM)
				.forEach(item -> board.liveItems().addWithoutPlace(readLiveItem(item)));
	}

	private void readPlace(Board board, Place place, XMLElement parent) {
		for (XMLElement element : children(parent, LIVE_ITEM)) {
			String nodeId = required(element, NODE_ID);
			int index = board.liveItems().in(place).size();
			if (place == Place.BOTTOM_LIST && board.liveItems().isRecurring(nodeId))
				board.liveItems().addBottomListPlaceOfRecurring(nodeId, index);
			else
				board.liveItems().add(readLiveItem(element), place, index);
		}
	}

	private LiveItem readLiveItem(XMLElement element) {
		return new LiveItem(required(element, NODE_ID), readBoolean(element, STARTED),
				readBoolean(element, CREATED_AS_URGENT));
	}

	private void readActiveItem(Board board, XMLElement element) {
		String activeNodeId = element.getAttribute(ACTIVE, null);
		if (activeNodeId == null)
			return;
		board.liveItems().activate(activeNodeId);
		if (Boolean.parseBoolean(element.getAttribute(PAUSED, null)))
			board.liveItems().pause();
	}

	private void readHistory(Board board, XMLElement parent) {
		for (XMLElement day : children(parent, DAY)) {
			LocalDate date = LocalDate.parse(required(day, DATE));
			children(day, RECORD).forEach(record -> board.records().addToHistory(date, readRecord(record)));
		}
	}

	private WorkRecord readRecord(XMLElement element) {
		List<String> icons = new ArrayList<>();
		children(element, ICON).forEach(icon -> icons.add(required(icon, NAME)));
		WorkRecord record = new WorkRecord(required(element, NODE_ID), required(element, TITLE),
				Status.valueOf(required(element, STATUS)), readBoolean(element, URGENT), icons,
				element.getAttribute(BACKGROUND_COLOR, null), element.getAttribute(TEXT_COLOR, null));
		if (Boolean.parseBoolean(element.getAttribute(WITHOUT_SESSION, null)))
			return record.withoutSession();
		Optional<Instant> start = optional(element, SESSION_START, Instant::parse);
		Optional<Duration> work = optional(element, WORK_SECONDS, seconds -> Duration.ofSeconds(Long.parseLong(seconds)));
		return start.isPresent() && work.isPresent() ? record.withSession(start.get(), work.get()) : record;
	}

	private TimeLogEntry readTimeLogEntry(XMLElement element) {
		String nodeId = required(element, NODE_ID);
		Instant start = Instant.parse(required(element, START));
		Instant end = optional(element, END, Instant::parse).orElse(null);
		if (WORK.equals(element.getName()))
			return TimeLogEntry.work(nodeId, start, end);
		if (PAUSE.equals(element.getName()))
			return TimeLogEntry.pause(nodeId, start, end, required(element, REASON),
					element.getAttribute(NOTE, null));
		throw new IllegalArgumentException("unknown time log entry " + element.getName());
	}

	private void readViewState(ViewState viewState, XMLElement parent) {
		viewState.collapsedSections().clear();
		viewState.expandedYears().clear();
		viewState.expandedMonths().clear();
		viewState.expandedDates().clear();
		children(parent, COLLAPSED_SECTION)
				.forEach(value -> viewState.collapsedSections().add(Section.valueOf(required(value, VALUE))));
		children(parent, EXPANDED_YEAR)
				.forEach(value -> viewState.expandedYears().add(Year.parse(required(value, VALUE))));
		children(parent, EXPANDED_MONTH)
				.forEach(value -> viewState.expandedMonths().add(YearMonth.parse(required(value, VALUE))));
		children(parent, EXPANDED_DATE)
				.forEach(value -> viewState.expandedDates().add(LocalDate.parse(required(value, VALUE))));
	}

	private static XMLElement section(XMLElement parent, String name) {
		XMLElement element = parent.getFirstChildNamed(name);
		if (element == null)
			throw new IllegalArgumentException("missing element " + name);
		return element;
	}

	private static List<XMLElement> children(XMLElement parent, String name) {
		return parent.getChildrenNamed(name);
	}

	private static String required(XMLElement element, String name) {
		String value = element.getAttribute(name, null);
		if (value == null)
			throw new IllegalArgumentException("missing attribute " + name + " in " + element.getName());
		return value;
	}

	private static boolean readBoolean(XMLElement element, String name) {
		return Boolean.parseBoolean(required(element, name));
	}

	private static <T> Optional<T> optional(XMLElement element, String name, Function<String, T> parser) {
		return Optional.ofNullable(element.getAttribute(name, null)).map(parser);
	}
}
