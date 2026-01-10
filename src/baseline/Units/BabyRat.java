package baseline.Units;
import java.util.Random;

import baseline.Creature;
import baseline.Helpers.*;
import baseline.Utils.Encoder;
import baseline.Utils.RNG;

import battlecode.common.*;

public class BabyRat extends Creature {
    int MAX_FIGHTING_RAT_CHEESE = 30;
    int MAX_GATHER_RAT_CHEESE = 30;
    int TRAP_CHANCE = 2;
    int BAIT_TURN;
    int BAIT_MAX_TURNS = 12;
    int spawnRound = -100;
    int cheeseMineRelayMessage = -1;

    MapLocation targetCheeseMine = null;
    MapInfo closestCheese = null;
    
    int globalArraySymmetry = 7;

    MapLocation[] possibleKingLocations;
    boolean seenRatKing = false;
    int sawKingTurn = -100;
    Direction ratKingDir = Direction.CENTER;

    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
        enemies = new RobotInfo[22];

        int[] ratKingLocs = Comms.readRatKings(rc);
        MapLocation ratKingLoc = new MapLocation(ratKingLocs[0], ratKingLocs[1]);
        possibleKingLocations = mapData.possibleReflections(ratKingLoc);
        spawnRound = rc.getRoundNum();
    }

    private void startTurn() throws GameActionException {
        senseNearby();
        updateCheeseVariables();

        globalArraySymmetry = Comms.readSymmetry(rc);
        mapData.symmetry &= globalArraySymmetry;

        for (RobotInfo ally: allies) {
            if (ally.getType() == UnitType.RAT_KING) {
                communicate(); break;
            }
        }
    }

    @Override
    public void turn() throws GameActionException {
        startTurn();

        prevState = state;
        state = determineState();
        //nav.indirectBugNav(mapData, new MapLocation(8, 6));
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
            case RatState.ASSASSINATE -> {
                rc.setIndicatorString("ASSASSINATE");
                assassinateState();
            }
            case RatState.CHEESE_MINE -> {
                rc.setIndicatorString("CHEESE_MINE");
                cheeseMineState();
            }
            case RatState.SACRIFICE -> {
                rc.setIndicatorString("SACRIFICE");
                sacrificeState();
            }
            case RatState.BAIT -> {
                rc.setIndicatorString("BAIT");
                baitState();
            }
            case RatState.TRACK -> {
                rc.setIndicatorString("TRACK");
                trackState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }

        endTurn();
    }

    private void endTurn() {
        mapData.updateSymmmetry(rc, mapInfos);
    }

    private RatState determineState() throws GameActionException {
        MapLocation ratKingLocation = new MapLocation(rc.readSharedArray(0), rc.readSharedArray(1));
        if (state == RatState.BAIT && rc.getRoundNum() - BAIT_TURN < BAIT_MAX_TURNS)
            return RatState.BAIT;
        if ((cats.length != 0 && rc.getLocation().distanceSquaredTo(ratKingLocation) < 25) && rc.getRoundNum() - spawnRound < 2) {
            BAIT_TURN = rc.getRoundNum();
            return RatState.BAIT;
        }

        if (enemies.length != 0) {
            for (RobotInfo enemy : enemies) {
                if (enemy.type == UnitType.RAT_KING) {
                    sawKingTurn = rc.getRoundNum();
                    // DETERMINE WHICH DIRECTION RATKING WAS IN
                    ratKingDir = rc.getLocation().directionTo(enemy.getLocation());
                }
            }
        }
        if (rc.getRoundNum() - sawKingTurn <= 2 && rc.getRoundNum() != sawKingTurn) {
            return RatState.TRACK;
        }

        int remainder = rc.getID() % 100;
        if (remainder < 10) return fightingRatStates();
        else if (remainder < 30) return assassinRatStates();
        else if (remainder < 70) return exploringRatStates();
        return gatheringRatStates();

        // int remainder = rc.getID() % 100;
        // if (remainder < 10) return fightingRatStates();
        // else if (remainder < 40) return exploringRatStates();
        // else if (remainder < 70) return assassinRatStates();
        // return gatheringRatStates();
        
    }

    /*
    ============================================================================================================================
    STATE MACHINES
    ============================================================================================================================
    */

    private RatState fightingRatStates() {
        if (enemies.length != 0) {
            if (closestCheese != null && rc.getLocation().distanceSquaredTo(closestRat()) <= rc.getLocation().distanceSquaredTo(closestCheese.getMapLocation())) {
                return RatState.FIGHT;
            }
            if (closestCheese == null) {
                return RatState.FIGHT;
            }
        }
        if (closestCheese != null) {
            return RatState.GATHER;
        }
        return RatState.EXPLORE;
    }


    private RatState exploringRatStates() throws GameActionException {
        if (rc.getRawCheese() > MAX_GATHER_RAT_CHEESE) return RatState.DELIVER;
        if (enemies.length != 0) {
            if (closestCheese != null && rc.getLocation().distanceSquaredTo(closestRat()) <= rc.getLocation().distanceSquaredTo(closestCheese.getMapLocation())) {
                return RatState.FIGHT;
            }
            if (closestCheese == null) {
                return RatState.FIGHT;
            }
        }
        if (closestCheese != null) {
            return RatState.GATHER;
        }
        return RatState.EXPLORE;
    }

    private RatState gatheringRatStates() throws GameActionException {
        if (enemies.length != 0) {
            updateCheeseVariables();
            if (closestCheese != null && rc.getLocation().distanceSquaredTo(closestCheese.getMapLocation()) <= rc.getLocation().distanceSquaredTo(closestRat())) {

            }
            else if (closestRatInfo().type == UnitType.RAT_KING)
                return RatState.FIGHT;
        }
        if (rc.getRawCheese() > MAX_GATHER_RAT_CHEESE) return RatState.DELIVER;
        // if (canSacrifice()) return RatState.SACRIFICE;
        if (closestCheese == null) {
            if (targetCheeseMine == null) targetCheeseMine = randomCheeseMine();
            if (targetCheeseMine.x == -1) return exploringRatStates();
            return RatState.CHEESE_MINE;
        } else {
            return RatState.GATHER;
        }
    }
    private RatState assassinRatStates() throws GameActionException {
        if (enemies.length != 0) {
            for (RobotInfo enemy : enemies) {
                if (enemy.type == UnitType.RAT_KING) {
                    seenRatKing = true;
                }
            }
            return RatState.FIGHT;
        }
        if (seenRatKing == false) {
            for (MapLocation loc : possibleKingLocations) {
                if (!loc.equals(new MapLocation(-1, -1))) {
                    System.out.println(loc.x + ", " + loc.y);
                    return RatState.ASSASSINATE;
                }
            }
        }
        return exploringRatStates();
    }

    /*
    ============================================================================================================================
    INDIVIDUAL STATES
    ============================================================================================================================
    */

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
        if (closestCheese != null) {
            MapLocation cheeseLoc = closestCheese.getMapLocation();
            nav.bugNav(mapData, cheeseLoc);

            if (rc.canPickUpCheese(cheeseLoc)) {
                rc.pickUpCheese(cheeseLoc);
                int r = RNG.rng.nextInt(10);
                if (rc.canPlaceRatTrap(cheeseLoc) && r < TRAP_CHANCE) {
                    rc.placeRatTrap(cheeseLoc);
                }
                closestCheese = null;
            }
        }
    }

    MapLocation rushLocation = null;
    private void assassinateState() throws GameActionException {
        // int[] ratKingLocs = Comms.readRatKings(rc);
        // MapLocation ratKingLoc = new MapLocation(ratKingLocs[0], ratKingLocs[1]);
        //MapLocation[] possibleRatKingLocations = mapData.possibleReflections(ratKingLoc);
        MapLocation[] possibleRatKingLocations = possibleKingLocations;
        boolean validLocation = false;
        for (MapLocation location : possibleRatKingLocations) {
            if (location.equals(rushLocation)) {
                validLocation = true;
                break;
            }
        }

        if (rushLocation == null || !validLocation ) {
            int randomNumber = (int) (Math.random() * (possibleRatKingLocations.length)); 
            rushLocation = possibleRatKingLocations[randomNumber];
        }
        if (rc.canSenseLocation(rushLocation)) {
            RobotInfo rk = rc.senseRobotAtLocation(rushLocation);
            if (rk == null) {
                for (int i = 0; i < possibleKingLocations.length; i ++) {
                    possibleKingLocations[i] = new MapLocation(-1, -1);
                }
            }
        }
        else
            nav.bugNav(mapData, rushLocation);
    }

    MapInfo relayCheeseMineInfo = null;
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

    // move forward and look for king
    private void trackState() throws GameActionException{
        if (rc.canMove(rc.getDirection()))
            rc.moveForward();
        senseNearby();
        for (RobotInfo r : enemies) {
            if (r.type == UnitType.RAT_KING) {
                return;
            }
        }
        rc.turn(ratKingDir);
    }
    private int possibleReflections = 0;
    private int catLastSeen = 100;
    private void baitState() throws GameActionException {
        rc.squeak(41010);
        MapLocation catLocation = null;
        RobotInfo cat = null;
        Direction toCat = null;
        if (cats.length != 0) {
            for (RobotInfo catEnemy : cats) {
                cat = catEnemy;
                catLocation = cat.getLocation();
                toCat = rc.getLocation().directionTo(catLocation);
            }
            if (RNG.rng.nextInt(2) == 0) {
                rc.turn(rc.getDirection().rotateRight().rotateRight());
            }
            else
                rc.turn(rc.getDirection().rotateLeft().rotateLeft());

            nav.bugNav(mapData, rc.getLocation().add(rc.getDirection()));
            catLastSeen = rc.getRoundNum();
        }
        else {//(rc.getRoundNum() - catLastSeen < 8) {
            if (rc.getRoundNum() % 2 != 0)
                nav.bugNav(mapData, rc.getLocation().add(rc.getDirection()));
        }
        //}
        // else {
        //     MapLocation ratKingLoc = new MapLocation(rc.readSharedArray(0), rc.readSharedArray(1));
        //     MapLocation[] enemyRatKingLoc = mapData.possibleReflections(ratKingLoc);
        //     if (possibleReflections < enemyRatKingLoc.length) {
        //         nav.bugNav(mapData, enemyRatKingLoc[possibleReflections]);
        //         if (rc.getLocation() == enemyRatKingLoc[possibleReflections])
        //             possibleReflections ++;
        //     }
        // }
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

    private void communicate() throws GameActionException {
        if (cheeseMineRelayMessage != -1) {
            rc.squeak(cheeseMineRelayMessage);
            cheeseMineRelayMessage = -1;
            targetCheeseMine = null;
        }

        //          1 0 1                 1 1 1
        //          1 1 1                 1 0 1
        if ((globalArraySymmetry & mapData.symmetry) < globalArraySymmetry) {
            int symmMessage = Encoder.Encode(5, new MapLocation(99, mapData.symmetry));
            rc.squeak(symmMessage);
        }
    }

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
    private RobotInfo closestRatInfo() {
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
        return enemy;
    }

    private void updateCheeseVariables() throws GameActionException {
        closestCheese = null;
        MapLocation org = rc.getLocation();

        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.hasCheeseMine()) updateCheeseMineRelayMessage(mapInfo.getMapLocation());
            if (closestCheese == null && mapInfo.getCheeseAmount() != 0) {
                closestCheese = mapInfo;
            }
            else if (mapInfo.getCheeseAmount() != 0 && org.distanceSquaredTo(closestCheese.getMapLocation()) > org.distanceSquaredTo(mapInfo.getMapLocation()))
                closestCheese = mapInfo;
        }
    }

    private void updateCheeseMineRelayMessage(MapLocation loc) throws GameActionException {
        int[] cheeseMines = Comms.readCheeseMines(rc);
        for (int i = 0; i < cheeseMines.length; i += 2) {
            if (cheeseMines[i] == loc.x && cheeseMines[i + 1] == loc.y) return;
            if (cheeseMines[i] == 1023) break;
        }
        cheeseMineRelayMessage = Encoder.Encode(1, loc);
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
