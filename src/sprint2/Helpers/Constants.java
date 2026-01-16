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
    public static final int EMERGENCY_RADIUS_SQUARED = 13;

    // Backing out depending how much cheese
    public static final int CHEESE_RETREAT_LIMIT = 40;
    public static final int CHEESE_DEFAULT_LIMIT = 20;

    public static final int START_RAT_LIMIT = 16;
    public static final int START_MAINTAIN_DURATION = 100;

    public static final int DANGER_BABY_RAT_LIMIT = 12;
    public static final int MIN_BABY_RAT_LIMIT = 16;

    public static final int DANGER_CHEESE_THRESHOLD = 1000;
    public static final int MIN_CHEESE_THRESHOLD = 1300;
    public static final int MAX_CHEESE_THRESHOLD = 2000;
    public static final int TRAP_CHEESE_THRESHOLD = 750;

    public static final int MAX_TRAPS_PER_RAT = 3;

    public static final int MIN_CHEESE_GATHER_SCORE = 50;
    public static final int MAX_CHEESE_GATHER_SCORE = 90;
    public static final int GOOD_CHEESE_GAIN_THRESHOLD = 4;
    public static final int BAD_CHEESE_GAIN_THRESHOLD = -4;

    public static final int ENEMY_KING_SQUEAK_COOLDOWN = 3;
    // public static final int STARVING_CHEESE_SCORE_DEDUCTION = 25;
    // public static final int STARVING_ROUNDS_FOR_DEDUCTION = 30;

    public static final int EXPLORE_SYMMETRY_SCORE = 30;
    public static final int MINE_SYMMETRY_SCORE = 66;

    // public static final int CAT_HIT_MAX_CHEESE = 20;
    public static final int RAT_KING_MOVE_SCORE = 100;


    // RAT KING
    public static final int ROUNDS_AFTER_CAT = 20;
    public static final int ROUNDS_AFTER_ENEMY = 8;
    public static final int SAFE_DISTANCE_SQUARED_FROM_CENTER = 64;
}
