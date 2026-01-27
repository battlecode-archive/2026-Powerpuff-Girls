package sprint2.Managers;

import java.util.Map;

import battlecode.common.*;
import sprint2.Rat;

public class Global {
    public static final int MAX_RAT_KINGS = 5;
    public static final int MAX_CHEESE_MINES = 15;
    public static final int MAX_SUMMONS = 1;
    public static final int MAX_ENEMY_RAT_COORDS = 1; // Change if you want
    public static final int MAX_HEART_BEATS = 5;

    public static final int OFFSET_RAT_KINGS = 0;                                                           // 0
    public static final int OFFSET_CHEESE_MINES = OFFSET_RAT_KINGS + MAX_RAT_KINGS * 2;                     // 0-9
    public static final int OFFSET_SPAWN = OFFSET_CHEESE_MINES + MAX_CHEESE_MINES * 2;                    // 10-39
    public static final int OFFSET_SYMMETRY = OFFSET_SPAWN + MAX_SUMMONS * 2;                             // 40-41
    public static final int OFFSET_ALARM = OFFSET_SYMMETRY + 1;                                             // 42
    public static final int OFFSET_ENEMY_RAT_COORDS = OFFSET_ALARM + 1;                                     // 43
    public static final int OFFSET_GATHER_CHEESE_SCORE = OFFSET_ENEMY_RAT_COORDS + MAX_ENEMY_RAT_COORDS * 2;     // 44-45
    public static final int OFFSET_NEW_KING_FLAG = OFFSET_GATHER_CHEESE_SCORE + 1;
    public static final int OFFSET_KING_HEARTBEATS = OFFSET_NEW_KING_FLAG + 1;
    public static int[] globalArray = new int[64];
    

    public static void init() throws GameActionException {
        for (int i = 0; i < 64; i++) {
            Rat.rc.writeSharedArray(i, 1023);
            globalArray[i] = 1023;
        }
        editPair(OFFSET_SYMMETRY, 7, 0);
    }
    public static void initSelfGlobal() throws GameActionException {
        for (int i = 0; i < 64; i++) 
            globalArray[i] = Rat.rc.readSharedArray(i);
    }
    public static void update() throws GameActionException {
        for (int i = 0; i < 64; i++) 
            globalArray[i] = Rat.rc.readSharedArray(i);
    }

    // Returns success of operation
    public static boolean addCheeseMine(int x, int y) throws GameActionException {
        int idx = firstEmptyInRange(OFFSET_CHEESE_MINES, OFFSET_SPAWN);
        if (idx == OFFSET_SPAWN) return false;
        editPair(idx, x, y);
        return true;
    }

    public static MapLocation[] readCheeseMineLocations() throws GameActionException {
        int idx = firstEmptyInRange(OFFSET_CHEESE_MINES, OFFSET_SPAWN);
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
    public static int addRatKing(int x, int y) throws GameActionException {
        int idx = firstEmptyInRange(OFFSET_RAT_KINGS, OFFSET_CHEESE_MINES);
        // System.out.println("RAHH " + idx);
        editPair(idx, x, y);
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
    public static void editRatKingLoc(int ratKingNumber, MapLocation loc) throws GameActionException {
        editPair(OFFSET_RAT_KINGS + ratKingNumber * 2, loc.x, loc.y);
    }

    public static void writeToSpawn(int x, int y) throws GameActionException {
        editPair(OFFSET_SPAWN, x, y);
    }

    public static MapLocation readSpawn() throws GameActionException {
       return new MapLocation(globalArray[OFFSET_SPAWN], globalArray[OFFSET_SPAWN + 1]);
    }

    // Returns index in global array
    public static void writeSymmetry(int symmetry) throws GameActionException {
        editPair(OFFSET_SYMMETRY, symmetry, globalArray[OFFSET_SYMMETRY + 1]);
    }

    public static int readSymmetry() throws GameActionException {
        return globalArray[OFFSET_SYMMETRY];
    }

    public static void writeAlarm(int alarm) throws GameActionException {
        editPair(OFFSET_ALARM, alarm, globalArray[OFFSET_SYMMETRY + 1]);
    }

    public static int readAlarm() throws GameActionException {
        return globalArray[OFFSET_ALARM];
    }

    public static void writeGatherCheeseScore(int count) throws GameActionException {
        editPair(OFFSET_GATHER_CHEESE_SCORE, count, globalArray[OFFSET_GATHER_CHEESE_SCORE + 1]);
    }

    public static int readGatherCheeseScore() throws GameActionException {
        return globalArray[OFFSET_GATHER_CHEESE_SCORE];
    }

    public static void setBuildKingFlag(int flag) throws GameActionException {
        editSingle(OFFSET_NEW_KING_FLAG, flag);
    }
    public static int readBuildKingFlag() throws GameActionException {
        return globalArray[OFFSET_NEW_KING_FLAG];
    }
    public static int getLatestRatKingIdx() throws GameActionException {
        int idx = 0;
        for (int i = 0; i < 10; i += 2) {
            if (globalArray[i] == 1023) {
                return idx;
            }
            idx ++;
        }
        return 4;
    }
    // read map locations of all kings
    public static MapLocation[] readKingLocations() {
        MapLocation[] locations = new MapLocation[5];
        for (int i = 0; i < 5; i ++) {
            MapLocation l = new MapLocation(globalArray[i * 2], globalArray[i * 2 + 1]);
            locations[i] = l;
        }
        return locations;
    }
    // return all heartbeats
    public static int[] readHeartbeats() throws GameActionException {
        int[] h = new int[5];
        for (int i = 0; i < 5; i ++) {
            h[i] = globalArray[OFFSET_KING_HEARTBEATS + i];
        }
        return h;
    }
    public static void pumpHeartbeat(int idx) throws GameActionException {
        if (globalArray[OFFSET_KING_HEARTBEATS + idx] == 1023 || globalArray[OFFSET_KING_HEARTBEATS + idx] == 0) {
            editSingle(OFFSET_KING_HEARTBEATS + idx, 1);
        }
        else {
            editSingle(OFFSET_KING_HEARTBEATS + idx, 0);
        }
    }
    public static void killHeartbeat(int idx) throws GameActionException {
        editSingle(OFFSET_KING_HEARTBEATS + idx, 1023);
    }
    public static int getKingIdx() throws GameActionException {
        for (int i = 0; i < MAX_RAT_KINGS * 2; i += 2) {
            MapLocation loc = new MapLocation(globalArray[i], globalArray[i + 1]);
            if (Rat.rc.getLocation().distanceSquaredTo(loc) < 9)
                return i/2; 
        }
        return 0;
    }
    public static int getEmptyKingIdx() throws GameActionException {
        for (int i = 0; i < MAX_RAT_KINGS * 2; i += 2) {
            if (globalArray[i] == 1023)
                return i/2;
        }
        return -1;
    }
    public static int getLivingKings() throws GameActionException {
        int count = 0;
        for (int i = 0; i < 5; i ++) {
            if (globalArray[i * 2] != 1023)
                count ++;
        }
        return count;
    }
    // ==============================================================================
    private static void editPair(int idx, int x, int y) throws GameActionException {
        Rat.rc.writeSharedArray(idx, x);
        Rat.rc.writeSharedArray(idx + 1, y);
        globalArray[idx] = x;
        globalArray[idx + 1] = y;
    }
    private static void editSingle(int idx, int val) throws GameActionException {
        Rat.rc.writeSharedArray(idx, val);
        globalArray[idx] = val;
    }

    // Inclusive start, exclusive end
    private static int firstEmptyInRange(int start, int end) {
        int idx = start;
        while (idx < end && globalArray[idx] != 1023) idx++;
        return idx; 
    }
    
}
