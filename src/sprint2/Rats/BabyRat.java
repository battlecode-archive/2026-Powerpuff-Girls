package sprint2.Rats;

import sprint2.Rat;
import sprint2.Actions.Cheese;
import sprint2.Actions.Deliver;
import sprint2.Actions.Fight;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Explore;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Target;
import sprint2.Managers.VisionManager;
import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
        Global.update();
        MapLocation allyKingLoc = Global.readRatKingLoc(0);
        Explore.assignExplore(allyKingLoc);
    }

    public void start() throws GameActionException {
        super.start();
        MapData.symmetry &= Global.readSymmetry();
    }

    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        if (VisionManager.enemies.length != 0)
            Fight.run();

        Cheese.run();

        if (rc.getRawCheese() >= 20)
            Deliver.run();

        MapLocation targetLoc = Target.getTargetLocation();
        rc.setIndicatorDot(targetLoc, 0, 255, 0);
        Nav.moveTo(targetLoc);
    }

    public void end() throws GameActionException {
        if (Clock.getBytecodesLeft() > Constants.BYTECODE_REQ_SYMMETRY) {
            MapData.updateSymmmetry(VisionManager.mapInfos);
        }

    }
}
