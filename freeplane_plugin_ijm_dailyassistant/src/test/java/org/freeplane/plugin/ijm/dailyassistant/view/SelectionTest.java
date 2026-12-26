package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.util.Collections;
import java.util.Optional;

import org.freeplane.plugin.ijm.dailyassistant.model.Board;
import org.freeplane.plugin.ijm.dailyassistant.model.LiveItem;
import org.freeplane.plugin.ijm.dailyassistant.model.Place;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;
import org.junit.Test;

public class SelectionTest {
	private final Board board = new Board(Clock.systemUTC());

	private BoardView view() {
		return BoardView.of(board,
				id -> Optional.of(new ItemView(id, id, Collections.emptyList(), null, null, false)));
	}

	@Test
	public void followsALiveItemToItsNewPlace() {
		board.liveItems().add(new LiveItem("a", false, false), Place.PENDING, 0);
		ItemRef selected = ItemRef.live(Area.PENDING, "a");
		assertThat(Selection.follow(selected, view())).contains(selected);

		board.liveItems().activate("a");
		assertThat(Selection.follow(selected, view())).contains(ItemRef.live(Area.EXECUTION, "a"));

		board.liveItems().deactivate();
		board.liveItems().remove("a");
		assertThat(Selection.follow(selected, view())).isEmpty();
	}

	@Test
	public void aSelectedBookmarkStaysUntilItIsRemovedAndNeverTurnsIntoALiveItem() {
		board.liveItems().add(new LiveItem("a", false, false), Place.PENDING, 0);
		board.bookmarks().add("a");
		ItemRef selected = ItemRef.live(Area.BOOKMARKS, "a");
		assertThat(Selection.follow(selected, view())).contains(selected);

		board.bookmarks().remove("a");

		assertThat(Selection.follow(selected, view())).isEmpty();
	}

	@Test
	public void keepsARecordOnlyAtItsPosition() {
		board.records().addToTopList(new WorkRecord("a", "a", Status.DONE, false, Collections.emptyList(), null, null));

		assertThat(Selection.follow(ItemRef.record(Area.TOP_LIST, "a", 0), view())).isPresent();
		assertThat(Selection.follow(ItemRef.record(Area.TOP_LIST, "a", 1), view())).isEmpty();
	}
}
