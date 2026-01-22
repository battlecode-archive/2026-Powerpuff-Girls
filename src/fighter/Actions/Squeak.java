package fighter.Actions;

import battlecode.common.*;
import fighter.Helpers.Comms;
import fighter.Helpers.Constants;
import fighter.Managers.VisionManager;
import fighter.Rat;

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
