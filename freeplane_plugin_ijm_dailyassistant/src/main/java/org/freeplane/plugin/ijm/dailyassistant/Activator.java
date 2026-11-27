package org.freeplane.plugin.ijm.dailyassistant;

import java.time.Clock;
import java.util.Hashtable;

import org.freeplane.features.map.MapController;
import org.freeplane.features.mode.ModeController;
import org.freeplane.features.mode.mindmapmode.MModeController;
import org.freeplane.main.application.CommandLineOptions;
import org.freeplane.main.osgi.IModeControllerExtensionProvider;
import org.freeplane.plugin.ijm.dailyassistant.integration.Assistant;
import org.freeplane.plugin.ijm.dailyassistant.persistence.BoardPersistence;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;

public class Activator implements BundleActivator {

	@Override
	public void start(BundleContext context) {
		Hashtable<String, String[]> properties = new Hashtable<>();
		properties.put("mode", new String[] { MModeController.MODENAME });
		context.registerService(IModeControllerExtensionProvider.class.getName(),
				new IModeControllerExtensionProvider() {
					@Override
					public void installExtension(ModeController modeController, CommandLineOptions options) {
						MapController mapController = modeController.getMapController();
						Clock clock = Clock.systemDefaultZone();
						new BoardPersistence(clock)
								.register(mapController.getReadManager(), mapController.getWriteManager());
						new Assistant(modeController, clock).install();
					}
				}, properties);
	}

	@Override
	public void stop(BundleContext context) {
	}
}
