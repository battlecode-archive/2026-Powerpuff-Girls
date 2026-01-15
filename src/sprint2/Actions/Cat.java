package sprint2.Actions;

import sprint2.Helpers.Constants;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.VisionManager;

public class Cat {
    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;
        if (VisionManager.cats.length == 0) return;

        MapLocation catLoc = VisionManager.closestCat.getLocation();
        int excess = Math.max(0, rc.getRawCheese() - Constants.CHEESE_DEFAULT_LIMIT);
        if (rc.canAttack(catLoc, excess))
            rc.attack(catLoc, excess);
    }
}
