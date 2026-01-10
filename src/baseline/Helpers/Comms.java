package baseline.Helpers;

import baseline.Utils.Encoder;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Comms {
    public static final int CHEESE_MINE_VALUE = 1;
    public static final int SYMMETRY_VALUE = 5;

    public static void squeakCheeseMine(RobotController rc, MapLocation loc) throws GameActionException {
        int message = Encoder.Encode(CHEESE_MINE_VALUE, loc);
        // System.out.println("DELIVERED CHEESE MINE: " + loc.x + " " + loc.y);
        rc.squeak(message);
    }

    public static void squeakSymmetry(RobotController rc, int symmetry) throws GameActionException {
        int message = Encoder.Encode(SYMMETRY_VALUE, new MapLocation(99, symmetry));
        // System.out.println("DELIVERED " + symmetry);
        rc.squeak(message);
    }

    public static void parseMessage(RobotController rc, int msg) throws GameActionException {
        String decoded_message = Encoder.Decode(msg);
        String[] parts = decoded_message.split("\\.");
        int type = Integer.parseInt(parts[0]);
        int x = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);

        if (type == CHEESE_MINE_VALUE) {
            MapLocation[] cheeseMineLocs = Global.readCheeseMineLocations();
            for (MapLocation loc: cheeseMineLocs) {
                if (loc.x == x && loc.y == y) return;
            }
            Global.addCheeseMine(rc, x, y);
        } else if (type == SYMMETRY_VALUE) {
            int currSymm = Global.readSymmetry();
            if (currSymm != y) {
                currSymm &= y;
                Global.writeSymmetry(rc, currSymm);
            }
        }
    }
}
