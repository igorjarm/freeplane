package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;

import org.freeplane.plugin.ijm.dailyassistant.model.BoardSnapshot;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class NodeRemovalTest extends ActionTestBase {
	private final NodeRemoval removal = new NodeRemoval(board, clock, recordFactory);

	@Test
	public void deletingTheActiveNodeRecordsItAndForgetsEverythingElse() {
		urgent("a");
		work.start("a");

		removal.delete("a");

		assertThat(items.find("a")).isEmpty();
		assertThat(items.activeNodeId()).isEmpty();
		assertThat(board.nodeEntries().find("a")).isEmpty();
		assertThat(board.records().topList()).extracting(WorkRecord::nodeId).containsExactly("a");
		assertThat(board.timeLog()).allMatch(entry -> entry.end().isPresent());
	}

	@Test
	public void missingNodesAreForgottenWithoutARecord() {
		pending("gone", "kept");
		work.start("gone");

		removal.forgetMissing("kept"::equals);

		assertThat(items.find("gone")).isEmpty();
		assertThat(items.in(Place.PENDING)).containsExactly("kept");
		assertThat(board.records().topList()).isEmpty();
		assertThat(board.timeLog()).allMatch(entry -> entry.end().isPresent());
	}

	@Test
	public void deletingANodeRemovesItsBookmark() {
		board.bookmarks().add("a");
		board.bookmarks().add("b");

		removal.delete("a");

		assertThat(board.bookmarks().all()).containsExactly("b");
	}

	@Test
	public void missingNodesLoseTheirBookmarks() {
		board.bookmarks().add("gone");
		board.bookmarks().add("kept");

		removal.forgetMissing("kept"::equals);

		assertThat(board.bookmarks().all()).containsExactly("kept");
	}

	@Test
	public void snapshotRestoresTheBoardButNotTheViewState() {
		urgent("a");
		pending("b");
		BoardSnapshot before = board.snapshot();
		work.start("a");
		work.finish("a");
		newDay.run(java.time.LocalDate.of(2026, 11, 27));
		board.viewState().collapsedSections().clear();

		board.restore(before);

		assertThat(items.urgent()).containsExactly("a");
		assertThat(items.find("a").get().isStarted()).isFalse();
		assertThat(items.in(Place.PENDING)).containsExactly("b");
		assertThat(board.records().historyDates()).isEmpty();
		assertThat(board.records().topList()).isEmpty();
		assertThat(board.timeLog()).isEmpty();
		assertThat(board.viewState().collapsedSections()).isEmpty();
	}

	@Test
	public void snapshotCanBeRestoredRepeatedly() {
		pending("a");
		BoardSnapshot before = board.snapshot();
		board.restore(before);
		work.start("a");

		board.restore(before);

		assertThat(items.in(Place.PENDING)).containsExactly("a");
		assertThat(items.activeNodeId()).isEmpty();
	}
}
