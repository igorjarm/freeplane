package org.freeplane.plugin.ijm.dailyassistant.action;

import static org.assertj.core.api.Assertions.assertThat;

import org.freeplane.plugin.ijm.dailyassistant.model.PauseReason;
import org.junit.Test;

public class AlertsTest extends ActionTestBase {

	@Test
	public void asksToStartWorkWhenNothingIsActiveOrUrgent() {
		pending("a");
		assertThat(Alerts.of(board)).containsExactly(Alert.START_WORK);

		work.start("a");

		assertThat(Alerts.of(board)).isEmpty();
	}

	@Test
	public void waitingUrgentItemTakesPrecedenceOverStartingWork() {
		pending("a");
		urgent("u");
		assertThat(Alerts.of(board)).containsExactly(Alert.URGENT);

		work.start("a");

		assertThat(Alerts.of(board)).containsExactly(Alert.URGENT);
	}

	@Test
	public void interruptedUrgentItemStillAlerts() {
		pending("a");
		urgent("u");
		work.start("u");
		work.stop("u");
		assertThat(Alerts.of(board)).containsExactly(Alert.URGENT);

		work.start("a");

		assertThat(Alerts.of(board)).containsExactly(Alert.URGENT);
	}

	@Test
	public void workingOnUrgentItemSilencesTheOtherUrgentOnes() {
		urgent("u");
		urgent("v");

		work.start("u");

		assertThat(Alerts.of(board)).isEmpty();
	}

	@Test
	public void pausedTakesPrecedenceOverUrgent() {
		pending("a");
		urgent("u");
		work.start("a");

		work.pause("a", PauseReason.LUNCH, null);

		assertThat(Alerts.of(board)).containsExactly(Alert.PAUSED);
	}

	@Test
	public void urgentItemThatCannotBeWorkedOnDoesNotAlert() {
		urgent("blocked");
		urgent("undetermined");
		urgent("done");
		urgent("irrelevant");
		work.block("blocked");
		work.undetermine("undetermined");
		work.finish("done");
		work.markIrrelevant("irrelevant");

		assertThat(Alerts.of(board)).containsExactly(Alert.START_WORK);
	}
}
