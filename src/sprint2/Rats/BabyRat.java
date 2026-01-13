package sprint2.Rats;

import sprint2.Rat;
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
        System.out.println(Global.readRatKingLoc(0));
        // System.out.println(Clock.getBytecodeNum());
        Nav.moveTo(Explore.getExploreTarget());
        // System.out.println(Clock.getBytecodeNum());
        /*
        PLAN WITH BABY RATS: DEVELOP DIFFERENT BEHAVIORS DEPENDING ON AMOUNT OF CHEESE
        // should call start() again after moving, because need to update vision after moving positions
        */
        // boolean succMove = MovementManager.move();
        // if (succMove)
        //     start();
        // VisionManager.update();
        // ActionManager.doCombatAction();
        // if (!succMove) {
        //     VisionManager.update();
        //     MovementManager.move();
        // }
    }

    public void end() throws GameActionException {
        System.out.println("END TURN");
    }
}
