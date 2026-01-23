package Adidas.Actions;

import battlecode.common.*;
import Adidas.Helpers.Comms;
import Adidas.Helpers.Constants;
import Adidas.Managers.VisionManager;
import Adidas.Rat;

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
