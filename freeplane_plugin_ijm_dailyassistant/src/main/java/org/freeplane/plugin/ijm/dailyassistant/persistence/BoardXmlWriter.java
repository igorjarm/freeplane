package org.freeplane.plugin.ijm.dailyassistant.persistence;

import static org.freeplane.plugin.ijm.dailyassistant.persistence.BoardFormat.*;

import java.time.LocalDate;
import java.util.List;

import org.freeplane.n3.nanoxml.XMLElement;
import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItems;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.TimeLogEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.ViewState;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

class BoardXmlWriter {
	XMLElement write(Board board) {
		XMLElement element = new XMLElement(BOARD);
		element.setAttribute(FORMAT_VERSION, Integer.toString(VERSION));
		board.lastActionDate().ifPresent(date -> element.setAttribute(LAST_ACTION_DATE, date.toString()));
		board.liveItems().activeNodeId().ifPresent(nodeId -> element.setAttribute(ACTIVE, nodeId));
		if (board.liveItems().isPaused())
			element.setAttribute(PAUSED, Boolean.TRUE.toString());
		writeNodeEntries(board, child(element, NODE_ENTRIES));
		writeLiveItems(board.liveItems(), element);
		writeRecords(board.records().topList(), child(element, TOP_LIST));
		writeHistory(board, child(element, HISTORY));
		writeCompletedNodes(board, child(element, COMPLETED_NODES));
		writeBookmarks(board, child(element, BOOKMARKS));
		writeTimeLog(board.timeLog(), child(element, TIME_LOG));
		writeViewState(board.viewState(), child(element, VIEW_STATE));
		return element;
	}

	private void writeNodeEntries(Board board, XMLElement parent) {
		for (NodeEntry entry : board.nodeEntries().all()) {
			XMLElement element = child(parent, NODE_ENTRY);
			element.setAttribute(NODE_ID, entry.nodeId());
			entry.status().ifPresent(status -> element.setAttribute(STATUS, status.name()));
			entry.statusBeforeBlock().ifPresent(status -> element.setAttribute(STATUS_BEFORE_BLOCK, status.name()));
			entry.urgentSince().ifPresent(time -> element.setAttribute(URGENT_SINCE, time.toString()));
		}
	}

	private void writeLiveItems(LiveItems liveItems, XMLElement parent) {
		writePlace(liveItems, Place.BACKLOG, child(parent, BACKLOG));
		writePlace(liveItems, Place.PENDING, child(parent, PENDING));
		writePlace(liveItems, Place.RECURRING, child(parent, RECURRING));
		writePlace(liveItems, Place.BOTTOM_LIST, child(parent, BOTTOM_LIST));
		XMLElement withoutPlace = child(parent, WITHOUT_PLACE);
		liveItems.all().stream()
				.filter(item -> !liveItems.placeOf(item.nodeId()).isPresent())
				.forEach(item -> writeLiveItem(item, withoutPlace));
	}

	private void writePlace(LiveItems liveItems, Place place, XMLElement parent) {
		liveItems.in(place).forEach(nodeId -> writeLiveItem(liveItems.find(nodeId).get(), parent));
	}

	private void writeLiveItem(LiveItem item, XMLElement parent) {
		XMLElement element = child(parent, LIVE_ITEM);
		element.setAttribute(NODE_ID, item.nodeId());
		element.setAttribute(STARTED, Boolean.toString(item.isStarted()));
		element.setAttribute(CREATED_AS_URGENT, Boolean.toString(item.isCreatedAsUrgent()));
	}

	private void writeHistory(Board board, XMLElement parent) {
		for (LocalDate date : board.records().historyDates()) {
			XMLElement day = child(parent, DAY);
			day.setAttribute(DATE, date.toString());
			writeRecords(board.records().historyOf(date), day);
		}
	}

	private void writeRecords(List<WorkRecord> records, XMLElement parent) {
		for (WorkRecord record : records) {
			XMLElement element = child(parent, RECORD);
			element.setAttribute(NODE_ID, record.nodeId());
			element.setAttribute(TITLE, record.title());
			element.setAttribute(STATUS, record.status().name());
			element.setAttribute(URGENT, Boolean.toString(record.isUrgent()));
			if (!record.hasSession())
				element.setAttribute(WITHOUT_SESSION, Boolean.TRUE.toString());
			record.sessionStart().ifPresent(start -> element.setAttribute(SESSION_START, start.toString()));
			record.workTime().ifPresent(work -> element.setAttribute(WORK_SECONDS, Long.toString(work.getSeconds())));
			record.backgroundColor().ifPresent(color -> element.setAttribute(BACKGROUND_COLOR, color));
			record.textColor().ifPresent(color -> element.setAttribute(TEXT_COLOR, color));
			record.icons().forEach(icon -> child(element, ICON).setAttribute(NAME, icon));
		}
	}

	private void writeCompletedNodes(Board board, XMLElement parent) {
		board.completedNodes().all().forEach((nodeId, originalParentId) -> {
			XMLElement element = child(parent, COMPLETED_NODE);
			element.setAttribute(NODE_ID, nodeId);
			element.setAttribute(ORIGINAL_PARENT_ID, originalParentId);
		});
	}

	private void writeBookmarks(Board board, XMLElement parent) {
		board.bookmarks().all().forEach(nodeId -> child(parent, BOOKMARK).setAttribute(NODE_ID, nodeId));
	}

	private void writeTimeLog(List<TimeLogEntry> entries, XMLElement parent) {
		for (TimeLogEntry entry : entries) {
			XMLElement element = child(parent, entry.pauseReason().isPresent() ? PAUSE : WORK);
			element.setAttribute(NODE_ID, entry.nodeId());
			element.setAttribute(START, entry.start().toString());
			entry.end().ifPresent(time -> element.setAttribute(END, time.toString()));
			entry.pauseReason().ifPresent(reason -> element.setAttribute(REASON, reason));
			entry.pauseNote().ifPresent(note -> element.setAttribute(NOTE, note));
		}
	}

	private void writeViewState(ViewState viewState, XMLElement parent) {
		viewState.collapsedSections().forEach(value -> writeValue(parent, COLLAPSED_SECTION, value.name()));
		viewState.expandedYears().forEach(value -> writeValue(parent, EXPANDED_YEAR, value.toString()));
		viewState.expandedMonths().forEach(value -> writeValue(parent, EXPANDED_MONTH, value.toString()));
		viewState.expandedDates().forEach(value -> writeValue(parent, EXPANDED_DATE, value.toString()));
	}

	private void writeValue(XMLElement parent, String name, String value) {
		child(parent, name).setAttribute(VALUE, value);
	}

	private XMLElement child(XMLElement parent, String name) {
		XMLElement element = new XMLElement(name);
		parent.addChild(element);
		return element;
	}
}
