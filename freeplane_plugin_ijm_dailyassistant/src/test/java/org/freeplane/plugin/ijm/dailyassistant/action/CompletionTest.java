package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;

public class CompletionTest extends ActionTestBase {
	private final FakeTree tree = new FakeTree();
	private final Completion completion = new Completion(board, clock, tree);

	@Test
	public void finishedNodeWithoutLiveItemCanBeCompleted() {
		tree.add("a", "root");
		finish("a");

		assertThat(completion.canComplete("a")).isTrue();
	}

	@Test
	public void unfinishedNodeCannotBeCompleted() {
		tree.add("a", "root");
		pending("a");

		assertThat(completion.canComplete("a")).isFalse();
	}

	@Test
	public void rootAndMissingNodesCannotBeCompleted() {
		tree.add("root", null);
		board.nodeEntries().setStatus("root", org.freeplane.plugin.ijm.dailyassistant.model.Status.DONE);
		board.nodeEntries().setStatus("ghost", org.freeplane.plugin.ijm.dailyassistant.model.Status.DONE);

		assertThat(completion.canComplete("root")).isFalse();
		assertThat(completion.canComplete("ghost")).isFalse();
	}

	@Test
	public void unfinishedDescendantBlocksCompletion() {
		tree.add("a", "root");
		tree.add("child", "a");
		finish("a");
		pending("child");

		assertThat(completion.canComplete("a")).isFalse();
	}

	@Test
	public void descendantWithoutStatusOrFinishedDoesNotBlock() {
		tree.add("a", "root");
		tree.add("child", "a");
		tree.add("grandchild", "child");
		pending("child", "grandchild");
		work.finish("child");
		work.finish("grandchild");
		finish("a");

		assertThat(completion.canComplete("a")).isTrue();
	}

	@Test
	public void insideCompletedContainerCannotBeCompleted() {
		tree.add("a", "root");
		tree.inside.add("a");
		finish("a");

		assertThat(completion.canComplete("a")).isFalse();
	}

	@Test
	public void completedNodeCannotBeCompletedAgainButCanBeUncompleted() {
		tree.add("a", "root");
		tree.add("root", null);
		finish("a");

		completion.markCompleted("a", "root");

		assertThat(completion.canComplete("a")).isFalse();
		assertThat(completion.canUncomplete("a")).isTrue();
		assertThat(completion.originalParentOf("a")).contains("root");
	}

	@Test
	public void uncompleteNeedsTheOriginalParent() {
		tree.add("a", "root");
		finish("a");
		completion.markCompleted("a", "gone");

		assertThat(completion.canUncomplete("a")).isFalse();
	}

	@Test
	public void markingUncompletedForgetsTheOriginalParent() {
		completion.markCompleted("a", "root");
		completion.markUncompleted("a");

		assertThat(board.completedNodes().isCompleted("a")).isFalse();
	}

	@Test
	public void onlyTopmostFinishedNodesAreCompletedAtNewDay() {
		tree.add("parent", "root");
		tree.add("child", "parent");
		tree.add("other", "root");
		finish("child");
		finish("parent");
		finish("other");

		assertThat(completion.nodesToComplete(Arrays.asList("child", "parent", "other", "child")))
				.containsExactly("parent", "other");
	}

	@Test
	public void reopenedNodeIsNotCompleted() {
		tree.add("a", "root");
		finish("a");
		work.reopen("a");

		assertThat(completion.nodesToComplete(Arrays.asList("a"))).isEmpty();
	}

	@Test
	public void finishedNodeKeptBecauseOfUnfinishedDescendantIsReported() {
		tree.add("a", "root");
		tree.add("child", "a");
		finish("a");
		pending("child");

		assertThat(completion.finishedButKept(Arrays.asList("a"))).containsExactly("a");
	}

	@Test
	public void dateIsTodayWithoutFinishRecord() {
		assertThat(completion.dateOf("a")).isEqualTo(LocalDate.of(2026, 11, 27));
	}

	@Test
	public void dateIsTodayForFinishRecordOnTopList() {
		finish("a");

		assertThat(completion.dateOf("a")).isEqualTo(LocalDate.of(2026, 11, 27));
	}

	@Test
	public void dateIsTheLatestHistoryDateOfTheFinishRecord() {
		finish("a");
		newDay.run(LocalDate.of(2026, 11, 20));
		hours(24 * 3);

		assertThat(completion.dateOf("a")).isEqualTo(LocalDate.of(2026, 11, 20));
	}

	private void finish(String nodeId) {
		pending(nodeId);
		work.start(nodeId);
		work.finish(nodeId);
	}

	private static final class FakeTree implements CompletionTree {
		private final Map<String, String> parents = new HashMap<>();
		private final Set<String> inside = new HashSet<>();

		void add(String nodeId, String parentId) {
			parents.put(nodeId, parentId);
		}

		@Override
		public boolean exists(String nodeId) {
			return parents.containsKey(nodeId);
		}

		@Override
		public Optional<String> parentIdOf(String nodeId) {
			return Optional.ofNullable(parents.get(nodeId));
		}

		@Override
		public List<String> descendantIdsOf(String nodeId) {
			List<String> result = new ArrayList<>();
			parents.forEach((child, parent) -> {
				if (nodeId.equals(parent)) {
					result.add(child);
					result.addAll(descendantIdsOf(child));
				}
			});
			return result;
		}

		@Override
		public boolean isInsideCompletedContainer(String nodeId) {
			return inside.contains(nodeId);
		}
	}
}
