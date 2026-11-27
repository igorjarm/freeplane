package org.freeplane.plugin.ijm.dailyassistant.action;

import org.freeplane.plugin.ijm.dailyassistant.model.Status;
import org.freeplane.plugin.ijm.dailyassistant.model.WorkRecord;

public interface RecordFactory {
	WorkRecord recordOf(String nodeId, Status status, boolean urgent);
}
