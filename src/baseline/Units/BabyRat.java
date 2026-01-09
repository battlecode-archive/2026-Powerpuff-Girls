package baseline.Units;
import baseline.Creature;
import baseline.Helpers.*;
import baseline.Utils.Encoder;


import java.util.LinkedList;

import battlecode.common.*;

public class BabyRat extends Creature {
    int CHEESE_LIMIT = 30;
    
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
            case RatState.GATHER -> {
                rc.setIndicatorString("GATHER");
                gatherState();
            }
            case RatState.INFORM -> {
                rc.setIndicatorString("INFORM");
                informState();
            }
            case RatState.DELIVER -> {
                rc.setIndicatorString("DELIVER");
                deliverState();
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

    private RatState determineState() {
        if (message != -1) return RatState.INFORM;
        if (rc.getRawCheese() >= CHEESE_LIMIT) return RatState.DELIVER;

        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.getCheeseAmount() > 0) {
                cheeseInfo = mapInfo;
                return RatState.GATHER;
            }
            if (mapInfo.hasCheeseMine()) {
                messageInfo = mapInfo;
                return RatState.INFORM;
            }
        }
        return RatState.EXPLORE;
    }

    private void exploreState() throws GameActionException {
        MapLocation tg = explore.getExploreTarget();
        nav.exploreBugNav(mapData, tg);
    }

    MapInfo cheeseInfo = null;
    private void gatherState() throws GameActionException {
        if (cheeseInfo != null) {
            MapLocation cheeseLoc = cheeseInfo.getMapLocation();
            nav.bugNav(mapData, cheeseLoc);

            if (rc.canPickUpCheese(cheeseLoc)) {
                rc.pickUpCheese(cheeseLoc);
                cheeseInfo = null;
            }
        }
    }

    MapInfo messageInfo = null;
    private void informState() throws GameActionException {
        if (message == -1) {
            int messageEncoded = Encoder.Encode(messageInfo.getMapLocation());
            message = messageEncoded;
            messageInfo = null;
        }
        else {
            for (RobotInfo ally : allies) {
                MapLocation kingLoc = ally.getLocation();
                if (ally.type == UnitType.RAT_KING) {
                    rc.squeak(message);
                    message = -1;
                } else {
                    nav.directBugNav(mapData, kingLoc);
                }
            }
            nav.directBugNav(mapData, spawnLocation);
        }
    }

    private void deliverState() throws GameActionException {
        for (RobotInfo ally : allies) {
            if (ally.type == UnitType.RAT_KING) {
                MapLocation kingLoc = ally.getLocation();
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                } else {
                    nav.directBugNav(mapData, kingLoc);
                }
            }
        }
        nav.directBugNav(mapData, spawnLocation);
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
