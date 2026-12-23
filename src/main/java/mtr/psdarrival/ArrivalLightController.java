package mtr.psdarrival;

import mtr.block.BlockPSDAPGDoorBase;
import mtr.block.IBlock;
import mtr.client.ClientData;
import mtr.data.RailwayData;
import mtr.data.ScheduleEntry;
import mtr.render.RenderTrains;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ArrivalLightController {
	public static final long FLASH_LEAD_MILLIS = 30_000L;
	// Match the reference clip: about 0.5s on / 0.5s off, 60 flashes per minute.
	public static final long FLASH_PERIOD_MILLIS = 500L;
	public static final long ARRIVAL_GRACE_MILLIS = 3_000L;

	private static final ThreadLocal<BlockEntity> CURRENT_DOOR = new ThreadLocal<>();
	private static final Map<Long, Boolean> DOORS_OPENED_FOR_ARRIVAL = new ConcurrentHashMap<>();

	private ArrivalLightController() {
	}

	public static void beginDoorRender(BlockEntity door) {
		CURRENT_DOOR.set(door);
	}

	public static void endDoorRender() {
		CURRENT_DOOR.remove();
	}

	public static boolean isDoorLightTexture(Identifier texture) {
		if (texture == null || !"mtr".equals(texture.getNamespace())) {
			return false;
		}
		final String path = texture.getPath();
		return "textures/block/light_on.png".equals(path)
			|| "textures/block/light_off.png".equals(path)
			|| "textures/block/apg_door_light_on.png".equals(path)
			|| "textures/block/apg_door_light_off.png".equals(path);
	}

	public static Identifier resolveLightTexture(Identifier original) {
		final boolean lightsOn = shouldLightsBeOn(original);
		final String path = original.getPath();
		if (path.contains("apg_door_light_")) {
			return new Identifier("mtr", lightsOn ? "textures/block/apg_door_light_on.png" : "textures/block/apg_door_light_off.png");
		}
		return new Identifier("mtr", lightsOn ? "textures/block/light_on.png" : "textures/block/light_off.png");
	}

	public static RenderTrains.QueuedRenderLayer resolveLightLayer(Identifier originalTexture) {
		final boolean lightsOn = shouldLightsBeOn(originalTexture);
		if (!lightsOn) {
			return RenderTrains.QueuedRenderLayer.EXTERIOR;
		}
		return originalTexture.getPath().contains("apg_door_light_")
			? RenderTrains.QueuedRenderLayer.LIGHT_TRANSLUCENT
			: RenderTrains.QueuedRenderLayer.LIGHT;
	}

	private static boolean shouldLightsBeOn(Identifier originalTexture) {
		if (isOriginalLightOn(originalTexture) || isCurrentDoorOpen()) {
			markDoorsOpenedForCurrentPlatform();
			return true;
		}
		return isArrivalFlashOn();
	}

	private static boolean isOriginalLightOn(Identifier texture) {
		return texture.getPath().endsWith("_on.png");
	}

	private static boolean isArrivalFlashOn() {
		final BlockEntity door = CURRENT_DOOR.get();
		if (door == null) {
			return false;
		}

		final World world = door.getWorld();
		if (world == null) {
			return false;
		}

		if (!IBlock.getStatePropertySafe(world, door.getPos(), BlockPSDAPGDoorBase.UNLOCKED)) {
			return false;
		}

		final long platformId = RailwayData.getClosePlatformId(ClientData.PLATFORMS, ClientData.DATA_CACHE, door.getPos());
		if (platformId == 0) {
			return false;
		}

		final Set<ScheduleEntry> schedules = ClientData.SCHEDULES_FOR_PLATFORM.get(platformId);
		if (schedules == null || schedules.isEmpty()) {
			return false;
		}

		final long now = System.currentTimeMillis();
		long nextFutureArrival = Long.MAX_VALUE;
		boolean recentPastArrival = false;
		for (final ScheduleEntry entry : schedules) {
			final long remaining = entry.arrivalMillis - now;
			if (remaining >= 0) {
				if (entry.arrivalMillis < nextFutureArrival) {
					nextFutureArrival = entry.arrivalMillis;
				}
			} else if (remaining >= -ARRIVAL_GRACE_MILLIS) {
				recentPastArrival = true;
			}
		}

		if (nextFutureArrival != Long.MAX_VALUE && nextFutureArrival - now <= FLASH_LEAD_MILLIS) {
			DOORS_OPENED_FOR_ARRIVAL.put(platformId, false);
			return isFlashPhase(now);
		}

		final boolean doorsAlreadyOpened = Boolean.TRUE.equals(DOORS_OPENED_FOR_ARRIVAL.get(platformId));
		if (recentPastArrival && !doorsAlreadyOpened) {
			return isFlashPhase(now);
		}

		return false;
	}

	private static boolean isFlashPhase(long now) {
		return (now / FLASH_PERIOD_MILLIS) % 2L == 0L;
	}

	private static boolean isCurrentDoorOpen() {
		final BlockEntity door = CURRENT_DOOR.get();
		return door instanceof BlockPSDAPGDoorBase.TileEntityPSDAPGDoorBase
			&& ((BlockPSDAPGDoorBase.TileEntityPSDAPGDoorBase) door).isOpen();
	}

	private static void markDoorsOpenedForCurrentPlatform() {
		final BlockEntity door = CURRENT_DOOR.get();
		if (door == null) {
			return;
		}
		final long platformId = RailwayData.getClosePlatformId(ClientData.PLATFORMS, ClientData.DATA_CACHE, door.getPos());
		if (platformId != 0) {
			DOORS_OPENED_FOR_ARRIVAL.put(platformId, true);
		}
	}
}
