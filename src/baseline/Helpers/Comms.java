package baseline.Helpers;

import baseline.Utils.Encoder;
import battlecode.common.*;

public class Comms {
    
    public static int[] readCheeseMines(RobotController rc) throws GameActionException {
        int[] locations = new int[12];
        int idx = 0;

        for (int i = 10; i <= 21; i += 2) {
            int x = rc.readSharedArray(i);
            int y = rc.readSharedArray(i+1);

            locations[idx] = x;
            locations[idx + 1] = y;
            
            idx += 2;
        }
        return locations;
    }

    public static void addCheeseMines(RobotController rc, int x, int y) throws GameActionException {
        for (int i = 10; i <= 21; i += 2) {
            if (rc.readSharedArray(i) != x || rc.readSharedArray(i+1) != y) {
                rc.writeSharedArray(i, x);
                rc.writeSharedArray(i + 1, y);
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
            addCheeseMines(rc, x, y);
        }
    }





}
