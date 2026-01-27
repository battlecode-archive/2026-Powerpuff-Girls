package fighter.Rats;

import fighter.Rat;
import fighter.Actions.Cat;
import fighter.Actions.Cheese;
import fighter.Actions.Deliver;
import fighter.Actions.MergeKing;
import fighter.Actions.Save;
import fighter.Actions.Squeak;
import fighter.Actions.ThrowOutsideCombat;
import fighter.Helpers.Constants;
import fighter.Helpers.Explore;
import fighter.Helpers.Nav;
import fighter.Helpers.Target;
import fighter.Helpers.Vision;
import fighter.Managers.VisionManager;
import fighter.Micro.MicroBabyManager;
import battlecode.common.*;
import fighter.Managers.Global;
import fighter.Managers.MapData;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
        MapData.init();
        VisionManager.init(rc);
        Explore.assignExplore(null, false);
    }

    public void start() throws GameActionException {
        super.start();
        VisionManager.updateEnemiesAndCats();
        MapData.update(VisionManager.mapInfos);
    }
    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation rkLoc = VisionManager.allyRatKingLocation;
        boolean beingCarried = rc.isBeingCarried();
        if (shouldDoMicro())
            MicroBabyManager.doMicro();
        else {
            VisionManager.updateCheese();
            VisionManager.updateAllies();
            VisionManager.updateKingLocation();
        }
        ThrowOutsideCombat.toss();
        if (MergeKing.buildKing())
            return;
        Squeak.squeakBeingCarried(beingCarried);
        Cat.run();

        Cheese.afterPick();
        if (!rc.isActionReady() && !rc.isMovementReady()) return;

        if (Global.readAlarm() > 0 && rc.getLocation().distanceSquaredTo(rkLoc) <= Constants.EMERGENCY_RADIUS_SQUARED) {
            Nav.moveTo(rkLoc);
            Cheese.afterPick();
            Deliver.transmit(rkLoc);
        }
        else {
            Deliver.transmit(rkLoc);
            // if (Save.check())
            //     Save.run();
            if (Cheese.check())
                Cheese.run();
            else if (Deliver.check()) {
                Deliver.run();           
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

    public boolean shouldDoMicro() throws GameActionException {
        if (VisionManager.enemies.length == 0) return false;
        
        Direction toAllyKing = Rat.dirTo(VisionManager.allyRatKingLocation);
        Direction toClosestEnemy = Rat.dirTo(VisionManager.closestEnemy.getLocation());
        int distToClosestEnemy = Rat.distTo(VisionManager.closestEnemy.getLocation());
        return !(
            Deliver.check() &&
            (
                toAllyKing != toClosestEnemy &&
                toAllyKing != toClosestEnemy.rotateLeft() &&
                toAllyKing != toClosestEnemy.rotateRight()
            ) &&
            distToClosestEnemy >= 9
        );
    }
}