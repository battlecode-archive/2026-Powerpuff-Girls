package sprint2.Rats;

import sprint2.Rat;
import sprint2.Actions.Cat;
import sprint2.Actions.Cheese;
import sprint2.Actions.Combine;
import sprint2.Actions.Deliver;
import sprint2.Actions.Fight;
import sprint2.Actions.Squeak;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Comms;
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
        Explore.assignExplore(null);
    }

    public void start() throws GameActionException {
        super.start();
    }
    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation rkLoc = Global.readRatKingLoc(0);
        int idx = Global.readBuildKingFlag();
        //Combine.buildRatKing(idx);

        //Squeak.runSqueakEnemyKing();
        Fight.runRetreat();
        if (Global.readAlarm() > 0 && rc.getLocation().distanceSquaredTo(rkLoc) <= Constants.EMERGENCY_RADIUS_SQUARED ||
                rc.getCarrying() != null) {
            
            if (VisionManager.targetEnemy != null || VisionManager.enemies.length != 0 && VisionManager.closestEnemy.getLocation().distanceSquaredTo(rkLoc) <= Constants.EMERGENCY_RADIUS_SQUARED ||
                rc.getCarrying() != null) {
                Fight.runRetreat();
            }
            else {
                Nav.moveTo(rkLoc);
            }
        }
        else {
            if (Deliver.check() && (VisionManager.unknownCheeseMine != null && Rat.rc.getHealth() <= 40))
                Deliver.run();

            if ((VisionManager.targetEnemy != null || VisionManager.closestEnemy != null && Rat.distTo(VisionManager.closestEnemy.getLocation()) < 16) || rc.getCarrying() != null)
                Fight.runRetreat();

            Cat.run();

            Cheese.run();

            if (rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT)
                Deliver.run();

            // Avoid Cats
            if (VisionManager.closestCat != null)
                Target.setAwayCatLocation(VisionManager.closestCat.getLocation());
            VisionManager.update();
        

            MapLocation targetLoc = Target.getTargetLocation();
            if (VisionManager.learnedEnemyKingLocation != null)
                targetLoc = VisionManager.learnedEnemyKingLocation;
            rc.setIndicatorDot(targetLoc, 0, 255, 0);
            Nav.moveTo(targetLoc);
        }

    }

    public void end() throws GameActionException {
        if (Clock.getBytecodesLeft() > Constants.BYTECODE_REQ_SYMMETRY) {
            MapData.updateSymmmetry(VisionManager.mapInfos);
        }

    }
}
