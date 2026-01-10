package baseline.Helpers;

import battlecode.common.*;

public class Global {
    public static final int MAX_RAT_KINGS = 5;
    public static final int MAX_CHEESE_MINES = 15;
    public static final int MAX_SUMMONS = 1;

    public static final int START_RAT_KINGS = 0;
    public static final int START_CHEESE_MINES = MAX_RAT_KINGS * 2;
    public static final int START_SUMMONS = MAX_RAT_KINGS * 2 + MAX_CHEESE_MINES * 2;
    public static final int START_SYMMETRY = MAX_RAT_KINGS * 2 + MAX_CHEESE_MINES * 2 + MAX_SUMMONS * 2;

    public static int[] globalArray = new int[64];

    public static void initializeGlobalArray(RobotController rc) throws GameActionException {
        for (int i = 0; i < 64; i++) {
            rc.writeSharedArray(i, 1023);
            globalArray[i] = 1023;
        }
        rc.writeSharedArray(START_SYMMETRY, 7);
    }

    public static void updateGlobalArray(RobotController rc) throws GameActionException {
        for (int i = 0; i < 64; i++) 
            globalArray[i] = rc.readSharedArray(i);
    }

    // Returns success of operation
    public static boolean addCheeseMine(RobotController rc, int x, int y) throws GameActionException {
        int idx = firstEmptyInRange(START_CHEESE_MINES, START_SUMMONS);
        if (idx == START_SUMMONS) return false;
        editPair(rc, idx, x, y);
        return true;
    }

    public static MapLocation[] readCheeseMineLocations() throws GameActionException {
        int idx = firstEmptyInRange(START_CHEESE_MINES, START_SUMMONS);
        int cheeseMineCount = (idx - START_CHEESE_MINES) / 2;
        MapLocation[] res = new MapLocation[cheeseMineCount];
        for (int i = 0; i < cheeseMineCount; i++) {
            res[i] = new MapLocation(
                globalArray[START_CHEESE_MINES + i * 2],
                globalArray[START_CHEESE_MINES + i * 2 + 1]
            );
        }
        return res;
    }

    // Returns index in the global array
    public static int addRatKing(RobotController rc, int x, int y) throws GameActionException {
        int idx = firstEmptyInRange(START_RAT_KINGS, START_CHEESE_MINES);
        // System.out.println("RAHH " + idx);
        editPair(rc, idx, x, y);
        return idx;
    }

    // RatKing number goes from 1-5
    public static MapLocation readRatKingLoc(int ratKingNumber) throws GameActionException {
        int x = globalArray[START_RAT_KINGS + ratKingNumber * 2];
        int y = globalArray[START_RAT_KINGS + ratKingNumber * 2 + 1];
        if (x == 1023) return null;
        return new MapLocation(x, y);
    }

    // RatKing number goes from 1-5
    public static void editRatKingLoc(RobotController rc, int ratKingNumber, MapLocation loc) throws GameActionException {
        editPair(rc, START_RAT_KINGS + ratKingNumber * 2, loc.x, loc.y);
    }

    public static void writeToSummon(RobotController rc, int x, int y) throws GameActionException {
        editPair(rc, START_SUMMONS, x, y);
    }

    public static int[] readSummonInts() throws GameActionException {
       int[] res = { globalArray[START_SUMMONS], globalArray[START_SUMMONS + 1] };
       return res;
    }

    // Returns index in global array
    public static void writeSymmetry(RobotController rc, int symmetry) throws GameActionException {
        editPair(rc, START_SYMMETRY, symmetry, globalArray[START_SYMMETRY + 1]);
    }

    public static int readSymmetry() throws GameActionException {
        return globalArray[START_SYMMETRY];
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
