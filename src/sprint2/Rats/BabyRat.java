package sprint2.Rats;

import sprint2.Rat;
import sprint2.Actions.Cheese;
import sprint2.Actions.Deliver;
import sprint2.Actions.Fight;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Explore;
import sprint2.Helpers.Nav;
import sprint2.Managers.VisionManager;
import battlecode.common.*;
import sprint2.Managers.Global;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
        Global.update();
        MapLocation allyKingLoc = Global.readRatKingLoc(0);
        Explore.getExploreDir(allyKingLoc);
    }

    public void start() throws GameActionException {
        if (Rat.rc.getID() == 11576)
            System.out.println(Clock.getBytecodesLeft());
        super.start();
    }

    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        if (VisionManager.enemies.length != 0)
            Fight.fight();

        Cheese.run();

        if (rc.getRawCheese() >= 20)
            Deliver.run();

        MapLocation exploreLoc = Explore.getExploreTarget();
        rc.setIndicatorDot(exploreLoc, 0, 255, 0);
        Nav.moveTo(exploreLoc);
    }

    public void end() throws GameActionException {
        //System.out.println("END TURN");
    }
}
