package sprint2.Helpers;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import sprint2.Rat;
import sprint2.Managers.Global;
import sprint2.Utils.Encoder;

public class Comms {
    public static final int CHEESE_MINE_VALUE = 1;
    public static final int SYMMETRY_VALUE = 5;
    public static final int ENEMY_LOCATION = 7;

    public static void squeakCheeseMine(MapLocation loc) throws GameActionException {
        int message = Encoder.Encode(CHEESE_MINE_VALUE, loc);
        // System.out.println("DELIVERED CHEESE MINE: " + loc.x + " " + loc.y);
        Rat.rc.squeak(message);
    }

    public static void squeakSymmetry(int symmetry) throws GameActionException {
        int message = Encoder.Encode(SYMMETRY_VALUE, new MapLocation(99, symmetry));
        // System.out.println("DELIVERED " + symmetry);
        Rat.rc.squeak(message);
    }

    public static void ratKingParse(int msg) throws GameActionException {
        int type = Encoder.getType(msg);
        int x = Encoder.getX(msg);
        int y = Encoder.getY(msg);

        if (type == CHEESE_MINE_VALUE) {
            MapLocation[] cheeseMineLocs = Global.readCheeseMineLocations();
            for (MapLocation loc: cheeseMineLocs) {
                if (loc.x == x && loc.y == y) return;
            }
            Global.addCheeseMine(x, y);
        } else if (type == SYMMETRY_VALUE) {
            int currSymm = Global.readSymmetry();
            if (currSymm != y) {
                currSymm &= y;
                Global.writeSymmetry(currSymm);
            }
        }
    }
}
