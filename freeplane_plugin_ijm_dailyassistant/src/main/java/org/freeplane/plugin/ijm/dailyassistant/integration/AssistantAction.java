package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.event.ActionEvent;
import java.util.function.BooleanSupplier;

import org.freeplane.core.ui.AFreeplaneAction;
import org.freeplane.core.ui.menubuilders.generic.UserRole;

final class AssistantAction extends AFreeplaneAction {
	private static final long serialVersionUID = 1L;

	private final transient BooleanSupplier availability;
	private final transient Runnable command;

	AssistantAction(String key, BooleanSupplier availability, Runnable command) {
		super(key);
		this.availability = availability;
		this.command = command;
		setEnabled(false);
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		if (availability.getAsBoolean())
			command.run();
		refresh();
	}

	@Override
	public void afterMapChange(UserRole userRole) {
		refresh();
	}

	void refresh() {
		setEnabled(availability.getAsBoolean());
	}
}
