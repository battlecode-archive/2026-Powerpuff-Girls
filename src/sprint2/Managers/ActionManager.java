package sprint2.Managers;

import battlecode.common.*;
import sprint2.Rat;

public class ActionManager {
    private static RobotController rc;
    public static RobotInfo[] enemies;
    public static RobotInfo[] allies;
    public static RobotInfo[] cats;
    public static RobotInfo closestEnemy;
    public static RobotInfo closestAlly;
    public static RobotInfo closestCat;

    public static void init(RobotController robot) {
        rc = robot;
    }
    public static void update(RobotInfo[] enemies, RobotInfo[] allies, RobotInfo[] cats, 
                                                RobotInfo closestEnemy, RobotInfo closestAlly, RobotInfo closestCat) {
        ActionManager.enemies = enemies;
        ActionManager.allies = allies;
        ActionManager.cats = cats;
        ActionManager.closestEnemy = closestEnemy;
        ActionManager.closestAlly = closestAlly;
        ActionManager.closestCat = closestCat;
    }
    // action to be used for rats in combat
    // maybe add a check here for so we don't accidently throw in direction of our rat king
    public static void doCombatAction() throws GameActionException {
        // if carrying and closestEnemy is null
        if (closestEnemy == null && rc.canThrowRat()) {
            rc.throwRat();
            return;
        }
        else if (closestEnemy == null) {
            // return here? maybe place a trap? 
        }
        // if not next to enemy, place a trap in the direction of the enemy
        MapLocation location = rc.getLocation();
        MapLocation enemyLocation = closestEnemy.getLocation();
        Direction d = location.directionTo(enemyLocation);
        // place a trap if one block of distance between rat and enemy
        // the idea behind this is that if we move, then place a trap and end our turn
        // on the enemy rats turn, they will walk towards our rat to attack and land on the trap
        if (location.distanceSquaredTo(enemyLocation) > 2 && location.distanceSquaredTo(enemyLocation) < 4) {
            if (rc.canPlaceRatTrap(location.add(d)))
                rc.placeRatTrap(location.add(d));
            return;
        }
        else {
            // if can kill enemy rat with one bite, do it
            if (closestEnemy.getHealth() <= 14 && rc.canAttack(enemyLocation, 10)) 
                rc.attack(enemyLocation, 10);
            // if can carry enemy rat, do it
            else if (rc.canCarryRat(enemyLocation))
                rc.carryRat(enemyLocation);
            // if can throw a rat at enemy, do it
            // maybe add a check here for so we don't accidently throw in direction of our rat king
            else if (rc.canThrowRat()) {
                // turn at the nearest enemy if possible
                if (rc.canTurn())
                    rc.turn(d);
                rc.throwRat();
            }
            // if can attack the enemy rat, do it
            else if (rc.canAttack(enemyLocation))
                rc.attack(enemyLocation);
        }
    }
    // action to be used for rats defending rat king
    public static void doDefenseAction() {
        // attack enemy rat if no ally rats are between enemy rat and rat king
        // carry enemy rat if it is between us and our rat king
        // carry enemy rat if (enemy rats > ally rats - 2)
        // always throw rats in opposite direction of rat king
    }
    

}
