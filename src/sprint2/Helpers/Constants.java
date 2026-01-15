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
    public static final int EMERGENCY_RADIUS_SQUARED = 12;
    public static final int CHEESE_RETREAT_LIMIT = 40;

    public static final int START_RAT_LIMIT = 16;
    public static final int START_MAINTAIN_DURATION = 100;

    public static final int DANGER_BABY_RAT_LIMIT = 10;
    public static final int MIN_BABY_RAT_LIMIT = 18;
    public static final int MAX_BABY_RAT_LIMIT = 45;

    public static final int DANGER_CHEESE_THRESHOLD = 1000;
    public static final int MIN_CHEESE_THRESHOLD = 1700;
    public static final int MAX_CHEESE_THRESHOLD = 2500;
    public static final int TRAP_CHEESE_THRESHOLD = 750;

    public static final int MAX_TRAPS_PER_RAT = 3;

    public static final int VALID_ALLY_DEFENDER_PERCENTAGE = 50;
    public static final int EXCEED_ALLY_DEFENDER_PERCENTAGE = 80;
    public static final int DEFAULT_CHEESE_SCORE = 75;
    public static final int EXCEED_CHEESE_SCORE = 25;

    public static final int ENEMY_KING_SQUEAK_COOLDOWN = 3;
}
