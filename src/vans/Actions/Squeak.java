package vans.Actions;

import battlecode.common.*;
import vans.Helpers.Comms;
import vans.Helpers.Constants;
import vans.Managers.VisionManager;
import vans.Rat;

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
