package Nike.Actions;

import battlecode.common.*;
import Nike.Helpers.Comms;
import Nike.Helpers.Constants;
import Nike.Managers.VisionManager;
import Nike.Rat;

public class Squeak {

    public static void runSqueakCombat() throws GameActionException {
        if (VisionManager.closestEnemy != null) {

        }
    }

    public static void squeakBeingCarried(boolean carried) throws GameActionException {
        if (carried) {
            MapLocation currentLoc = Rat.rc.getLocation();
            Comms.squeakEnemyBabyRatLocation(currentLoc);
        }
    }
}
