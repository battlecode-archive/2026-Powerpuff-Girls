package sprint1.Units;
import sprint1.Creature;

import battlecode.common.*;
import sprint1.Navigation.BugNav;

public class Baby_Rat extends Creature {
    boolean runOnce = false;

    public Baby_Rat(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void turn() throws GameActionException {

        /**
         * check vision radius for cheese mines
         */
        // MapInfo[] nearbyMapInfo = rc.senseNearbyMapInfos();
        // MapLocation nearbyCheeseMine = null;
        // for (int i = 0; i < nearbyMapInfo.length; i ++) {
        //     if (nearbyMapInfo[i].hasCheeseMine()) {
        //         nearbyCheeseMine = nearbyMapInfo[i].getMapLocation();
        //     }
        // }
        // if (nearbyCheeseMine != null)
        //     BugNav.BugNav1(rc, nearbyCheeseMine);
        // // Try to move forward one step.
        // else if (rc.canMoveForward()) {
        //     rc.moveForward();
        // } else {
        //     // If we can't move forward, try to turn a random direction.
        //     int randomDirection = rng.nextInt(8);
            
        //     if (rc.canTurn()) {
        //         rc.turn(directions[randomDirection]);
        //     }
        // }
        BugNav.BugNav1(rc, new MapLocation(0, 29));
        //System.out.println("Running BugNav");
    }
}