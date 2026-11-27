package org.freeplane.plugin.ijm.dailyassistant.appearance;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.freeplane.plugin.ijm.dailyassistant.model.NodeEntry;
import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.junit.Test;

public class AppearanceTest {
	private static Appearance of(Status status, Status beforeBlock, boolean urgent) {
		return Appearance.of(new NodeEntry("a", status, beforeBlock, urgent ? Instant.EPOCH : null)).get();
	}

	@Test
	public void colorsFollowStatusAndUrgency() {
		assertThat(of(Status.TODO, null, false).backgroundColor()).contains("#ffcccc");
		assertThat(of(Status.TODO, null, true).backgroundColor()).contains("#ff0000");
		assertThat(of(Status.DONE, null, false).textColor()).contains("#aaaaaa");
		assertThat(of(Status.DONE, null, true).textColor()).contains("#000000");
		assertThat(of(Status.INFORMATION, null, true).textColor()).contains("#ffffff");
	}

	@Test
	public void everyStatusHasAnAppearance() {
		for (Status status : Status.values())
			assertThat(of(status, null, false)).isNotNull();
	}

	@Test
	public void blockedKeepsThePreviousColorAndAddsTheStopSign() {
		Appearance blocked = of(Status.BLOCKED, Status.IN_PROGRESS, true);

		assertThat(blocked.backgroundColor()).contains("#ffff00");
		assertThat(blocked.isBlocked()).isTrue();
		assertThat(of(Status.TODO, null, false).isBlocked()).isFalse();
	}

	@Test
	public void nodeWithoutStatusKeepsItsLook() {
		assertThat(Appearance.of(new NodeEntry("a", null, null, Instant.EPOCH))).isEmpty();
	}
}
