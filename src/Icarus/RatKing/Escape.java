package Icarus.RatKing;

import Icarus.Rat;
import Icarus.Helpers.Constants;
import Icarus.Helpers.Nav;
import Icarus.Managers.VisionManager;
import Icarus.Rats.RatKing;
import Icarus.Utils.Calc;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Escape {
    public static void fleeCat() throws GameActionException {
        if (!Rat.rc.isMovementReady()) return;
        if (VisionManager.closestCat == null) {
            if (RatKing.turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT)
                Nav.fuzzyMove(Rat.dirTo(VisionManager.lastSeenClosestCat.getLocation()).opposite());
        }
        else {
            Direction dirToCat = Rat.rc.getLocation().directionTo(VisionManager.closestCat.getLocation());
            Nav.fuzzyMove(dirToCat.opposite());
        }
    }

    public static void fleeEnemy() throws GameActionException {
        if (VisionManager.closestEnemy != null) {
            Nav.fuzzyMove(Rat.dirTo(VisionManager.closestEnemy.getLocation()).opposite());
        }
    }

    public static void blockEnemyWithDirt(MapLocation enemyLoc) throws GameActionException {
        RobotController rc = Rat.rc;
        if (!rc.isActionReady()) return;
        if (enemyLoc == null) return;

        Direction toEnemy = rc.getLocation().directionTo(enemyLoc);
        MapLocation blockLoc = rc.getLocation().add(toEnemy).add(toEnemy);
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }

        blockLoc = rc.getLocation().add(toEnemy).add(toEnemy.rotateLeft());
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }

        blockLoc = rc.getLocation().add(toEnemy).add(toEnemy.rotateRight());
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }
    }

    public static void removeSurroundingDirt() throws GameActionException {
        RobotController rc = Rat.rc;
        if (rc.getAllCheese() > Constants.DANGER_CHEESE_THRESHOLD && rc.isActionReady()) {
            for (MapInfo mapInfo: VisionManager.mapInfos) {
                if (mapInfo.isDirt()) {
                    if (rc.canRemoveDirt(mapInfo.getMapLocation()))
                        rc.removeDirt(mapInfo.getMapLocation());
                }
            }
        }
    }

    public static void killEnemyBabyRat() throws GameActionException {
        RobotController rc = Rat.rc;
        if (            
            VisionManager.enemies.length == 1 &&
            VisionManager.closestEnemy.getHealth() <= 30 &&
            rc.getAllCheese() >= 500  &&
            rc.isActionReady()
        ) {
            MapLocation closestEnemyLoc = VisionManager.closestEnemy.getLocation();
            int cheeseAmt = Calc.cheeseForDamage(VisionManager.closestEnemy.getHealth());

            if (rc.getLocation().isAdjacentTo(closestEnemyLoc)) {
                if (rc.canAttack(closestEnemyLoc, cheeseAmt)) {
                    rc.attack(closestEnemyLoc, cheeseAmt);
                    System.out.println("BOOOM");
                }
            } else {
                Direction dir = Rat.dirTo(closestEnemyLoc);
                MapLocation next = rc.getLocation().add(dir);
                if (
                    rc.canMove(dir) &&
                    next.isAdjacentTo(closestEnemyLoc) 
                ) {
                    rc.move(dir);
                    rc.attack(closestEnemyLoc, cheeseAmt);
                    System.out.println("BOOOM");
                }
            }
        }
    }
}
