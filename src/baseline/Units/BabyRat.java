package baseline.Units;
import baseline.Creature;
import baseline.Helpers.*;
import baseline.Utils.Encoder;
import baseline.Utils.RNG;

import java.util.LinkedList;

import battlecode.common.*;

public class BabyRat extends Creature {
    int MAX_FIGHTING_RAT_CHEESE = 30;
    int MAX_GATHER_RAT_CHEESE = 30;
    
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
            case RatState.TRAP -> {
                rc.setIndicatorString("TRAP");
                trapState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }

    private RatState determineState() throws GameActionException {
        int remainder = rc.getID() % 100;
        if (remainder < 70) return fightingRatStates();
        return gatheringRatStates();
    }

    private RatState fightingRatStates() {
        cheeseInfo = closestCheese();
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


    private RatState gatheringRatStates() throws GameActionException {

        // if (rc.getRawCheese() > 30) {
        //     return RatState.TRAP;
        // }
        if (enemies.length == 1) {
            if (enemies[0].type == UnitType.RAT_KING) {
                return RatState.FIGHT;
            }
        }
        if (rc.getRawCheese() > MAX_GATHER_RAT_CHEESE) return RatState.DELIVER;
        cheeseInfo = closestCheese();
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
        for (RobotInfo ally : allies) {
            if (ally.type == UnitType.RAT_KING) {
                MapLocation kingLoc = ally.getLocation();
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                }
                if (messageInfo != null) {
                    int messageEncoded = Encoder.Encode(1, messageInfo.getMapLocation());
                    message = messageEncoded;
                    rc.squeak(message);
                    messageInfo = null;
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
                        rc.turn(org.directionTo(enemyRatLocation));
                        rc.throwRat();
                    }
                    else {
                        if (rc.getRawCheese() >= 10)
                            rc.attack(enemyRatLocation, 10);
                        rc.attack(enemyRatLocation);
                        if (rc.canMove(rc.getDirection().opposite())) {
                            rc.move(rc.getDirection().opposite());
                        }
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

    private boolean hasTrapLoc = false;
    private void trapState() throws GameActionException {
        MapLocation randTrapLoc = null;
        int[] mineCoords = Comms.readCheeseMines(rc);
        MapLocation closestMine = null;
        MapLocation org = rc.getLocation();
        int randX = 0;
        int randY = 0;
        // once you find a mine location, do not reset mine location to trap until that mine location has been trapped
        if (!hasTrapLoc) {
            // find the closest mine
            for (int i = 10; i < 25; i +=2) {
                int x = mineCoords[i];
                int y = mineCoords[i+1];
                // all the mines
                if (x == 1023 || y == 1023)
                    break;
                // find the closest mine
                if (closestMine == null || org.distanceSquaredTo(closestMine) > org.distanceSquaredTo(new MapLocation(x, y)))
                    closestMine = new MapLocation(x, y);
            }
        
            if (closestMine == null)
                return;
            randX = 1 + RNG.rng.nextInt(2);
            randY = 1 + RNG.rng.nextInt(2);

            int xAdd = RNG.rng.nextInt(1);
            int yAdd = RNG.rng.nextInt(1);

            if (xAdd == 0)
                randX = -randX;
            if (yAdd == 0)
                randY = -randY;

            hasTrapLoc = true;
            randTrapLoc = closestMine.translate(randX, randY); 
        }

        nav.bugNav(mapData, randTrapLoc);
        if (rc.canPlaceRatTrap(randTrapLoc)) {
            rc.placeRatTrap(randTrapLoc);
            hasTrapLoc = false;
        }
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

        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.hasCheeseMine()) messageInfo = mapInfo;
            if (cheeseLocation == null && mapInfo.getCheeseAmount() != 0) {
                cheeseLocation = mapInfo;
            }
            else if (mapInfo.getCheeseAmount() != 0 && org.distanceSquaredTo(cheeseLocation.getMapLocation()) > org.distanceSquaredTo(mapInfo.getMapLocation()))
                cheeseLocation = mapInfo;
        }
        return cheeseLocation;
    }
}
