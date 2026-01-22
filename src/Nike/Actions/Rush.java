package Nike.Actions;

import Nike.Managers.Global;
import battlecode.common.*;
import Nike.Rat;
import Nike.Helpers.Nav;

public class Rush {
    public static boolean run() throws GameActionException {
        MapLocation map = Global.readEnemyKingLoc();
        if (map == null)
            return false;
        Direction d = Rat.rc.getLocation().directionTo(map);
        if (Rat.rc.getDirection() == d && Rat.rc.getLocation().distanceSquaredTo(map) <= 16 && 
            (Rat.rc.senseRobotAtLocation(map) == null || Rat.rc.senseRobotAtLocation(map).getType() != UnitType.RAT_KING)) {
            System.out.println("early return");
            return false;
        }
        else if (map != null) {
            System.out.println("RUSHING");
            Nav.moveTo(map);
            return true;
        }
        return false;
    }
}
