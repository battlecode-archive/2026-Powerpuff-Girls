package Vans.Actions;

import battlecode.common.*;
import Vans.Helpers.Comms;
import Vans.Helpers.Constants;
import Vans.Managers.VisionManager;
import Vans.Rat;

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
