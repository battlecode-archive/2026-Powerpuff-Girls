package sprint2.Rats;

import sprint2.Rat;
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
        //System.out.println(Global.readRatKingLoc(0));
        // System.out.println(Clock.getBytecodeNum());
        if (Rat.rc.getID() == 11576 && Rat.rc.getRoundNum() == 134)
            System.out.println(Clock.getBytecodesLeft());
        if (VisionManager.enemies.length != 0) {
            rc.setIndicatorString("FIGHT");
            Fight.run();
        }
        else {
            rc.setIndicatorString("MOVE");
            MapLocation exploreLoc = Explore.getExploreTarget();
            rc.setIndicatorDot(exploreLoc, 0, 255, 0);
            Nav.moveTo(exploreLoc);
            // System.out.println(Clock.getBytecodeNum());
        }
        // PLAN WITH BABY RATS: DEVELOP DIFFERENT BEHAVIORS DEPENDING ON AMOUNT OF CHEESE
        
    }

    public void end() throws GameActionException {
        //System.out.println("END TURN");
    }
}
