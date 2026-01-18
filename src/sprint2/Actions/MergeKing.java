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
        // MapLocation loc = Global.readRatKingLoc(idx);
        // // if we are already there
        // if (loc == Rat.rc.getLocation())
        //     return;
        // else
        //     Nav.moveTo(loc);

        // if (Rat.rc.getLocation() == loc && Rat.rc.canBuildRat(loc)) {
        //     Rat.rc.buildRat(loc);
        // }
    }
}
