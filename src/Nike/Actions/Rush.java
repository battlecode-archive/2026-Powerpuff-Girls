package Nike.Actions;

import Nike.Managers.Global;
import Nike.Managers.VisionManager;
import battlecode.common.*;
import Nike.Rat;
import Nike.Helpers.Comms;
import Nike.Helpers.Nav;

public class Rush {
    public static boolean seen = false;
    public static MapLocation oldLoc = null;
    public static void run() throws GameActionException {
        MapLocation map = Global.readEnemyKingLoc();
        if (map == null)
            return;
        if (oldLoc == null || !map.equals(oldLoc)) {
            oldLoc = map;
            seen = false;
        }
        Direction d = Rat.rc.getLocation().directionTo(map);
        RobotInfo rInfo = null;
        if (Rat.rc.getDirection() == d && Rat.rc.getLocation().distanceSquaredTo(map) <= 9) {
            rInfo = Rat.rc.senseRobotAtLocation(map);
        }
        // if our rats are facing the predicted enemy location and there is no rat king on the square
        if (Rat.rc.getDirection() == d &&
            Rat.rc.getLocation().distanceSquaredTo(map) <= 9 &&
            (rInfo == null || rInfo.getType() != UnitType.RAT_KING)) {
            seen = true;
        }
        if (!seen)
            tryRush(map);
        else {
            endRush(VisionManager.allyRatKingLocation);
        }
    }

    public static void tryRush(MapLocation loc) throws GameActionException {  
        System.out.println("RUSHING: " + loc);
        Rat.rc.squeak(0);
        Nav.moveTo(loc);
    }
    public static void endRush(MapLocation loc) throws GameActionException {
        if (VisionManager.allyRatKingLocation.distanceSquaredTo(Rat.rc.getLocation()) < 9) {
            //squeak some info here
            Comms.squeakEnemyKingLoc(new MapLocation(61, 61));
            System.out.println("END RUSH");
            return;
        }
        else {
            Nav.moveTo(VisionManager.allyRatKingLocation);
            return;
        }
    }
}
