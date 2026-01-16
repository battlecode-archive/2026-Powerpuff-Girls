package sprint2.Managers;

import sprint2.Utils.RNG;
import battlecode.common.*;
import sprint2.Helpers.Combat;
import sprint2.Helpers.Constants;

public class ActionManager {
    private static RobotController rc;
    private static int maxTrap;
    public static void init(RobotController robot) {
        rc = robot;
        maxTrap = 0;
    }
    public static boolean doFightAction() throws GameActionException {
        if (rc.getLocation().distanceSquaredTo(VisionManager.allyRatKingLocation) <= 49)
            return doDefenseAction();
        return doCombatAction();
    }
    // action to be used for rats in combat
    // maybe add a check here for so we don't accidently throw in direction of our rat king
    // can return a true or false to see if action was performed
    public static boolean doCombatAction() throws GameActionException {
        
        // if carrying and closestEnemy is null
        if (VisionManager.closestEnemy == null && rc.canThrowRat()) {
            if (rc.canThrowRat())
                rc.throwRat();
            return true;
        }
        else if (VisionManager.closestEnemy == null) {
            // return here? maybe place a trap? 
            return false;
        }
        // if not next to enemy, place a trap in the direction of the enemy
        MapLocation location = rc.getLocation();
        MapLocation enemyLocation = VisionManager.closestEnemy.getLocation();
        Direction d = location.directionTo(enemyLocation);
        // if can carry enemy rat, do it
        if (rc.canCarryRat(enemyLocation)) {
            rc.carryRat(enemyLocation);
            return true;
        }
        // if can throw a rat at enemy, do it
        // maybe add a check here for so we don't accidently throw in direction of our rat king
        if (rc.canThrowRat()) {
            // turn at the nearest enemy if possible
            if (rc.canTurn())
                rc.turn(d);
            if (rc.canThrowRat())
                rc.throwRat();
            return true;
        }
        
        // if closestEnemy is RAT_KING
        if (VisionManager.closestEnemy.type == UnitType.RAT_KING) {
            rc.setIndicatorLine(rc.getLocation(), VisionManager.closestEnemy.getLocation(), 255, 0, 0);
            Direction dirRatKing = rc.getLocation().directionTo(VisionManager.closestEnemy.getLocation());
            MapLocation ratKingAdj = VisionManager.closestEnemy.getLocation().add(dirRatKing.opposite());
            if (rc.getLocation().isAdjacentTo(ratKingAdj)) {
                if (rc.canAttack(ratKingAdj, 10)) {
                    rc.attack(ratKingAdj, 10);
                    return true;
                }
                else if (rc.canAttack(ratKingAdj)) {
                    rc.attack(ratKingAdj);
                    return true;
                }
            }
        }
        // place a trap if one block of distance between rat and enemy
        // the idea behind this is that if we move, then place a trap and end our turn
        // on the enemy rats turn, they will walk towards our rat to attack and land on the trap
        if (location.distanceSquaredTo(enemyLocation) > 2 && location.distanceSquaredTo(enemyLocation) < 9) {
            int chance = RNG.rng.nextInt(1);
            if (
                rc.canPlaceRatTrap(location.add(d)) && chance == 0 && (
                    rc.getAllCheese() > 1700 ||
                    (rc.getCurrentRatCost() > 2 * 20) ||
                    (rc.getRawCheese() >= 30 && maxTrap <= Constants.MAX_TRAPS_PER_RAT)
                )
            ) {
                maxTrap ++;
                rc.placeRatTrap(location.add(d));
                return true;
            }
        }
        // if can kill enemy rat with one bite, do it
        if (VisionManager.closestEnemy.getHealth() <= 14 && rc.canAttack(enemyLocation, 10)) {
            rc.attack(enemyLocation, 10);
            return true;
        }
        // if can attack the enemy rat, do it
        else if (rc.canAttack(enemyLocation, rc.getRawCheese())) {
            rc.attack(enemyLocation, rc.getRawCheese());
            return true;
        }
        
        return false;
    }
    // action to be used for rats defending rat king
    public static boolean doDefenseAction() throws GameActionException {
        if (rc.getCarrying() != null) {
            if (rc.canTurn()) {
                rc.turn(rc.getLocation().directionTo(VisionManager.allyRatKingLocation).opposite());
                if (rc.canThrowRat())
                    rc.throwRat();
            }
            return false;
        }
        if (VisionManager.closestEnemy == null)
            return false;
        // if closestEnemy is RAT_KING
        else if (VisionManager.closestEnemy.type == UnitType.RAT_KING) {
            rc.setIndicatorLine(rc.getLocation(), VisionManager.closestEnemy.getLocation(), 255, 0, 0);
            Direction dirRatKing = rc.getLocation().directionTo(VisionManager.closestEnemy.getLocation());
            MapLocation ratKingAdj = VisionManager.closestEnemy.getLocation().add(dirRatKing.opposite());
            if (rc.getLocation().isAdjacentTo(ratKingAdj)) {
                if (rc.canAttack(ratKingAdj, 10)) {
                    rc.attack(ratKingAdj, 10);
                    return true;
                }
                else if (rc.canAttack(ratKingAdj)) {
                    rc.attack(ratKingAdj);
                    return true;
                }
            }
        }
        // carry enemy rat if no ally rats are between enemy rat and rat king
        else if (Combat.enemyIsUndefendedTowardsKing(VisionManager.allies, VisionManager.closestEnemy, rc.getLocation(), VisionManager.allyRatKingLocation) 
                    && rc.canCarryRat(VisionManager.closestEnemy.getLocation())) {
            if (rc.getLocation().isAdjacentTo(VisionManager.closestEnemy.getLocation())) {
                rc.carryRat(VisionManager.closestEnemy.getLocation());
                return true;
            }
        }
        else if (VisionManager.closestEnemy.getHealth() >= 14 && rc.canAttack(VisionManager.closestEnemy.getLocation(), 10) 
                && rc.getLocation().isAdjacentTo(VisionManager.closestEnemy.getLocation())) {
            rc.attack(VisionManager.closestEnemy.getLocation(), 10);
            return true;    
        }
        else if (rc.canAttack(VisionManager.closestEnemy.getLocation(), rc.getRawCheese()) && rc.getLocation().isAdjacentTo(VisionManager.closestEnemy.getLocation())) {
                rc.attack(VisionManager.closestEnemy.getLocation(), rc.getRawCheese());
            return true;
        }
        MapLocation location = rc.getLocation();
        MapLocation enemyLocation = VisionManager.closestEnemy.getLocation();
        Direction d = location.directionTo(enemyLocation);
        // if (location.distanceSquaredTo(enemyLocation) > 2 && location.distanceSquaredTo(enemyLocation) < 9) {
        //     int chance = RNG.rng.nextInt(1);
        //     if (rc.canPlaceRatTrap(location.add(d)) && chance == 0 && rc.getGlobalCheese() > 700) {
        // MapLocation location = rc.getLocation();
        // MapLocation enemyLocation = VisionManager.closestEnemy.getLocation();
        // Direction d = location.directionTo(enemyLocation);
        // if (location.distanceSquaredTo(enemyLocation) > 2 && location.distanceSquaredTo(enemyLocation) < 9) {
        //     int chance = RNG.rng.nextInt(1);
        //     if (rc.canPlaceRatTrap(location.add(d)) && chance == 0 && rc.getGlobalCheese() > Constants.DANGER_CHEESE_THRESHOLD) {
        //         // System.out.println("trap");
        //         rc.placeRatTrap(location.add(d));
        //         return true;
        //     }
        // }
        return false;
    }
    
}
