package org.freeplane.plugin.ijm.dailyassistant.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.freeplane.features.map.NodeModel;
import org.junit.Test;

public class NodeTitleTest {
	@Test
	public void isThePathWithoutTheMapRoot() {
		NodeModel root = node("Map", null);
		NodeModel topic = node("Topic 1", root);
		NodeModel task = node(" Task 1 ", topic);

		assertThat(NodeTitle.of(task, NodeModel::getText)).isEqualTo("Topic 1 / Task 1");
		assertThat(NodeTitle.of(root, NodeModel::getText)).isEmpty();
	}

	private static NodeModel node(String text, NodeModel parent) {
		NodeModel node = mock(NodeModel.class);
		when(node.getText()).thenReturn(text);
		when(node.getParentNode()).thenReturn(parent);
		return node;
	}
}
