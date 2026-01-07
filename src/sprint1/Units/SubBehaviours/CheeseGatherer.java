package sprint1.Units.SubBehaviours;

import battlecode.common.*;
import sprint1.Navigation.BugNav;

public class CheeseGatherer extends SubBehaviour{
    MapLocation dest;
    public CheeseGatherer(RobotController robot) {
        super(robot);
        dest = new MapLocation(rc.getMapWidth()/2, rc.getMapHeight()/2);
    }

    @Override
    public void turn() {
        // do cheese gathering behaviour here

        
        if (rc.getRawCheese() < 40) {
            // check vision radius for cheese mines
            MapInfo[] nearbyMapInfo = rc.senseNearbyMapInfos();
            MapLocation nearbyCheese = null;
            if (nearbyCheese == null) {
                for (int i = 0; i < nearbyMapInfo.length; i ++) {
                    if (nearbyMapInfo[i].getCheeseAmount() > 0) {
                        nearbyCheese = nearbyMapInfo[i].getMapLocation();
                        dest = nearbyCheese;
                    }
                }
            }
            BugNav.BugNav1(rc, dest);
        }
        // if holding enough cheese, bring it back to our noble and elegant rat king
        else {
            BugNav.BugNav1(rc, new MapLocation(0, 0));
        }
        if (rc.canPickUpCheese(dest)) {
            try {
                rc.pickUpCheese(dest);
            } catch (GameActionException e) {

            }
        }
    }
}
