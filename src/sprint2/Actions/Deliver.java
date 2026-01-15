package sprint2.Actions;

import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Rat;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Nav;
import sprint2.Managers.VisionManager;
import sprint2.Rat;

// ASSUMES GLOBAL HAS BEEN UPDATED
public class Deliver {
    public static void run() throws GameActionException {
        if (VisionManager.unknownCheeseMine != null) {
            Rat.rc.setIndicatorDot(VisionManager.unknownCheeseMine, 255, 255, 255);
        }

        RobotController rc = Rat.rc;
        int rawCheeseCount = rc.getRawCheese();
        if (VisionManager.allyRatKingLocation.distanceSquaredTo(rc.getLocation()) <= GameConstants.SQUEAK_RADIUS_SQUARED) {
            relayInfo();
            if (rc.canTurn())
                rc.turn(Rat.dirTo(VisionManager.allyRatKingLocation));
            if (rc.canTransferCheese(VisionManager.allyRatKingLocation, rawCheeseCount)) {
                rc.transferCheese(VisionManager.allyRatKingLocation, rawCheeseCount);
            }
        }
        MapLocation allyKingLoc = Global.readRatKingLoc(0);
        rc.setIndicatorDot(allyKingLoc, 0, 0, 255);
        Nav.moveTo(allyKingLoc);
    }

    public static void relayInfo() throws GameActionException {
        if ((Global.readSymmetry() & MapData.symmetry) < Global.readSymmetry())
            Comms.squeakSymmetry(MapData.symmetry);
        if (VisionManager.unknownCheeseMine != null) 
            Comms.squeakCheeseMine(VisionManager.unknownCheeseMine);
    }

    public static boolean check() throws GameActionException {
        return (
            Rat.rc.getRawCheese() >= Constants.CHEESE_RETREAT_LIMIT &&
            Rat.distTo(VisionManager.allyRatKingLocation) <= 1.4f * Math.max(Rat.H, Rat.W) / 2
        );
    }
}
