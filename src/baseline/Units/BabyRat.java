package baseline.Units;
import baseline.Creature;
import baseline.Helpers.*;

import java.util.LinkedList;

import battlecode.common.*;

public class BabyRat extends Creature {
    int CHEESE_LIMIT = 20;
    
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
        enemies = new RobotInfo[22];
    }

    @Override
    public void turn() throws GameActionException {
        senseNearby();

        prevState = state;
        state = determineState();

        switch (state) {
            case RatState.EXPLORE -> {
                rc.setIndicatorString("EXPLORE");
                exploreState();
            }
            case RatState.RETREAT -> {
                rc.setIndicatorString("RETREAT");
                retreatState();
            }
            case RatState.PICK -> {
                rc.setIndicatorString("PICK");
                pickState();
            }
            case RatState.FIGHT -> {
                rc.setIndicatorString("FIGHT");
                fightState();
            }
            case RatState.MISSILE -> {
                rc.setIndicatorString("MISSILE");
                missileState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }

    private RatState determineState() throws GameActionException {
        // if (rc.getRawCheese() >= CHEESE_LIMIT) return RatState.RETREAT;

        // if (pickLocInfo != null) return RatState.PICK;
        // boolean foundCheese = false;
        // for (MapInfo mapInfo: mapInfos) {
        //     if (mapInfo.getCheeseAmount() > 0) {
        //         if (
        //             pickLocInfo == null || 
        //             pickLocInfo.getCheeseAmount() < mapInfo.getCheeseAmount() ||
        //             (
        //                 pickLocInfo.getCheeseAmount() == mapInfo.getCheeseAmount() &&
        //                 pickLocInfo.getMapLocation().distanceSquaredTo(rc.getLocation()) < mapInfo.getMapLocation().distanceSquaredTo(rc.getLocation())
        //             )
        //         ) {
        //             pickLocInfo = mapInfo;
        //             foundCheese = true;
        //         }
        //     }
        // }
        // if (foundCheese) return RatState.PICK;
        senseNearby();
        
        if (enemies.length == 0)
            return RatState.EXPLORE;
        else
            return RatState.FIGHT;
    }

    private void exploreState() throws GameActionException {
        MapLocation tg = explore.getExploreTarget();
        nav.exploreBugNav(mapData, tg);
    }

    // Current issue with picking cheese through dirt
    MapInfo pickLocInfo = null;
    private void pickState() throws GameActionException {
        MapLocation pickLoc = pickLocInfo.getMapLocation();
        nav.simpleMove(rc.getLocation().directionTo(pickLoc));

        if (rc.canPickUpCheese(pickLoc)) {
            rc.pickUpCheese(pickLoc);
            pickLocInfo = null;
        }
    }

    private void retreatState() throws GameActionException {
        for (RobotInfo ally: allies) {
            if (ally.type == UnitType.RAT_KING) {
                MapLocation kingLoc = ally.getLocation();
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                } else {
                    nav.simpleMove(rc.getLocation().directionTo(kingLoc));
                }
            }
        }

        nav.bugNav(mapData, spawnLocation);
    }
    
    private void fightState() throws GameActionException {
        // enemy 
        // attack closest enemy

        // get location of closest enemy rat
        MapLocation enemyRatLocation = null;
        RobotInfo enemy = null;
        MapLocation org = rc.getLocation();

        for (int i = 0; i < enemies.length; i ++) {
            if (enemies[i] == null) {
                continue;
            }
            if (enemyRatLocation == null) {
                enemyRatLocation = enemies[i].getLocation();
                enemy = enemies[i];
            }
            // if there is a closer rat to us, target that rat instead
            else if (org.distanceSquaredTo(enemyRatLocation) > org.distanceSquaredTo(enemies[i].getLocation())) {
                enemyRatLocation = enemies[i].getLocation();
                enemy = enemies[i];
            }
        }
        // if there is an enemy
        if (enemyRatLocation != null) {
            // head towards the enemy
            

            if (rc.getCarrying() != null) {
                if (rc.canThrowRat()) {
                    rc.turn(org.directionTo(enemyRatLocation));
                    rc.throwRat();
                }
            }
            // if next to the enemy, attack
            else if (org.isAdjacentTo(enemyRatLocation)) {
                if (rc.canAttack(enemyRatLocation)) {
                    if (rc.canCarryRat(enemyRatLocation)) {
                        rc.carryRat(enemyRatLocation);
                    }
                    else {
                        if (rc.getRawCheese() >= 10)
                            rc.attack(enemyRatLocation, 10);
                        rc.attack(enemyRatLocation);
                    }
                }
            }
            else
                nav.directBugNav(mapData, enemyRatLocation);
        }
    }
    private void assassinState() throws GameActionException {
        if (enemies.length > 3 || cats.length > 0) {
            nav.directBugNav(mapData, spawnLocation);
        }

    }
    private void missileState() throws GameActionException {
    }
}
