package org.freeplane.features.map.mindmapmode;

import java.util.List;

import org.freeplane.core.extension.IExtension;
import org.freeplane.features.map.NodeModel;

public interface NodeDeletionInterceptor extends IExtension {
	void interceptDeletion(List<NodeModel> nodes, Runnable deletion);
}
