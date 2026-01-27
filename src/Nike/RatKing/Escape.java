package Nike.RatKing;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Helpers.Nav;
import Nike.Managers.VisionManager;
import Nike.Rats.RatKing;
import Nike.Utils.Calc;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Escape {
    public static void fleeCat() throws GameActionException {        
        if (!Rat.rc.isMovementReady()) return;
        Direction fleeDirection = null;

        if (VisionManager.closestCat == null) {
            if (RatKing.turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT)
                fleeDirection = Rat.dirTo(VisionManager.lastSeenClosestCat.getLocation()).opposite();
        }
        else
            fleeDirection = Rat.rc.getLocation().directionTo(VisionManager.closestCat.getLocation()).opposite();
        
        if (fleeDirection == null || fleeDirection == Direction.CENTER) return;

        removeDirtInWay(fleeDirection);
        Nav.fuzzyMove(fleeDirection);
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

    public static void removeDirtInWay(Direction d) throws GameActionException {
        RobotController rc = Rat.rc;
        if (!rc.isActionReady()) return;
        if (d == null || d == Direction.CENTER) return;

        boolean diagonal = 
            d == Direction.NORTHEAST ||
            d == Direction.NORTHWEST ||
            d == Direction.SOUTHEAST ||
            d == Direction.SOUTHWEST;


        MapLocation currentLoc = rc.getLocation();
        MapLocation twoTilesAhead = currentLoc.add(d).add(d);
        MapLocation[] dirtSpots;


        if (!diagonal) { // break only 3 blocks
            dirtSpots = new MapLocation[] {
                twoTilesAhead, 
                twoTilesAhead.add(d.rotateLeft().rotateLeft()), 
                twoTilesAhead.add(d.rotateRight().rotateRight())
            };
            for (MapLocation spot : dirtSpots) {
                if (rc.canRemoveDirt(spot)) {
                    rc.removeDirt(spot);
                    return;
                }
            }
        }
        else { // break 5 blocks around
            dirtSpots = new MapLocation[] {
                twoTilesAhead,
                twoTilesAhead.add(d.opposite().rotateLeft()),
                twoTilesAhead.add(d.opposite().rotateRight()),
                twoTilesAhead.add(d.opposite().rotateLeft()).add(d.opposite().rotateLeft()),
                twoTilesAhead.add(d.opposite().rotateRight()).add(d.opposite().rotateRight())
            };
        }

        for (MapLocation spot : dirtSpots) {
            if (rc.canRemoveDirt(spot)) {
                rc.removeDirt(spot);
                return;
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
