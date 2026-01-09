package baseline.Helpers;

import baseline.Utils.Encoder;
import battlecode.common.*;

public class Comms {
    public static final int OFFSET = 10;
    public static final int MAX_CHEESE_MINES = 15;

    // Done in Rat King
    public static void initSharedArray(RobotController rc) throws GameActionException {
        if (rc.getRoundNum() == 1) {
            for (int i = 0; i < 64; i++) {
                rc.writeSharedArray(i, 1023);
            }
        }
    }

    public static int[] readCheeseMines(RobotController rc) throws GameActionException {
        int[] locations = new int[MAX_CHEESE_MINES * 2];
        int idx = 0;

        for (int i = OFFSET; i < OFFSET + MAX_CHEESE_MINES * 2; i += 2) {
            int x = rc.readSharedArray(i);
            int y = rc.readSharedArray(i+1);

            locations[idx] = x;
            locations[idx + 1] = y;
            
            idx += 2;
        }
        return locations;
    }

    public static void addCheeseMines(RobotController rc, int x, int y) throws GameActionException {
        for (int i = OFFSET; i < OFFSET + MAX_CHEESE_MINES * 2; i += 2) {
            if (rc.readSharedArray(i) == 1023 && rc.readSharedArray(i+1) == 1023) {
                rc.writeSharedArray(i, x);
                rc.writeSharedArray(i + 1, y);
                return;
            }
        }
    }

    public static void addToGlobalArray(RobotController rc, int message) throws GameActionException {
        String decoded_message = Encoder.Decode(message);
        String[] parts = decoded_message.split("\\.");
        int global_type = Integer.parseInt(parts[0]);
        int x = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);

        if (global_type == 1) { // cheese mine
            for (int i = 0; i < MAX_CHEESE_MINES * 2; i += 2) {
                int[] cheeseMineInts = readCheeseMines(rc);
                if (cheeseMineInts[i] == x && cheeseMineInts[i + 1] == y) {
                    return;
                }
            }
            addCheeseMines(rc, x, y);
        }
    }
}
