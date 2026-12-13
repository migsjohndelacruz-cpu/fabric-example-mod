package com.example.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class FpsBoost {
	private record Key(long pos, EntityType<?> type) {}

	private static final Map<Key, Integer> owners = new HashMap<>();

	public static void newTick() {
		owners.clear();
	}

	public static boolean shouldHide(Entity e) {
		if (!ModState.fps) return false;
		EntityType<?> t = e.getType();
		String id = BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath();
		boolean match = switch (id) {
			case "armor_stand" -> ModState.armorStands;
			case "wind_charge", "breeze_wind_charge" -> ModState.windCharges;
			case "tnt_minecart" -> ModState.tntMinecarts;
			default -> false;
		};
		if (!match) return false;
		Key key = new Key(e.blockPosition().asLong(), t);
		Integer owner = owners.putIfAbsent(key, e.getId());
		return owner != null && owner != e.getId();
	}
}
