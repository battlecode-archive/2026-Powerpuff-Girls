package baseline.Units;
import baseline.Creature;
import baseline.Helpers.*;
import baseline.Utils.Encoder;
import baseline.Utils.RNG;

import battlecode.common.*;

public class BabyRat extends Creature {
    int MAX_FIGHTING_RAT_CHEESE = 30;
    int MAX_GATHER_RAT_CHEESE = 30;
    int TRAP_CHANCE = 2;
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
        enemies = new RobotInfo[22];
    }

    MapInfo cheeseInfo = null;
    private void startTurn() throws GameActionException {
        senseNearby();
        cheeseInfo = closestCheese();
    }

    @Override
    public void turn() throws GameActionException {
        startTurn();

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
            case RatState.CHEESE_MINE -> {
                rc.setIndicatorString("CHEESE_MINE");
                cheeseMineState();
            }
            case RatState.SACRIFICE -> {
                rc.setIndicatorString("SACRIFICE");
                sacrificeState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }

        endTurn();
    }

    private void endTurn() {
        mapData.updateSymmmetry(rc, mapInfos);
    }

    private RatState determineState() throws GameActionException {
        int remainder = rc.getID() % 100;
        if (remainder < 10) return fightingRatStates();
        else if (remainder < 40) return exploringRatStates();
        return gatheringRatStates();
    }

    /*
    ============================================================================================================================
    STATE MACHINES
    ============================================================================================================================
    */

    private RatState fightingRatStates() {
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


    private RatState exploringRatStates() throws GameActionException {
        if (rc.getRawCheese() > MAX_GATHER_RAT_CHEESE) return RatState.DELIVER;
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
        if (rc.getRawCheese() > MAX_GATHER_RAT_CHEESE) return RatState.DELIVER;
        // if (canSacrifice()) return RatState.SACRIFICE;
        if (cheeseInfo == null) {
            if (targetCheeseMine == null) targetCheeseMine = randomCheeseMine();
            if (targetCheeseMine.x == -1) return exploringRatStates();
            return RatState.CHEESE_MINE;
        } else {
            return RatState.GATHER;
        }
    }

    /*
    ============================================================================================================================
    INDIVIDUAL STATES
    ============================================================================================================================
    */

    MapLocation targetCheeseMine = null;
    private void cheeseMineState() throws GameActionException {
        if (targetCheeseMine != null) {
            nav.bugNav(mapData, targetCheeseMine);
        }
    }

    private void exploreState() throws GameActionException {
        MapLocation tg = explore.getExploreTarget();
        nav.bugNav(mapData, tg);
    }

    private void gatherState() throws GameActionException {
        if (cheeseInfo != null) {
            MapLocation cheeseLoc = cheeseInfo.getMapLocation();
            nav.bugNav(mapData, cheeseLoc);

            if (rc.canPickUpCheese(cheeseLoc)) {
                rc.pickUpCheese(cheeseLoc);
                int r = RNG.rng.nextInt(10);
                if (rc.canPlaceRatTrap(cheeseLoc) && r < TRAP_CHANCE) {
                    rc.placeRatTrap(cheeseLoc);
                }
                cheeseInfo = null;
            }
        }
    }

    MapInfo messageInfo = null;
    MapLocation kingLoc = spawnLocation;
    private void deliverState() throws GameActionException {
        if (rc.getRoundNum() % 5 == 1) {
            int[] kingLocInts = Comms.readRatKings(rc);
            kingLoc = new MapLocation(kingLocInts[0], kingLocInts[1]); // <- Fix this because you have to deliver to multiple rat kings
        }
        for (RobotInfo ally : allies) {
            if (ally.type == UnitType.RAT_KING) {
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                }
                if (messageInfo != null) {
                    int messageEncoded = Encoder.Encode(1, messageInfo.getMapLocation());
                    message = messageEncoded;
                    rc.squeak(message);
                    messageInfo = null;
                    targetCheeseMine = null;
                }

                nav.bugNav(mapData, kingLoc);
            }
        }
        nav.bugNav(mapData, kingLoc);
    }
    
    private void fightState() throws GameActionException {
        // enemy 
        // attack closest enemy
        // get location of closest enemy rat
        MapLocation enemyRatLocation = null;
        RobotInfo enemyRat = null;
        MapLocation org = rc.getLocation();

        for (RobotInfo enemy: enemies) {
            if (enemyRatLocation == null) {
                enemyRatLocation = enemy.getLocation();
                enemyRat = enemy;
            }
            // if there is a closer rat to us, target that rat instead
            else if (org.distanceSquaredTo(enemyRatLocation) > org.distanceSquaredTo(enemy.getLocation())) {
                enemyRatLocation = enemy.getLocation();
                enemyRat = enemy;
            }
        }
        // if there is an enemy
        if (enemyRatLocation != null) {
            if (enemyRat.type == UnitType.RAT_KING) {
                Direction d = enemyRatLocation.directionTo(rc.getLocation());
                // return the edge of the ratking
                enemyRatLocation = enemyRatLocation.add(d);
            }
            // head towards the enemy
            if (rc.getCarrying() != null) {
                if (rc.canThrowRat()) {
                    rc.turn(org.directionTo(enemyRatLocation));
                    rc.throwRat();
                }
            }
            else if (org.isAdjacentTo(enemyRatLocation)) {
                if (rc.canAttack(enemyRatLocation)) {
                    if (rc.canCarryRat(enemyRatLocation)) {
                        rc.carryRat(enemyRatLocation);
                        rc.turn(org.directionTo(enemyRatLocation));
                        rc.throwRat();
                    } else {
                        if (rc.getRawCheese() >= 10) rc.attack(enemyRatLocation, 10);
                        else rc.attack(enemyRatLocation);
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

    private void sacrificeState() throws GameActionException {
        int[] summonLocInts = Comms.readSummonLoc(rc);
        if (summonLocInts[0] == 1023 || summonLocInts[1] == 1023) return;
        
        MapLocation summonLoc = new MapLocation(summonLocInts[0], summonLocInts[1]);

        if (rc.canBecomeRatKing() && rc.getGlobalCheese() >= 5) {
            rc.becomeRatKing();
            Comms.writeToSummon(rc, 1023, 1023);
        }

        nav.bugNav(mapData, summonLoc);
    }

    /*
    ============================================================================================================================
    HELPER FUNCTIONS
    ============================================================================================================================
    */

    private boolean canSacrifice() throws GameActionException {
        int[] summonLocInts = Comms.readSummonLoc(rc);
        if (summonLocInts[0] != 1023 || summonLocInts[1] != 1023)
            return true;
        return false;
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

    private MapLocation randomCheeseMine() throws GameActionException {
        int[] cheeseMines = Comms.readCheeseMines(rc);
        int idx = 0;
        while (cheeseMines[idx] != 1023 && idx < cheeseMines.length) idx++;
        if (idx == 0) return new MapLocation(-1, -1);
        int rand = (RNG.rng.nextInt(idx) / 2) * 2;
        return new MapLocation(cheeseMines[rand], cheeseMines[rand + 1]);
    }
}
