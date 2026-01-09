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
        cheeseInfo = closestCheese();

        if (message != -1) return RatState.DELIVER;

        for (RobotInfo enemy : enemies) {
            if (enemy.type == UnitType.RAT_KING) {
                messageType = 2;
                messageInfo = mapData.mapInfos[enemy.getLocation().x][enemy.getLocation().y];
                return RatState.DELIVER;
            }
        }

        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.hasCheeseMine()) {
                messageType = 1;
                messageInfo = mapInfo;
                return RatState.DELIVER;
            }
        }
        
        if (enemies.length != 0) {
            if (cheeseInfo != null && rc.getLocation().distanceSquaredTo(closestRat()) <= rc.getLocation().distanceSquaredTo(cheeseInfo.getMapLocation())) {
                return RatState.FIGHT;
            }
            if (cheeseInfo == null) {
                return RatState.FIGHT;
            }
        }
        if (cheeseInfo != null) {
            return RatState.GATHER;
        }

        return RatState.EXPLORE;
    }

    private void exploreState() throws GameActionException {
        MapLocation tg = explore.getExploreTarget();
        nav.bugNav(mapData, tg);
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
    private void deliverState() throws GameActionException {
        if (message == -1) {
            int messageEncoded = Encoder.Encode(messageType, messageInfo.getMapLocation());
            message = messageEncoded;
            messageInfo = null;
        }
        for (RobotInfo ally : allies) {
            if (ally.type == UnitType.RAT_KING) {
                MapLocation kingLoc = ally.getLocation();
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                }
                if (message != -1) {
                    rc.squeak(message);
                    message = -1;
                    messageType = -1;
                }
                
                nav.bugNav(mapData, kingLoc);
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
                nav.bugNav(mapData, enemyRatLocation);
        }
    }
    private void assassinState() throws GameActionException {
        if (enemies.length > 3 || cats.length > 0) {
            nav.bugNav(mapData, spawnLocation);
        }

    }

    private void missileState() throws GameActionException {
    }

    private MapLocation closestRat() {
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
        return enemyRatLocation;
    }

    private MapInfo closestCheese() {
        MapInfo cheeseLocation = null;
        MapLocation org = rc.getLocation();

        for (int i = 0; i < mapInfos.length; i ++) {
            if (cheeseLocation == null && mapInfos[i].getCheeseAmount() != 0) {
                cheeseLocation = mapInfos[i];
            }
            else if (mapInfos[i].getCheeseAmount() != 0 && org.distanceSquaredTo(cheeseLocation.getMapLocation()) > org.distanceSquaredTo(mapInfos[i].getMapLocation()))
                cheeseLocation = mapInfos[i];
        }
        return cheeseLocation;
    }
}
