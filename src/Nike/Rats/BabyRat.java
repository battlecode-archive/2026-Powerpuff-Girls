package Nike.Rats;

import Nike.Rat;
import Nike.Actions.Cat;
import Nike.Actions.Cheese;
import Nike.Actions.Deliver;
import Nike.Actions.MergeKing;
import Nike.Actions.Save;
import Nike.Actions.Squeak;
import Nike.Helpers.Constants;
import Nike.Helpers.Explore;
import Nike.Helpers.Micro;
import Nike.Helpers.Nav;
import Nike.Helpers.Target;
import Nike.Managers.VisionManager;
import battlecode.common.*;
import Nike.Managers.Global;
import Nike.Managers.MapData;
import Nike.Managers.MicroManager;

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