package qoby.compass_hud.waypoint;

import java.util.Arrays;
import java.util.List;

/** Where the player's line of sight ends. */
public final class Target {
	/** Steps out of each side of a block, in the order of Minecraft's direction enum. */
	private static final int[][] OUT = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
	static final List<String> SIDES = Arrays.asList("down", "up", "north", "south", "west", "east");
	private static final int NO_SIDE = -1;

	final int blockX;
	final int blockY;
	final int blockZ;
	private final int side;
	/** The middle of the side, or of the whole block in the air. */
	final double x;
	final double y;
	final double z;

	private Target(double hitX, double hitY, double hitZ, int side) {
		int[] out = side == NO_SIDE ? new int[3] : OUT[side];
		// The hit is on the edge between two blocks, so step a hair inwards.
		blockX = (int) Math.floor(hitX - out[0] * 1e-3);
		blockY = (int) Math.floor(hitY - out[1] * 1e-3);
		blockZ = (int) Math.floor(hitZ - out[2] * 1e-3);
		this.side = side;
		// Keeping the hit's own depth puts it on the surface of slabs and other small blocks too.
		x = out[0] != 0 ? hitX : blockX + 0.5;
		y = out[1] != 0 ? hitY : blockY + 0.5;
		z = out[2] != 0 ? hitZ : blockZ + 0.5;
	}

	/** @param side the ordinal of the direction the side faces, which is the same in every version */
	public static Target side(double hitX, double hitY, double hitZ, int side) {
		return new Target(hitX, hitY, hitZ, side);
	}

	public static Target air(double x, double y, double z) {
		return new Target(x, y, z, NO_SIDE);
	}

	/** Null in the air. */
	String sideName() {
		return side == NO_SIDE ? null : SIDES.get(side);
	}

	boolean isSameSide(Target other) {
		return blockX == other.blockX && blockY == other.blockY && blockZ == other.blockZ && side == other.side;
	}
}
