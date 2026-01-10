package baseline.Helpers;

import baseline.Utils.Encoder;
import battlecode.common.*;

public class Comms {
    // Global array structure 
    // [ RATKING LOCATIONS | CHEESE MINE LOCATIONS | SUMMONING LOCATIONS | SYMMETRY ]
    //        10 idx                 30 idx                 2 idx           2 idx

    public static final int MAX_RATKINGS = 5;
    public static final int RATKING_OFFSET = 0; 

    public static final int MAX_CHEESE_MINES = 15;
    public static final int OFFSET = RATKING_OFFSET + MAX_RATKINGS * 2;

    public static final int MAX_SUMMONS = 1;
    public static final int SUMMON_OFFSET = OFFSET + MAX_CHEESE_MINES * 2;

    public static final int SYMMETRY = SUMMON_OFFSET + MAX_SUMMONS * 2;

    // Done in Rat King
    public static void initGlobalArray(RobotController rc) throws GameActionException {
        for (int i = 0; i < 64; i++) {
            rc.writeSharedArray(i, 1023);
        }
        rc.writeSharedArray(SYMMETRY, 7);
    }

    public static int[] readCheeseMines(RobotController rc) throws GameActionException {
        int start = OFFSET;
        int end = OFFSET + MAX_CHEESE_MINES * 2;
        return readFromGlobalArrayInterval(rc, start, end);
    }

    public static int[] readRatKings(RobotController rc) throws GameActionException {
        int start = RATKING_OFFSET;
        int end = RATKING_OFFSET + MAX_RATKINGS * 2;
        return readFromGlobalArrayInterval(rc, start, end);
    }

    public static int[] readSummonLoc(RobotController rc) throws GameActionException {
        int start = SUMMON_OFFSET;
        int end = SUMMON_OFFSET + MAX_SUMMONS * 2;
        return readFromGlobalArrayInterval(rc, start, end);
    }

    public static void addCheeseMines(RobotController rc, int x, int y) throws GameActionException {
        int start = OFFSET;
        int end = OFFSET + MAX_CHEESE_MINES * 2;
        addToGlobalArrayInterval(rc, start, end, x, y);
    }

    public static int addRatKings(RobotController rc, int x, int y) throws GameActionException {
        int start = RATKING_OFFSET;
        int end = RATKING_OFFSET + MAX_RATKINGS * 2;
        return addToGlobalArrayInterval(rc, start, end, x, y);
    }

    public static void writeToSummon(RobotController rc, int x, int y) throws GameActionException {
        editPair(rc, SUMMON_OFFSET, x, y);
    }

    public static int readSymmetry(RobotController rc) throws GameActionException {
        return rc.readSharedArray(SYMMETRY);
    }

    public static void editPair(RobotController rc, int idx, int x, int y) throws GameActionException {
        rc.writeSharedArray(idx, x);
        rc.writeSharedArray(idx + 1, y);
    }

    private static int addToGlobalArrayInterval(RobotController rc, int start, int end, int x, int y) throws GameActionException {
        for (int i = start; i < end; i += 2) {
            if (rc.readSharedArray(i) == 1023 && rc.readSharedArray(i+1) == 1023) {
                rc.writeSharedArray(i, x);
                rc.writeSharedArray(i + 1, y);
                return i;
            }
        }
        return -1;
    }

    private static int[] readFromGlobalArrayInterval(RobotController rc, int start, int end) throws GameActionException {
        int[] locations = new int[end - start];
        int idx = 0;

        for (int i = start; i < end; i += 2) {
            int x = rc.readSharedArray(i);
            int y = rc.readSharedArray(i+1);

            locations[idx] = x;
            locations[idx + 1] = y;
            
            idx += 2;
        }
        return locations;
    }


    public static void addToGlobalArray(RobotController rc, int message) throws GameActionException {
        String decoded_message = Encoder.Decode(message);
        String[] parts = decoded_message.split("\\.");
        int global_type = Integer.parseInt(parts[0]);
        int x = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);

        if (global_type == 1) { // cheese mine
            int[] cheeseMineInts = readCheeseMines(rc);
            for (int i = 0; i < MAX_CHEESE_MINES * 2; i += 2) {
                if (cheeseMineInts[i] == x && cheeseMineInts[i + 1] == y) {
                    return;
                }
            }
            addCheeseMines(rc, x, y);
        }
        else if (global_type == 2) { // ratking loc
            int[] ratKingInts = readRatKings(rc);
            for (int i = 0; i < MAX_RATKINGS * 2; i += 2) {
                if (ratKingInts[i] == x && ratKingInts[i + 1] == y) {
                    return;
                }
            }
            addRatKings(rc, x, y);
        }
        else if (global_type == 3) { // summon loc
            int[] summonInts = readSummonLoc(rc);
            for (int i = 0; i < MAX_SUMMONS * 2; i += 2) {
                if (summonInts[i] == x && summonInts[i + 1] == y) {
                    return;
                }
            }
            writeToSummon(rc, x, y);
        }
        else if (global_type == 5) {
            int currSymm = rc.readSharedArray(SYMMETRY);
            if (currSymm != y) currSymm &= y;
            rc.writeSharedArray(SYMMETRY, currSymm);
        }
    }
}
