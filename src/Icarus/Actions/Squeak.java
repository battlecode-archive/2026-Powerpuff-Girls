package Icarus.Actions;

import battlecode.common.*;
import Icarus.Helpers.Comms;
import Icarus.Helpers.Constants;
import Icarus.Managers.VisionManager;
import Icarus.Rat;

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
