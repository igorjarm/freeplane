package org.freeplane.plugin.ijm.dailyassistant.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class LiveItems {
	private final NodeEntries nodeEntries;
	private final Map<String, LiveItem> items = new LinkedHashMap<>();
	private final Map<Place, List<String>> places = new EnumMap<>(Place.class);
	private String activeNodeId;
	private boolean paused;

	LiveItems(NodeEntries nodeEntries) {
		this.nodeEntries = nodeEntries;
		for (Place place : Place.values())
			places.put(place, new ArrayList<>());
	}

	public Optional<LiveItem> find(String nodeId) {
		return Optional.ofNullable(items.get(nodeId));
	}

	public List<LiveItem> all() {
		return new ArrayList<>(items.values());
	}

	public List<String> in(Place place) {
		return Collections.unmodifiableList(new ArrayList<>(places.get(place)));
	}

	public Optional<Place> placeOf(String nodeId) {
		return places.entrySet().stream()
				.filter(entry -> entry.getValue().contains(nodeId))
				.map(Map.Entry::getKey)
				.findFirst();
	}

	public Set<Place> placesOf(String nodeId) {
		Set<Place> found = EnumSet.noneOf(Place.class);
		places.forEach((place, nodeIds) -> {
			if (nodeIds.contains(nodeId))
				found.add(place);
		});
		return found;
	}

	public boolean isRecurring(String nodeId) {
		return places.get(Place.RECURRING).contains(nodeId);
	}

	public List<String> urgent() {
		return items.keySet().stream()
				.filter(nodeEntries::isUrgent)
				.sorted(Comparator.comparing(this::urgentSince))
				.collect(Collectors.toList());
	}

	public void add(LiveItem item, Place place, int index) {
		requireAbsent(item.nodeId());
		requireValidPosition(item.nodeId(), place, index);
		items.put(item.nodeId(), item);
		places.get(place).add(index, item.nodeId());
	}

	public void addBottomListPlaceOfRecurring(String nodeId, int index) {
		requireItem(nodeId);
		if (!isRecurring(nodeId))
			throw new IllegalArgumentException("only recurring items have two places: " + nodeId);
		requireValidPosition(nodeId, Place.BOTTOM_LIST, index);
		places.get(Place.BOTTOM_LIST).add(index, nodeId);
	}

	public void addWithoutPlace(LiveItem item) {
		requireAbsent(item.nodeId());
		requireUrgent(item.nodeId());
		items.put(item.nodeId(), item);
	}

	public void move(String nodeId, Place place, int index) {
		requireInactiveItem(nodeId);
		requireValidPosition(nodeId, place, index);
		if (keepsBottomListPlace(nodeId, place))
			places.get(Place.RECURRING).remove(nodeId);
		else
			removeFromPlaces(nodeId);
		places.get(place).add(index, nodeId);
	}

	public void leavePlace(String nodeId) {
		requireInactiveItem(nodeId);
		requireUrgent(nodeId);
		removeFromPlaces(nodeId);
	}

	public void remove(String nodeId) {
		requireInactiveItem(nodeId);
		removeFromPlaces(nodeId);
		items.remove(nodeId);
	}

	public Optional<String> activeNodeId() {
		return Optional.ofNullable(activeNodeId);
	}

	public boolean isPaused() {
		return paused;
	}

	public void activate(String nodeId) {
		LiveItem item = requireItem(nodeId);
		places.get(Place.BACKLOG).remove(nodeId);
		places.get(Place.PENDING).remove(nodeId);
		places.get(Place.BOTTOM_LIST).remove(nodeId);
		places.get(Place.BOTTOM_LIST).add(0, nodeId);
		items.put(nodeId, item.asStarted());
		activeNodeId = nodeId;
		paused = false;
	}

	public void deactivate() {
		requireActiveItem();
		activeNodeId = null;
		paused = false;
	}

	public void pause() {
		requireActiveItem();
		paused = true;
	}

	public void resume() {
		requireActiveItem();
		paused = false;
	}

	public void leaveBottomList(String nodeId) {
		requireInactiveItem(nodeId);
		places.get(Place.BOTTOM_LIST).remove(nodeId);
	}

	public void forgetStarted(String nodeId) {
		requireInactiveItem(nodeId);
		items.put(nodeId, items.get(nodeId).asNotStarted());
	}

	void replaceWith(LiveItems other) {
		items.clear();
		items.putAll(other.items);
		for (Place place : Place.values()) {
			places.get(place).clear();
			places.get(place).addAll(other.places.get(place));
		}
		activeNodeId = other.activeNodeId;
		paused = other.paused;
	}

	private Instant urgentSince(String nodeId) {
		return nodeEntries.find(nodeId).flatMap(NodeEntry::urgentSince).orElseThrow(IllegalStateException::new);
	}

	private boolean keepsBottomListPlace(String nodeId, Place target) {
		return target != Place.RECURRING && isRecurring(nodeId) && places.get(Place.BOTTOM_LIST).contains(nodeId);
	}

	private void removeFromPlaces(String nodeId) {
		places.values().forEach(nodeIds -> nodeIds.remove(nodeId));
	}

	private void requireValidPosition(String nodeId, Place place, int index) {
		List<String> others = new ArrayList<>(places.get(place));
		others.remove(nodeId);
		if (index < 0 || index > others.size())
			throw new IndexOutOfBoundsException("position " + index + " in " + place);
		if (place == Place.BOTTOM_LIST && index == 0 && activeNodeId != null)
			throw new IllegalArgumentException("the active item is the first entry of the bottom list");
	}

	private LiveItem requireItem(String nodeId) {
		return find(nodeId).orElseThrow(() -> new IllegalArgumentException("no live item: " + nodeId));
	}

	private void requireInactiveItem(String nodeId) {
		requireItem(nodeId);
		if (nodeId.equals(activeNodeId))
			throw new IllegalStateException("the item is active: " + nodeId);
	}

	private void requireActiveItem() {
		if (activeNodeId == null)
			throw new IllegalStateException("no active item");
	}

	private void requireAbsent(String nodeId) {
		if (items.containsKey(nodeId))
			throw new IllegalArgumentException("live item already exists: " + nodeId);
	}

	private void requireUrgent(String nodeId) {
		if (!nodeEntries.isUrgent(nodeId))
			throw new IllegalStateException("only urgent items can be without a place: " + nodeId);
	}
}
