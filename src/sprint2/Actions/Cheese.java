package sprint2.Actions;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.VisionManager;

// ASSUMES VISION MANAGER HAS BEEN UPDATED
public class Cheese {
    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;
        MapInfo closestCheeseInfo = VisionManager.closestCheese;
        if (closestCheeseInfo != null) {
            MapLocation closestCheeseLoc = closestCheeseInfo.getMapLocation();
            if (rc.canPickUpCheese(closestCheeseLoc))
                rc.pickUpCheese(closestCheeseLoc);
        }
    }
}
