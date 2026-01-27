package sprint2.Rats;

import sprint2.Rat;
import sprint2.Actions.Cat;
import sprint2.Actions.Cheese;
import sprint2.Actions.Deliver;
import sprint2.Actions.MergeKing;
import sprint2.Actions.Save;
import sprint2.Actions.Squeak;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Explore;
import sprint2.Helpers.Micro;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Target;
import sprint2.Managers.VisionManager;
import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Managers.MicroManager;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
        Global.update();
        Explore.assignExplore(null, false);
    }

    public void start() throws GameActionException {
        super.start();
    }
    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;

        MapLocation rkLoc = Global.readRatKingLoc(0);
        
        boolean beingCarried = rc.isBeingCarried();

        // if (VisionManager.closestEnemy != null) {
        //     rc.setIndicatorDot(VisionManager.closestEnemy.getLocation(), 255, 255, 0);
        //     Direction d = Micro.escapeEnemyVisionDirection(VisionManager.closestEnemy);
        //     if (d != null) {
        //         MapLocation newloc = Rat.rc.getLocation().add(d);
        //         rc.setIndicatorDot(newloc, 122, 122, 122);
        //     }
        // } 

        // Squeak.runSqueakEnemyKing();
        if (MergeKing.buildKing())
            return;
        Squeak.squeakBeingCarried(beingCarried);
        Cat.run();

        MicroManager.fight();

        if (Global.readAlarm() > 0 && rc.getLocation().distanceSquaredTo(rkLoc) <= Constants.EMERGENCY_RADIUS_SQUARED) {
            Nav.moveTo(rkLoc);
            Cheese.afterPick();
            Deliver.transmit(rkLoc);
        }
        else {
            Deliver.transmit(rkLoc);
            if (Save.check())
                Save.run();
            if (Deliver.check())
                Deliver.run();
            else if (Cheese.check()) {
                Cheese.run();           
            } else {
                MapLocation targetLoc = Target.getTargetLocation();
                // if (VisionManager.learnedEnemyKingLocation != null)
                //     targetLoc = VisionManager.learnedEnemyKingLocation;
                rc.setIndicatorDot(targetLoc, 0, 255, 0);
                
                Nav.moveTo(targetLoc);
            }
        }

        Cheese.afterPick();
    }

    public void end() throws GameActionException {
        if (Clock.getBytecodesLeft() > Constants.BYTECODE_REQ_SYMMETRY) {
            MapData.updateSymmmetry(VisionManager.mapInfos);
        }

    }
}