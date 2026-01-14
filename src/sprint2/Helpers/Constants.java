package sprint2.Helpers;

import battlecode.common.Direction;

public class Constants {
    public static Direction[] directions = Direction.values();
    public static Direction[] adjacentDirections = {
        Direction.NORTH,
        Direction.EAST,
        Direction.SOUTH,
        Direction.WEST,
        Direction.NORTHEAST,
        Direction.SOUTHEAST,
        Direction.SOUTHWEST,
        Direction.NORTHWEST
    };

    public static final int INF = 9999;
    public static final int HEALTH_PLAY_AGGRESSIVE = 40;
    public static final int NAV_AVOID_CAT_DISTANCE = 17;
    public static final int BYTECODE_REQ_SYMMETRY = 5000;
    public static final int BABY_RAT_LIMIT = 25;
    public static final int EMERGENCY_RADIUS_SQUARED = 144;
}
