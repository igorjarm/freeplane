package org.freeplane.plugin.ijm.dailyassistant.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;

import org.freeplane.plugin.ijm.dailyassistant.action.Alert;
import org.junit.Test;

public class PaneAlertsTest {
	@Test
	public void assignsEachAlertToItsSubpane() {
		assertThat(PaneAlerts.ofWork(EnumSet.of(Alert.START_WORK, Alert.URGENT))).contains(Alert.START_WORK);
		assertThat(PaneAlerts.ofWork(EnumSet.of(Alert.PAUSED))).contains(Alert.PAUSED);
		assertThat(PaneAlerts.ofWork(EnumSet.of(Alert.URGENT))).isEmpty();
		assertThat(PaneAlerts.ofUrgent(EnumSet.of(Alert.PAUSED, Alert.URGENT))).contains(Alert.URGENT);
		assertThat(PaneAlerts.ofUrgent(EnumSet.noneOf(Alert.class))).isEmpty();
	}
}
