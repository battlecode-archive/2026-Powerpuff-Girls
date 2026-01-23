package Adidas.Rats;

import Adidas.Rat;
import Adidas.Actions.AttackKing;
import Adidas.Actions.Cat;
import Adidas.Actions.Cheese;
import Adidas.Actions.Deliver;
import Adidas.Actions.MergeKing;
import Adidas.Actions.Save;
import Adidas.Actions.Squeak;
import Adidas.Actions.ThrowOutsideCombat;
import Adidas.Helpers.BugNavigator;
import Adidas.Helpers.ClosestUnseenEnemy;
import Adidas.Helpers.Comms;
import Adidas.Helpers.Constants;
import Adidas.Helpers.Explore;
import Adidas.Helpers.Nav;
import Adidas.Helpers.Target;
import Adidas.Helpers.Vision;
import Adidas.Managers.VisionManager;
import Adidas.Micro.MicroBabyManager;
import battlecode.common.*;
import Adidas.Managers.Global;
import Adidas.Managers.MapData;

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

        MapLocation enemyLoc = ClosestUnseenEnemy.run();
        if (enemyLoc != null && !rc.getLocation().equals(enemyLoc)) {
            if (
                (
                    VisionManager.closestEnemy == null ||
                    Rat.distTo(enemyLoc) < Rat.distTo(VisionManager.closestEnemy.getLocation()) + 1
                ) &&
                Rat.distTo(enemyLoc) < Constants.ALLY_ASSIST_RANGE
            ) {
                if (rc.canTurn()) rc.turn(Rat.dirTo(enemyLoc));
                VisionManager.updateEnemiesAndCats();
                if (VisionManager.closestEnemy == null)
                    BugNavigator.moveTo(enemyLoc);
            }
        }
            
        MapData.update(VisionManager.mapInfos);           
    }

    public void turn() throws GameActionException {
        RobotController rc = Rat.rc;
        boolean beingCarried = rc.isBeingCarried();
        
        // if (VisionManager.closestEnemy != null && VisionManager.closestEnemy.getType() == UnitType.RAT_KING) {
        //     AttackKing.run(VisionManager.closestEnemy);
        //     return;
        // }

        if (VisionManager.closestEnemy != null && shouldDoMicro(VisionManager.closestEnemy.getLocation())) {
            MicroBabyManager.doMicro();
            Comms.squeakEnemyBabyRatLocation(VisionManager.closestEnemy.getLocation());
        }
        else {
            VisionManager.updateCheese();
            VisionManager.updateAllies();
            VisionManager.updateKingLocation();
        }

        ThrowOutsideCombat.toss();
        if (MergeKing.buildKing()) return;
        Squeak.squeakBeingCarried(beingCarried);
        //perhaps change the conditions for Cat.run -- 
        
        if (Cat.run())
            return;
        
        Cheese.afterPick();
        Deliver.transmit(VisionManager.allyRatKingLocation);
        if (!rc.isActionReady() && !rc.isMovementReady()) return;

        MapLocation rkLoc = VisionManager.allyRatKingLocation;
        if (Global.readAlarm() > 0 && rc.getLocation().distanceSquaredTo(rkLoc) <= Constants.EMERGENCY_RADIUS_SQUARED) {
            Nav.moveTo(rkLoc);
            Cheese.afterPick();
        }
        else {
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

    public boolean shouldDoMicro(MapLocation closestEnemyLoc) throws GameActionException {
        if (VisionManager.enemies.length == 0) return false;
        
        Direction toAllyKing = Rat.dirTo(VisionManager.allyRatKingLocation);
        Direction toClosestEnemy = Rat.dirTo(closestEnemyLoc);
        int distToClosestEnemy = Rat.distTo(closestEnemyLoc);

        return !(
            Deliver.check() &&
            (
                toAllyKing != toClosestEnemy &&
                toAllyKing != toClosestEnemy.rotateLeft() &&
                toAllyKing != toClosestEnemy.rotateRight()
            ) &&
            distToClosestEnemy >= Constants.ALLY_ASSIST_RANGE
        );
    }
}
