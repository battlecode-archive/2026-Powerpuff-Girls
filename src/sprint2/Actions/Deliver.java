package sprint2.Actions;

import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Rat;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Nav;
import sprint2.Managers.VisionManager;

// ASSUMES GLOBAL HAS BEEN UPDATED
public class Deliver {
    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;
        int rawCheeseCount = rc.getRawCheese();
        if (VisionManager.allyRatKingLocation != null) {
            if (rc.canTransferCheese(VisionManager.allyRatKingLocation, rawCheeseCount)) {
                rc.transferCheese(VisionManager.allyRatKingLocation, rawCheeseCount);
            }
            relayInfo();
        }
        MapLocation allyKingLoc = Global.readRatKingLoc(0);
        rc.setIndicatorDot(allyKingLoc, 0, 0, 255);
        Nav.moveTo(allyKingLoc);
    }

    public static void relayInfo() throws GameActionException {
        if ((Global.readSymmetry() & MapData.symmetry) < Global.readSymmetry()) {
            Comms.squeakSymmetry(MapData.symmetry);
        }   
    }
}
