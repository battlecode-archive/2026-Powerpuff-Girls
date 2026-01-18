package sprint2.Actions;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Vision;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.RatKing.KingManager;


public class MergeKing {
    public static void buildKing() throws GameActionException {
        int idx = Global.readBuildKingFlag();
        //System.out.println("index to build to " + idx);
        // return if no need to build king
        if (idx == 1023)
            return;
        //System.out.println(idx);
        MapLocation loc = Global.readRatKingLoc(idx);
        // if we are already there
        if (loc.equals(Rat.rc.getLocation()))
            return;
        else if (Rat.rc.getLocation().isAdjacentTo(loc) && !Rat.rc.canMove(Rat.rc.getLocation().directionTo(loc)))
            return;
        else {
            //Rat.rc.setIndicatorDot(loc, 255, 0, 0);
            //System.out.println(loc);
            Nav.moveTo(loc);
        }
        if (Rat.rc.canBecomeRatKing()) {
            Rat.rc.becomeRatKing();
        }
        return;
    }
}
