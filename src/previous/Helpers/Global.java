package previous.Helpers;

import battlecode.common.*;

public class Global {
    public static final int MAX_RAT_KINGS = 5;
    public static final int MAX_CHEESE_MINES = 15;
    public static final int MAX_SUMMONS = 1;

    public static final int OFFSET_RAT_KINGS = 0;
    public static final int OFFSET_CHEESE_MINES = OFFSET_RAT_KINGS + MAX_RAT_KINGS * 2;
    public static final int OFFSET_SUMMONS = OFFSET_CHEESE_MINES + MAX_CHEESE_MINES * 2;
    public static final int OFFSET_SYMMETRY = OFFSET_SUMMONS + MAX_SUMMONS * 2;
    public static final int OFFSET_ALARM = OFFSET_SYMMETRY + 1;
    public static final int OFFSET_ENEMY_RAT_COORDS = OFFSET_ALARM + 1;

    public static int[] globalArray = new int[64];

    public static void initializeGlobalArray(RobotController rc) throws GameActionException {
        for (int i = 0; i < 64; i++) {
            rc.writeSharedArray(i, 1023);
            globalArray[i] = 1023;
        }
        editPair(rc, OFFSET_SYMMETRY, 7, 0);
    }

    public static void updateGlobalArray(RobotController rc) throws GameActionException {
        for (int i = 0; i < 64; i++) 
            globalArray[i] = rc.readSharedArray(i);
    }

    // Returns success of operation
    public static boolean addCheeseMine(RobotController rc, int x, int y) throws GameActionException {
        int idx = firstEmptyInRange(OFFSET_CHEESE_MINES, OFFSET_SUMMONS);
        if (idx == OFFSET_SUMMONS) return false;
        editPair(rc, idx, x, y);
        return true;
    }

    public static MapLocation[] readCheeseMineLocations() throws GameActionException {
        int idx = firstEmptyInRange(OFFSET_CHEESE_MINES, OFFSET_SUMMONS);
        int cheeseMineCount = (idx - OFFSET_CHEESE_MINES) / 2;
        MapLocation[] res = new MapLocation[cheeseMineCount];
        for (int i = 0; i < cheeseMineCount; i++) {
            res[i] = new MapLocation(
                globalArray[OFFSET_CHEESE_MINES + i * 2],
                globalArray[OFFSET_CHEESE_MINES + i * 2 + 1]
            );
        }
        return res;
    }

    // Returns index in the global array
    public static int addRatKing(RobotController rc, int x, int y) throws GameActionException {
        int idx = firstEmptyInRange(OFFSET_RAT_KINGS, OFFSET_CHEESE_MINES);
        // System.out.println("RAHH " + idx);
        editPair(rc, idx, x, y);
        return idx;
    }

    // RatKing number goes from 1-5
    public static MapLocation readRatKingLoc(int ratKingNumber) throws GameActionException {
        int x = globalArray[OFFSET_RAT_KINGS + ratKingNumber * 2];
        int y = globalArray[OFFSET_RAT_KINGS + ratKingNumber * 2 + 1];
        if (x == 1023) return null;
        return new MapLocation(x, y);
    }

    // RatKing number goes from 1-5
    public static void editRatKingLoc(RobotController rc, int ratKingNumber, MapLocation loc) throws GameActionException {
        editPair(rc, OFFSET_RAT_KINGS + ratKingNumber * 2, loc.x, loc.y);
    }

    public static void writeToSummon(RobotController rc, int x, int y) throws GameActionException {
        editPair(rc, OFFSET_SUMMONS, x, y);
    }

    public static int[] readSummonInts() throws GameActionException {
       int[] res = { globalArray[OFFSET_SUMMONS], globalArray[OFFSET_SUMMONS + 1] };
       return res;
    }

    // Returns index in global array
    public static void writeSymmetry(RobotController rc, int symmetry) throws GameActionException {
        editPair(rc, OFFSET_SYMMETRY, symmetry, globalArray[OFFSET_SYMMETRY + 1]);
    }

    public static int readSymmetry() throws GameActionException {
        return globalArray[OFFSET_SYMMETRY];
    }

    public static void writeAlarm(RobotController rc, int alarm) throws GameActionException {
        editPair(rc, OFFSET_ALARM, alarm, globalArray[OFFSET_SYMMETRY + 1]);
    }

    public static int readAlarm() throws GameActionException {
        return globalArray[OFFSET_ALARM];
    }

    // ==============================================================================
    private static void editPair(RobotController rc, int idx, int x, int y) throws GameActionException {
        rc.writeSharedArray(idx, x);
        rc.writeSharedArray(idx + 1, y);
        globalArray[idx] = x;
        globalArray[idx + 1] = y;
    }

    // Inclusive start, exclusive end
    private static int firstEmptyInRange(int start, int end) {
        int idx = start;
        while (idx < end && globalArray[idx] != 1023) idx++;
        return idx; 
    }
}
