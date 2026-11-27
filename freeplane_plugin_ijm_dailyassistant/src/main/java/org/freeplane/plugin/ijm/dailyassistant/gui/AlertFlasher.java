package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.Color;
import java.awt.event.HierarchyEvent;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import javax.swing.JComponent;
import javax.swing.Timer;

import org.freeplane.core.util.TextUtils;
import org.freeplane.plugin.ijm.dailyassistant.action.Alert;
import org.freeplane.plugin.ijm.dailyassistant.view.PaneAlerts;

class AlertFlasher {
	private static final int INTERVAL_MILLISECONDS = 1000;
	private static final Color MAGENTA = new Color(0xff00ff);
	private static final Color BLUE = new Color(0x6d9eeb);

	private final JComponent shownIn;
	private final SubPane urgentPane;
	private final SubPane workPane;
	private final Timer timer = new Timer(INTERVAL_MILLISECONDS, event -> toggle());
	private final Set<Alert> alerts = EnumSet.noneOf(Alert.class);
	private boolean highlighted = true;

	AlertFlasher(JComponent shownIn, SubPane urgentPane, SubPane workPane) {
		this.shownIn = shownIn;
		this.urgentPane = urgentPane;
		this.workPane = workPane;
		shownIn.addHierarchyListener(event -> {
			if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0)
				update();
		});
	}

	void show(Set<Alert> shown) {
		alerts.clear();
		alerts.addAll(shown);
		update();
	}

	void update() {
		boolean flashing = !alerts.isEmpty() && shownIn.isShowing();
		if (flashing && !timer.isRunning()) {
			highlighted = true;
			timer.start();
		}
		else if (!flashing)
			timer.stop();
		paint();
	}

	private void toggle() {
		highlighted = !highlighted;
		paint();
	}

	private void paint() {
		paint(urgentPane, PaneAlerts.ofUrgent(alerts));
		paint(workPane, PaneAlerts.ofWork(alerts));
	}

	private void paint(SubPane pane, Optional<Alert> alert) {
		Optional<Alert> visible = alert.filter(any -> highlighted);
		pane.showAlert(visible.map(AlertFlasher::title).orElse(null), visible.map(AlertFlasher::color).orElse(null));
	}

	private static String title(Alert alert) {
		return TextUtils.getText("ijm.dailyassistant.alert." + alert.name().toLowerCase(Locale.ROOT));
	}

	private static Color color(Alert alert) {
		return alert == Alert.PAUSED ? BLUE : MAGENTA;
	}
}
