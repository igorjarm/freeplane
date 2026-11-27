package org.freeplane.features.map;

import org.freeplane.core.extension.IExtension;

public interface MapClosingListener extends IExtension {
	void beforeMapClosing(MapModel map);
}
