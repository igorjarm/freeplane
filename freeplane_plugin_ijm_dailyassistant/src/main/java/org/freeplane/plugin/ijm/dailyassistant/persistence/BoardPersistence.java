package org.freeplane.plugin.ijm.dailyassistant.persistence;

import java.io.IOException;
import java.time.Clock;

import org.freeplane.core.extension.IExtension;
import org.freeplane.core.io.IElementDOMHandler;
import org.freeplane.core.io.IExtensionElementWriter;
import org.freeplane.core.io.ITreeWriter;
import org.freeplane.core.io.ReadManager;
import org.freeplane.core.io.WriteManager;
import org.freeplane.core.util.LogUtils;
import org.freeplane.features.map.NodeModel;
import org.freeplane.features.mode.MapExtensions;
import org.freeplane.n3.nanoxml.XMLElement;

public class BoardPersistence implements IElementDOMHandler, IExtensionElementWriter {
	private static final String HOOK_ELEMENT = "hook";
	private static final String HOOK_NAME_ATTRIBUTE = "NAME";
	static final String HOOK_NAME = "plugins/ijm_dailyassistant/Board";

	private final BoardXmlReader reader;
	private final BoardXmlWriter writer = new BoardXmlWriter();

	public BoardPersistence(Clock clock) {
		reader = new BoardXmlReader(clock);
	}

	public void register(ReadManager readManager, WriteManager writeManager) {
		MapExtensions.registerMapExtension(BoardExtension.class);
		readManager.addElementHandler(HOOK_ELEMENT, this);
		writeManager.addExtensionElementWriter(BoardExtension.class, this);
	}

	@Override
	public Object createElement(Object parent, String tag, XMLElement attributes) {
		if (attributes == null || !HOOK_NAME.equals(attributes.getAttribute(HOOK_NAME_ATTRIBUTE, null)))
			return null;
		return parent;
	}

	@Override
	public void endElement(Object parent, String tag, Object userObject, XMLElement element) {
		NodeModel node = (NodeModel) userObject;
		if (ReadManager.belongsToRootNode(element) && !node.containsExtension(BoardExtension.class))
			node.addExtension(readExtension(element));
	}

	@Override
	public void writeContent(ITreeWriter treeWriter, Object node, IExtension extension) throws IOException {
		treeWriter.addElement(null, toHook((BoardExtension) extension));
	}

	private BoardExtension readExtension(XMLElement hook) {
		try {
			return BoardExtension.of(reader.read(hook.getFirstChildNamed(BoardFormat.BOARD)));
		}
		catch (RuntimeException e) {
			LogUtils.warn("The daily assistant board can not be read, it is kept unchanged", e);
			return BoardExtension.unreadable(hook);
		}
	}

	private XMLElement toHook(BoardExtension extension) {
		return extension.unreadableContent().orElseGet(() -> {
			XMLElement hook = new XMLElement(HOOK_ELEMENT);
			hook.setAttribute(HOOK_NAME_ATTRIBUTE, HOOK_NAME);
			hook.addChild(writer.write(extension.board().get()));
			return hook;
		});
	}
}
