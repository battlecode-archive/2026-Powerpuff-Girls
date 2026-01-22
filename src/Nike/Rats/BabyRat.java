package Nike.Rats;

import Nike.Rat;
import Nike.Actions.AttackKing;
import Nike.Actions.Cat;
import Nike.Actions.Cheese;
import Nike.Actions.Deliver;
import Nike.Actions.EnemyAway;
import Nike.Actions.MergeKing;
import Nike.Actions.Save;
import Nike.Actions.Squeak;
import Nike.Actions.ThrowOutsideCombat;
import Nike.Actions.TurnToEnemy;
import Nike.Helpers.Constants;
import Nike.Helpers.Explore;
import Nike.Helpers.Nav;
import Nike.Helpers.Target;
import Nike.Helpers.Vision;
import Nike.Managers.VisionManager;
import Nike.Micro.MicroBabyManager;
import battlecode.common.*;
import Nike.Managers.Global;
import Nike.Managers.MapData;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
        MapData.init();
        VisionManager.init(rc);
        Explore.assignExplore(null, false);
    }

    public void start() throws GameActionException {
        super.start();
        VisionManager.messages = Rat.rc.readSqueaks(Rat.rc.getRoundNum() - 1);
        VisionManager.updateEnemiesAndCats();
        if (TurnToEnemy.run()) 
            VisionManager.updateEnemiesAndCats();
        MapData.update(VisionManager.mapInfos);
    }

    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        boolean beingCarried = rc.isBeingCarried();
        
        // if (VisionManager.closestEnemy != null && VisionManager.closestEnemy.getType() == UnitType.RAT_KING) {
        //     AttackKing.run(VisionManager.closestEnemy);
        //     return;
        // }
        EnemyAway.run();

        if (shouldDoMicro())
            MicroBabyManager.doMicro();
        else {
            VisionManager.updateCheese();
            VisionManager.updateAllies();
            VisionManager.updateKingLocation();
        }

        ThrowOutsideCombat.toss();
        if (MergeKing.buildKing()) return;
        Squeak.squeakBeingCarried(beingCarried);
        Cat.run();

        Cheese.afterPick();
        if (!rc.isActionReady() && !rc.isMovementReady()) return;

        MapLocation rkLoc = VisionManager.allyRatKingLocation;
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