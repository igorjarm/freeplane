package org.freeplane.plugin.ijm.dailyassistant.action;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public final class Completion {
	private static final Set<Status> UNFINISHED = EnumSet.of(Status.TODO, Status.IN_PROGRESS, Status.BLOCKED, Status.TBD);

	private final Board board;
	private final Clock clock;
	private final CompletionTree tree;

	public Completion(Board board, Clock clock, CompletionTree tree) {
		this.board = board;
		this.clock = clock;
		this.tree = tree;
	}

	public boolean canComplete(String nodeId) {
		return tree.exists(nodeId)
				&& tree.parentIdOf(nodeId).isPresent()
				&& isFinished(nodeId)
				&& !board.completedNodes().isCompleted(nodeId)
				&& !board.liveItems().find(nodeId).isPresent()
				&& !tree.isInsideCompletedContainer(nodeId)
				&& tree.descendantIdsOf(nodeId).stream().noneMatch(this::isUnfinishedWork);
	}

	public boolean canUncomplete(String nodeId) {
		return board.completedNodes().originalParentOf(nodeId).filter(tree::exists).isPresent();
	}

	public List<String> nodesToComplete(Collection<String> recordedNodeIds) {
		Set<String> candidates = new LinkedHashSet<>();
		for (String nodeId : recordedNodeIds)
			if (canComplete(nodeId))
				candidates.add(nodeId);
		List<String> topmost = new ArrayList<>();
		for (String nodeId : candidates)
			if (!hasAncestorIn(nodeId, candidates))
				topmost.add(nodeId);
		return topmost;
	}

	public List<String> finishedButKept(Collection<String> recordedNodeIds) {
		List<String> kept = new ArrayList<>();
		for (String nodeId : new LinkedHashSet<>(recordedNodeIds))
			if (tree.exists(nodeId) && isFinished(nodeId) && !board.completedNodes().isCompleted(nodeId)
					&& !canComplete(nodeId))
				kept.add(nodeId);
		return kept;
	}

	public LocalDate dateOf(String nodeId) {
		if (board.records().topList().stream().anyMatch(record -> isFinishRecordOf(record, nodeId)))
			return LocalDate.now(clock);
		List<LocalDate> dates = board.records().historyDates();
		for (int i = dates.size() - 1; i >= 0; i--)
			if (board.records().historyOf(dates.get(i)).stream().anyMatch(record -> isFinishRecordOf(record, nodeId)))
				return dates.get(i);
		return LocalDate.now(clock);
	}

	public void markCompleted(String nodeId, String originalParentId) {
		Actions.markActionDate(board, clock);
		board.completedNodes().add(nodeId, originalParentId);
	}

	public void markUncompleted(String nodeId) {
		Actions.markActionDate(board, clock);
		board.completedNodes().remove(nodeId);
	}

	public Optional<String> originalParentOf(String nodeId) {
		return board.completedNodes().originalParentOf(nodeId);
	}

	private boolean hasAncestorIn(String nodeId, Set<String> candidates) {
		Optional<String> parent = tree.parentIdOf(nodeId);
		while (parent.isPresent()) {
			if (candidates.contains(parent.get()))
				return true;
			parent = tree.parentIdOf(parent.get());
		}
		return false;
	}

	private boolean isFinishRecordOf(WorkRecord record, String nodeId) {
		return record.nodeId().equals(nodeId) && (record.status() == Status.DONE || record.status() == Status.IRRELEVANT);
	}

	private boolean isFinished(String nodeId) {
		Status status = statusOf(nodeId);
		return status == Status.DONE || status == Status.IRRELEVANT;
	}

	private boolean isUnfinishedWork(String nodeId) {
		return board.liveItems().find(nodeId).isPresent() || UNFINISHED.contains(statusOf(nodeId));
	}

	private Status statusOf(String nodeId) {
		return board.nodeEntries().find(nodeId).flatMap(NodeEntry::status).orElse(null);
	}
}
