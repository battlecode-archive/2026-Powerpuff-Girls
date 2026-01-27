package Finals.Macro;

import battlecode.common.*;
import Finals.Rat;
import Finals.Helpers.Nav;

public class Target {
    public static MapLocation targetLocation;
    public static int targetSetRound = 0;

    public static void setTarget(MapLocation target) {
        targetLocation = target;
        targetSetRound = Rat.rc.getRoundNum();
    }

    public static MapLocation getTarget() {
        return targetLocation;
    }

    public static void run() throws GameActionException {
        Rat.rc.setIndicatorLine(Rat.rc.getLocation(), targetLocation, 255, 255, 255);
        Nav.moveTo(targetLocation);
    }

    public static int roundsOnTarget() {
        return Rat.rc.getRoundNum() - targetSetRound;
    }
}
