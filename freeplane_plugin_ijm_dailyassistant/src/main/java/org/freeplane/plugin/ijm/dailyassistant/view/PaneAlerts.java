package org.freeplane.plugin.ijm.dailyassistant.view;

import java.util.Optional;
import java.util.Set;

import org.freeplane.plugin.ijm.dailyassistant.action.Alert;

public final class PaneAlerts {
	private PaneAlerts() {
	}

	public static Optional<Alert> ofWork(Set<Alert> alerts) {
		if (alerts.contains(Alert.PAUSED))
			return Optional.of(Alert.PAUSED);
		return Optional.of(Alert.START_WORK).filter(alerts::contains);
	}

	public static Optional<Alert> ofUrgent(Set<Alert> alerts) {
		return Optional.of(Alert.URGENT).filter(alerts::contains);
	}
}
