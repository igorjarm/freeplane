package org.freeplane.plugin.ijm.dailyassistant.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.freeplane.features.map.NodeModel;
import org.junit.Test;

public class CompletedTitleTest {
	@Test
	public void formatsTheCountWithPlainDigits() {
		assertThat(CompletedTitle.of(1234)).isEqualTo(">>> COMPLETED : 1234 <<<");
		assertThat(CompletedTitle.of(1)).isEqualTo(">>> COMPLETED : 1 <<<");
	}

	@Test
	public void recognizesLegacyAndCountedContainerTitles() {
		assertThat(CompletedTitle.isContainerTitle(CompletedTitle.LEGACY)).isTrue();
		assertThat(CompletedTitle.isContainerTitle(">>> COMPLETED : 0 <<<")).isTrue();
		assertThat(CompletedTitle.isContainerTitle(">>> COMPLETED : 1234 <<<")).isTrue();
	}

	@Test
	public void rejectsOtherTitles() {
		assertThat(CompletedTitle.isContainerTitle(">>> completed <<<")).isFalse();
		assertThat(CompletedTitle.isContainerTitle(">>> COMPLETED : <<<")).isFalse();
		assertThat(CompletedTitle.isContainerTitle(">>> COMPLETED : 1,234 <<<")).isFalse();
		assertThat(CompletedTitle.isContainerTitle(">>> COMPLETED : x <<<")).isFalse();
		assertThat(CompletedTitle.isContainerTitle("COMPLETED")).isFalse();
	}

	@Test
	public void countsOnlyChildrenOfDateNodes() {
		NodeModel dayOne = node("2026-12-13", leaves(3));
		NodeModel dayTwo = node("2026-12-14", leaves(2));
		NodeModel month = node("2026-12", dayOne, dayTwo);
		NodeModel year = node("2026", month);
		NodeModel strayInYear = node("stray", leaves(5));
		NodeModel container = node(CompletedTitle.LEGACY, year, strayInYear);

		assertThat(CompletedContainer.countCompleted(container)).isEqualTo(5);
	}

	@Test
	public void countsZeroForAnEmptyContainer() {
		assertThat(CompletedContainer.countCompleted(node(CompletedTitle.LEGACY))).isZero();
	}

	private static NodeModel[] leaves(int count) {
		NodeModel[] leaves = new NodeModel[count];
		for (int i = 0; i < count; i++)
			leaves[i] = node("node " + i);
		return leaves;
	}

	private static NodeModel node(String text, NodeModel... children) {
		NodeModel node = mock(NodeModel.class);
		List<NodeModel> list = children.length == 0 ? Collections.<NodeModel>emptyList() : Arrays.asList(children);
		when(node.getText()).thenReturn(text);
		when(node.getChildren()).thenReturn(list);
		when(node.getChildCount()).thenReturn(list.size());
		return node;
	}
}
