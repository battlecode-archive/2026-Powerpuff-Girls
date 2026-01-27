package Finals.Actions;

import battlecode.common.*;
import Finals.Helpers.Comms;
import Finals.Helpers.Constants;
import Finals.Managers.VisionManager;
import Finals.Rat;

public class Squeak {

    public static void runSqueakCombat() throws GameActionException {
        if (VisionManager.closestEnemy != null) {

        }
    }

    public static void squeakBeingCarried(boolean carried) throws GameActionException {
        if (carried) {
            MapLocation currentLoc = Rat.rc.getLocation();
            Comms.squeakBeingCarried(currentLoc); 
        }
    }
}
