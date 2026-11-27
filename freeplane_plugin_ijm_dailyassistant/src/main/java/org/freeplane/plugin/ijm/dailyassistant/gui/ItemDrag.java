package org.freeplane.plugin.ijm.dailyassistant.gui;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;

import org.freeplane.plugin.ijm.dailyassistant.view.ItemRef;

public final class ItemDrag implements Transferable {
	public static final DataFlavor FLAVOR = localFlavor();

	private final ItemRef item;

	ItemDrag(ItemRef item) {
		this.item = item;
	}

	private static DataFlavor localFlavor() {
		try {
			return new DataFlavor(DataFlavor.javaJVMLocalObjectMimeType + ";class=\"" + ItemRef.class.getName() + "\"",
					"daily assistant item", ItemRef.class.getClassLoader());
		}
		catch (ClassNotFoundException e) {
			throw new IllegalStateException(e);
		}
	}

	@Override
	public DataFlavor[] getTransferDataFlavors() {
		return new DataFlavor[] { FLAVOR };
	}

	@Override
	public boolean isDataFlavorSupported(DataFlavor flavor) {
		return FLAVOR.equals(flavor);
	}

	@Override
	public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
		if (!isDataFlavorSupported(flavor))
			throw new UnsupportedFlavorException(flavor);
		return item;
	}
}
