package fighter.Actions;

import battlecode.common.*;
import fighter.Rat;
import fighter.Helpers.Nav;
import fighter.Helpers.Vision;
import fighter.Managers.Global;
import fighter.Managers.VisionManager;
import fighter.RatKing.KingManager;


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
            if (Rat.rc.canTurn()) {
                Direction d = loc.directionTo(Rat.rc.getLocation());
                if (d != Direction.CENTER)
                    Rat.rc.turn(d);
            }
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
