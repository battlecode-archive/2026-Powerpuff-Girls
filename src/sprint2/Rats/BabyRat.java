package sprint2.Rats;

import sprint2.Rat;
import sprint2.Actions.Cheese;
import sprint2.Actions.Deliver;
import sprint2.Actions.Fight;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Explore;
import sprint2.Helpers.Nav;
import sprint2.Managers.VisionManager;
import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
        Global.update();
        MapLocation allyKingLoc = Global.readRatKingLoc(0);
        Explore.getExploreDir(allyKingLoc);
    }

    public void start() throws GameActionException {
        super.start();
        MapData.symmetry &= Global.readSymmetry();
    }

    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        rc.setIndicatorString(MapData.symmetry+"");
        if (VisionManager.enemies.length != 0)
            Fight.run();

        Cheese.run();

        if (rc.getRawCheese() >= 20)
            Deliver.run();

        MapLocation exploreLoc = Explore.getExploreTarget();
        rc.setIndicatorDot(exploreLoc, 0, 255, 0);
        Nav.moveTo(exploreLoc);
    }

    public void end() throws GameActionException {
        if (Clock.getBytecodesLeft() > Constants.BYTECODE_REQ_SYMMETRY) {
            System.out.println("CHECKED");
            MapData.updateSymmmetry(VisionManager.mapInfos);
        }

    }
}
