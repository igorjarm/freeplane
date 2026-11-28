package org.freeplane.plugin.ijm.dailyassistant.integration;

import javax.swing.Box;
import javax.swing.JComponent;

import org.freeplane.core.resources.ResourceController;
import org.freeplane.core.ui.components.UITools;
import org.freeplane.core.ui.components.resizer.CollapseableBoxBuilder;
import org.freeplane.core.ui.components.resizer.JResizer.Direction;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.ui.ToggleToolbarAction;
import org.freeplane.features.ui.ViewController;

final class BoardArea {
	private static final String NAME = "/ijm_daily_assistant";
	private static final String TOGGLE_ACTION = "IjmDailyAssistant.toggleBoard";
	private static final String VISIBLE_PROPERTY = "ijmDailyAssistantVisible";
	private static final int DEFAULT_WIDTH = 300;

	static void install(ModeController modeController, JComponent board) {
		setDefaults(ResourceController.getResourceController());
		Box box = new CollapseableBoxBuilder(VISIBLE_PROPERTY).createBox(board, Direction.LEFT);
		modeController.getUserInputListenerFactory().addToolBar(NAME, ViewController.LEFT, box);
		modeController.addAction(new ToggleToolbarAction(TOGGLE_ACTION, NAME));
	}

	private static void setDefaults(ResourceController resources) {
		resources.setDefaultProperty(VISIBLE_PROPERTY, "true");
		resources.setDefaultProperty(VISIBLE_PROPERTY + ".fullscreen", "true");
		resources.setDefaultProperty(VISIBLE_PROPERTY + ".size",
				Integer.toString(Math.round(DEFAULT_WIDTH * UITools.FONT_SCALE_FACTOR)));
	}
}
