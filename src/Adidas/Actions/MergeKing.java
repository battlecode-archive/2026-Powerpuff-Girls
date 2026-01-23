package Adidas.Actions;

import battlecode.common.*;
import Adidas.Rat;
import Adidas.Helpers.Constants;
import Adidas.Helpers.Nav;
import Adidas.Helpers.Vision;
import Adidas.Managers.Global;
import Adidas.Managers.VisionManager;
import Adidas.RatKing.KingManager;


public class MergeKing {
    public static boolean buildKing() throws GameActionException {
        if (Deliver.hasInfoToRelay()) return false;
        // do not attempt to use this rat for making kings if it is currently close to a cat
        if (VisionManager.closestCat != null && Rat.rc.getLocation().distanceSquaredTo(VisionManager.closestCat.getLocation()) <= 5) return false;
        int idx = Global.readBuildKingFlag();
        // return if no need to build king
        if (idx == 1023)
            return false;
        //System.out.println(idx);
        MapLocation loc = Global.readRatKingLoc(idx);
        // if we are already there or we're out of range to build the rat king
        if (Rat.rc.getLocation().distanceSquaredTo(loc) > Constants.MERGE_RAT_DISTANCE)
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
