package org.freeplane.plugin.ijm.dailyassistant.integration;

import java.awt.event.ActionEvent;
import java.util.function.Consumer;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.ui.AFreeplaneAction;
import org.freeplane.core.ui.SelectableAction;
import org.freeplane.core.ui.menubuilders.generic.UserRole;

@SelectableAction(checkOnPopup = true)
final class ShowHighlightsAction extends AFreeplaneAction {
	private static final long serialVersionUID = 1L;
	static final String KEY = "IjmDailyAssistant.toggleHighlights";
	static final String PROPERTY = "ijmDailyAssistantShowHighlights";

	private final transient Consumer<Boolean> changed;

	ShowHighlightsAction(Consumer<Boolean> changed) {
		super(KEY);
		this.changed = changed;
		ResourceController.getResourceController().setDefaultProperty(PROPERTY, "true");
		setSelected();
	}

	static boolean isShown() {
		return ResourceController.getResourceController().getBooleanProperty(PROPERTY);
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		boolean shown = !isShown();
		ResourceController.getResourceController().setProperty(PROPERTY, shown);
		setSelected(shown);
		changed.accept(shown);
	}

	@Override
	public void setSelected() {
		setSelected(isShown());
	}

	@Override
	public void afterMapChange(UserRole userRole) {
		setEnabled(true);
	}
}
