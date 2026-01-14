package sprint2.Rats;

import sprint2.Rat;
import sprint2.Behaviors.Fight;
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
        super.start();
    }

    public void turn() throws GameActionException {
        //System.out.println(Global.readRatKingLoc(0));
        // System.out.println(Clock.getBytecodeNum());
        if (VisionManager.enemies.length != 0)
            Fight.fight();
        MapLocation exploreLoc = Explore.getExploreTarget();
        rc.setIndicatorDot(exploreLoc, 0, 255, 0);
        Nav.moveTo(exploreLoc);
        // System.out.println(Clock.getBytecodeNum());
        
        // PLAN WITH BABY RATS: DEVELOP DIFFERENT BEHAVIORS DEPENDING ON AMOUNT OF CHEESE
        
    }

    public void end() throws GameActionException {
        //System.out.println("END TURN");
    }
}
