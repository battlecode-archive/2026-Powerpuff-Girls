package sprint2.Actions;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Vision;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.RatKing.KingManager;


public class MergeKing {
    public static boolean buildKing() throws GameActionException {
        int idx = Global.readBuildKingFlag();
        // return if no need to build king
        if (idx == 1023)
            return false;
        //System.out.println(idx);
        MapLocation loc = Global.readRatKingLoc(idx);
        // if we are already there or we're out of range to build the rat king
        if (Rat.rc.getLocation().distanceSquaredTo(loc) > 100)
            return false;
        if (loc.equals(Rat.rc.getLocation())) {
            if (Rat.rc.canBecomeRatKing()) {
                Rat.rc.becomeRatKing();
            }
            return true;
        }
        else if (Rat.rc.getLocation().isAdjacentTo(loc) && !Rat.rc.canMove(Rat.rc.getLocation().directionTo(loc))) {
            if (Rat.rc.canBecomeRatKing()) {
                Rat.rc.becomeRatKing();
            }
            return true;
        }
        else {
            Nav.moveTo(loc);
        }
        return false;
    }
}
