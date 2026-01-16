package sprint2.Actions;

import sprint2.Helpers.Constants;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.VisionManager;
import sprint2.RatKing.KingManager;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Target;

public class Cat {
    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;
        if (VisionManager.cats.length == 0) return;

        MapLocation catLoc = VisionManager.closestCat.getLocation();
        Direction catDir = Rat.dirTo(catLoc);

        Target.setAwayCatLocation(VisionManager.closestCat.getLocation());

        if (rc.isActionReady()) {
            if (rc.isActionReady() && rc.canTurn() && rc.getCarrying() == null) {
                for (RobotInfo ally: VisionManager.allies) {
                    MapLocation allyLoc = ally.getLocation();
                    if (ally.getHealth() <= 20 && rc.canCarryRat(allyLoc)) {
                        rc.carryRat(allyLoc);
                        rc.turn(catDir);
                        if (rc.canThrowRat()) {
                            rc.throwRat();
                        }
                    } 
                }
            }

            int excess = Math.max(0, rc.getRawCheese() - Constants.CHEESE_DEFAULT_LIMIT);
            if (rc.canAttack(catLoc, excess))
                rc.attack(catLoc, excess);

            // if (fearless() && rc.getRawCheese() == 0 && rc.isActionReady()) {
            //     MapLocation moveLoc = rc.adjacentLocation(catDir);
            //     if (moveLoc.isAdjacentTo(catLoc))
            //         Nav.simpleMove(catDir);
            //     if (rc.canAttack(catLoc))
            //         rc.attack(catLoc);
            // }
        }


    }

    public static boolean fearless() {
        return true;
    }

    public static void blockEnemyWithDirt(MapLocation enemyLoc) throws GameActionException {
        RobotController rc = Rat.rc;
        if (!rc.isActionReady()) return;
        if (enemyLoc == null) return;

        Direction toEnemy = rc.getLocation().directionTo(enemyLoc);
        MapLocation blockLoc = rc.getLocation().add(toEnemy);
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }

        blockLoc = rc.getLocation().add(toEnemy.rotateLeft());
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }

        blockLoc = rc.getLocation().add(toEnemy.rotateRight());
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }
    }
}
