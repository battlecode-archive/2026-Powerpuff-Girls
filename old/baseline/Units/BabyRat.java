package baseline.Units;

import baseline.Creature;
import baseline.Helpers.*;
import baseline.Utils.RNG;

import battlecode.common.*;

public class BabyRat extends Creature {
    int MAX_GATHER_RAT_CHEESE = 40;
    int TRAP_CHANCE = 2;
    int BAIT_TURN;
    int BAIT_MAX_TURNS = 6;
    int DEFENSE_RANGE = 12;
    int spawnRound = -100;
    MapLocation cheeseMineRelayLoc = null;

    MapLocation targetCheeseMine = null;
    MapInfo[] cheeseInVision= null;
    MapInfo closestCheese = null;
    
    int globalArraySymmetry = 7;

    MapLocation[] possibleKingLocations;
    boolean seenRatKing = false;
    int sawKingTurn = -100;
    Direction ratKingDir = Direction.CENTER;

    int SQUEAK_DISTANCE_SQUARED = 16;


    Direction[] DIRECTIONS = Direction.values();

    private enum Behavior {
        FIGHTING_RAT,
        GATHERING_RAT,
        EXPLORING_RAT,
        ASSASIN_RAT
    };
    Behavior[] behaviorArr = Behavior.values();

    public Behavior behavior;

    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        Global.updateGlobalArray(rc);

        state = RatState.EXPLORE;
        enemies = new RobotInfo[22];

        possibleKingLocations = mapData.possibleReflections(Global.readRatKingLoc(0));
        spawnRound = rc.getRoundNum();

        determineBehavior(rc);
    }

    private void startTurn() throws GameActionException {
        Global.updateGlobalArray(rc);
        senseNearby();
        updateCheeseVariables();

        allyKingLoc = Global.readRatKingLoc(0); // <- Fix this because you have to deliver to multiple rat kings
        globalArraySymmetry = Global.readSymmetry();
        mapData.symmetry &= globalArraySymmetry;

        for (RobotInfo ally: allies) {
            if (ally.getType() == UnitType.RAT_KING && rc.getLocation().isWithinDistanceSquared(ally.getLocation(), SQUEAK_DISTANCE_SQUARED)) {
                communicate(); break;
            }
        }
    }

    @Override
    public void turn() throws GameActionException {
        startTurn();

        prevState = state;
        state = determineState();

        switch (state) {
            case RatState.EXPLORE -> {
                rc.setIndicatorString("STATE: EXPLORE | " + "BEHAVIOR: " + behavior);
                exploreState();
            }
            case RatState.GATHER -> {
                rc.setIndicatorString("STATE: GATHER | " + "BEHAVIOR: " + behavior);
                gatherState();
            }
            case RatState.DELIVER -> {
                rc.setIndicatorString("STATE: DELIVER | " + "BEHAVIOR: " + behavior);
                deliverState();
            }
            case RatState.FIGHT -> {
                rc.setIndicatorString("STATE: FIGHT | " + "BEHAVIOR: " + behavior);
                enhancedFightState();
            }
            case RatState.DEFEND -> {
                rc.setIndicatorString("STATE: DEFEND | " + "BEHAVIOR: " + behavior);
                defendState();
            }
            case RatState.ASSASSINATE -> {
                rc.setIndicatorString("STATE: ASSASSINATE | " + "BEHAVIOR: " + behavior);
                assassinateState();
            }
            case RatState.CHEESE_MINE -> {
                rc.setIndicatorString("STATE: CHEESE_MINE | " + "BEHAVIOR: " + behavior);
                cheeseMineState();
            }
            case RatState.SACRIFICE -> {
                rc.setIndicatorString("STATE: SACRIFICE | " + "BEHAVIOR: " + behavior);
                sacrificeState();
            }
            case RatState.BAIT -> {
                rc.setIndicatorString("STATE: BAIT | " + "BEHAVIOR: " + behavior);
                baitState();
            }
            case RatState.TRACK -> {
                rc.setIndicatorString("STATE: TRACK | " + "BEHAVIOR: " + behavior);
                trackState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }

        endTurn();
    }

    private void endTurn() {
        mapData.updateSymmmetry(rc, mapInfos);
    }

    private void determineBehavior(RobotController rc) {
        int rand = RNG.rng.nextInt(100);

        if (rc.getAllCheese() < RatKing.LOW_CHEESE_THRESHOLD) {
            if (rand < 50) behavior = Behavior.GATHERING_RAT;
            else behavior = Behavior.EXPLORING_RAT;
        } else if (rc.getAllCheese() < RatKing.HIGH_CHEESE_THRESHOLD) {
            if (rc.getMapWidth() >= 45) {
                if (rand < 15) behavior = Behavior.FIGHTING_RAT;
                if (rand < 5) behavior = Behavior.ASSASIN_RAT;
                else if (rand < 60) behavior = Behavior.EXPLORING_RAT;
                else behavior = Behavior.GATHERING_RAT;
            } else {
                if (rand < 5) behavior = Behavior.FIGHTING_RAT;
                if (rand < 35) behavior = Behavior.ASSASIN_RAT;
                else if (rand < 64) behavior = Behavior.EXPLORING_RAT;
                else behavior = Behavior.GATHERING_RAT;
            }
        } else {
            if (rand < 35) behavior = Behavior.ASSASIN_RAT;
            else if (rand < 50) behavior = Behavior.FIGHTING_RAT;
            else if (rand < 25) behavior = Behavior.EXPLORING_RAT;
            else behavior = Behavior.GATHERING_RAT;
        }
    }

    private void reevaluateBehavior(Behavior exclude) throws GameActionException {
        while (behavior == exclude) { determineBehavior(rc); }
        turn();
    }


    private RatState determineState() throws GameActionException {
        if (enemies.length == 0 && rc.canThrowRat()) 
            rc.throwRat();
        if (enemies.length > 0 && behavior != Behavior.GATHERING_RAT)
            return RatState.FIGHT;
        if (Global.readAlarm() >= 2 && rc.getLocation().distanceSquaredTo(allyKingLoc) < DEFENSE_RANGE)
            return RatState.DEFEND;
        if (state == RatState.BAIT && rc.getRoundNum() - BAIT_TURN < BAIT_MAX_TURNS && behavior != Behavior.GATHERING_RAT)
            return RatState.BAIT;
        if ((
            ((cats.length != 0 && rc.getLocation().distanceSquaredTo(allyKingLoc) < DEFENSE_RANGE) && rc.getRoundNum() - spawnRound < 2) ||
            (Global.readAlarm() == 1 && rc.getLocation().distanceSquaredTo(allyKingLoc) < DEFENSE_RANGE) ||
            (cats.length > 0 && rc.getLocation().distanceSquaredTo(cats[0].getLocation()) < DEFENSE_RANGE)
        ) && Behavior.GATHERING_RAT != behavior
        ) {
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

        switch (behavior) {
            case Behavior.FIGHTING_RAT -> {
                return fightingRatStates();
            }
            case Behavior.ASSASIN_RAT -> {
                return assassinRatStates();
            }
            case Behavior.EXPLORING_RAT -> {
                return exploringRatStates();
            }
            case Behavior.GATHERING_RAT -> {
                return gatheringRatStates();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }      
    }

    /*
    ============================================================================================================================
    STATE MACHINES
    ============================================================================================================================
    */

    private RatState fightingRatStates() {
        if (enemies.length != 0 || rc.getCarrying() != null) {
            if (closestCheese != null && closestRat() != null && rc.getLocation().distanceSquaredTo(closestRat()) <= rc.getLocation().distanceSquaredTo(closestCheese.getMapLocation())) {
                return RatState.FIGHT;
            }
            if (closestCheese == null) {
                return RatState.FIGHT;
            }
        }
        return RatState.EXPLORE;
    }


    private RatState exploringRatStates() throws GameActionException {
        if (closestCheese != null) {
            return RatState.GATHER;
        }
        if (rc.getRawCheese() >= 20) return RatState.DELIVER;
        if (enemies.length > 0) {
            if (closestCheese != null && rc.getLocation().distanceSquaredTo(closestRat()) <= rc.getLocation().distanceSquaredTo(closestCheese.getMapLocation())) {
                return RatState.FIGHT;
            }
            if (closestCheese == null) {
                return RatState.FIGHT;
            }
        }
        return RatState.EXPLORE;
    }

    public int exploreRounds = 0;
    private RatState gatheringRatStates() throws GameActionException {
        if (rc.getRawCheese() > 0 && cats.length > 0)
            return RatState.DELIVER;

        if (exploreRounds > 0) {
            exploreRounds--;
            return exploringRatStates();
        }

        updateCheeseVariables();
        RobotInfo er = closestRatInfo();
        int localCheese = rc.getRawCheese();

        if (er != null && er.getType() == UnitType.RAT_KING) {
            return RatState.FIGHT;
        }
        if (localCheese >= MAX_GATHER_RAT_CHEESE) return RatState.DELIVER;

        if (enemies.length != 0)
            return RatState.FIGHT;

        else if (localCheese >= 20 && closestCheese == null) return RatState.DELIVER;

        if (closestCheese != null) {
            return RatState.GATHER;
        }

        if (targetCheeseMine != null) {
            if (rc.canSenseLocation(targetCheeseMine) && closestCheese == null) {
                targetCheeseMine = null;
                exploreRounds = 15;
            }
        }
        // if no target cheese mine
        if (targetCheeseMine == null) targetCheeseMine = randomCheeseMine();
        // if no cheese mines discovered, go explore
        if (targetCheeseMine == null) return exploringRatStates();
        return RatState.CHEESE_MINE;
    }


    private RatState assassinRatStates() throws GameActionException {
        if (rc.getRoundNum() - spawnRound == (int) ((float)rc.getMapWidth() * (float)rc.getMapWidth() * 0.005)) {
            behavior = Behavior.EXPLORING_RAT;
            return exploringRatStates();
        }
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
                if (loc != null) {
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
        updateRushLocation();
        if (rushLocation != null) nav.bugNav(mapData, rushLocation);

        if (threatTracker.getDangerLevelEnemies() > 40 && rc.getLocation().distanceSquaredTo(allyKingLoc) > 80)
            rc.squeak(41111);
    }

    MapInfo relayCheeseMineInfo = null;
    MapLocation allyKingLoc = spawnLocation;
    private void deliverState() throws GameActionException {
        for (RobotInfo ally : allies) {
            if (ally.type == UnitType.RAT_KING) {
                if (rc.canTransferCheese(allyKingLoc, rc.getRawCheese())) {
                    rc.transferCheese(allyKingLoc, rc.getRawCheese());
                }
                nav.bugNav(mapData, allyKingLoc);
            }
        }
        nav.bugNav(mapData, allyKingLoc);
    }
    private void enhancedFightState() throws GameActionException {
        RobotInfo rb = closestRatInfo();
        if (rb == null)
            return;
        
        if (closestRatInfo().type == UnitType.RAT_KING) {
            rc.setIndicatorLine(rc.getLocation(), closestRatInfo().getLocation(), 255, 0, 0);
            Direction dirRatKing = rc.getLocation().directionTo(rb.getLocation());
            MapLocation ratKingAdj = rb.getLocation().add(dirRatKing.opposite());
            if (rc.getLocation().isAdjacentTo(ratKingAdj)) {
                if (rc.canAttack(ratKingAdj, 10))
                    rc.attack(ratKingAdj, 10);
                else if (rc.canAttack(ratKingAdj))
                    rc.attack(ratKingAdj);
            }
            else
                nav.bugNav(mapData, rb.getLocation());
        }
        else {
            Combat.updateVariables(rc);
            Combat.move(rc);
            Combat.doAction(rc);
        }
    }

    /*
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
    */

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

    private void baitState() throws GameActionException {
        
        if (threatTracker.getSafetyLevel() < 50)
            rc.squeak(41111);
        updateRushLocation();

        if (rushLocation != null && nav.dirTo(rushLocation) != nav.dirTo(allyKingLoc)) {
            nav.baitBugNav(mapData, rushLocation);
        }

        MapLocation enemyRatLoc = closestRat();
        if (enemyRatLoc != null) {
            nav.baitBugNav(mapData, enemyRatLoc);
        }

        nav.oppositeBugNav(mapData, allyKingLoc);
    }

    private void defendState() throws GameActionException {
        if (rc.getRawCheese() > 30) {
            Direction facing = rc.getDirection();
    
            Direction[] dirs = {
                facing,
                facing.rotateLeft(),
                facing.rotateRight(),
            };
    
            for (Direction dir : dirs) {
                if (dir == Direction.CENTER) continue;
    
                MapLocation target = rc.getLocation().add(dir);
                if (rc.canPlaceRatTrap(target)) {
                    rc.placeRatTrap(target);
                    return;
                }
            }
        }

        // Direction known
        if (Global.readAlarm() > 2) {
            Direction d = DIRECTIONS[Global.readAlarm() - 3].rotateLeft().rotateLeft().rotateLeft();
            //System.out.println("RAT BABY " + d);
            MapLocation defLoc = allyKingLoc.add(d);
            nav.directBugNav(mapData, defLoc);
        } else {
            nav.bugNav(mapData, allyKingLoc);
        }

        RobotInfo closestEnemy = closestRatInfo();
        if (closestEnemy != null) {
            if (10 < closestEnemy.getHealth() && closestEnemy.getHealth() <= 14 && rc.canAttack(closestEnemy.getLocation(), 10)) {
                rc.attack(closestEnemy.getLocation(), 10);
            }
            else if (rc.canCarryRat(closestEnemy.getLocation())) {
                rc.carryRat(closestEnemy.getLocation());
            }
            else if (rc.canAttack(closestEnemy.getLocation())) {
                rc.attack(closestEnemy.getLocation());
            }
        }
            
    }
    
    private void sacrificeState() throws GameActionException {
        int[] summonLocInts = Global.readSummonInts();
        if (summonLocInts[0] == 1023 || summonLocInts[1] == 1023) return;
        
        MapLocation summonLoc = new MapLocation(summonLocInts[0], summonLocInts[1]);

        if (rc.canBecomeRatKing() && rc.getGlobalCheese() >= 5) {
            rc.becomeRatKing();
            Global.writeToSummon(rc, 1023, 1023);
        }

        nav.bugNav(mapData, summonLoc);
    }

    /*
    ============================================================================================================================
    HELPER FUNCTIONS
    ============================================================================================================================
    */

    private void communicate() throws GameActionException {
        if (cheeseMineRelayLoc != null) {
            Comms.squeakCheeseMine(rc, cheeseMineRelayLoc);
            cheeseMineRelayLoc = null;
            targetCheeseMine = null;
        }
        
        if ((globalArraySymmetry & mapData.symmetry) < globalArraySymmetry) {
            Comms.squeakSymmetry(rc, mapData.symmetry);
        }
    }

    private boolean canSacrifice() throws GameActionException {
        int[] summonLocInts = Global.readSummonInts();
        if (summonLocInts[0] != 1023 || summonLocInts[1] != 1023)
            return true;
        return false;
    }

    private MapLocation closestRat() {
        MapLocation enemyRatLocation = null;
        MapLocation org = rc.getLocation();

        for (RobotInfo enemy: enemies) {
            if (enemyRatLocation == null) {
                enemyRatLocation = enemy.getLocation();
            }
            else if (org.distanceSquaredTo(enemyRatLocation) > org.distanceSquaredTo(enemy.getLocation())) {
                enemyRatLocation = enemy.getLocation();
            }
        }

        return enemyRatLocation;
    }

    private RobotInfo closestRatInfo() {
        RobotInfo closest = null;
        int bestDist = Integer.MAX_VALUE;
        MapLocation here = rc.getLocation();

        for (RobotInfo enemy : enemies) {
            if (enemy == null) continue;
            //if (enemy.type != UnitType.BABY_RAT) continue;

            int d = here.distanceSquaredTo(enemy.getLocation());
            if (d < bestDist) {
                bestDist = d;
                closest = enemy;
            }
        }
        return closest;
    }

    private void updateCheeseVariables() throws GameActionException {
        closestCheese = null;
        MapLocation org = rc.getLocation();
        int cheeseNum = 0;
        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.getCheeseAmount() > 0)
                cheeseNum ++;
            if (mapInfo.hasCheeseMine()) updateCheeseMineRelayLoc(mapInfo.getMapLocation());
            if (closestCheese == null && mapInfo.getCheeseAmount() != 0) {
                closestCheese = mapInfo;
            }
            else if (mapInfo.getCheeseAmount() != 0 && org.distanceSquaredTo(closestCheese.getMapLocation()) > org.distanceSquaredTo(mapInfo.getMapLocation()))
                closestCheese = mapInfo;
        }
        cheeseInVision = new MapInfo[cheeseNum];
        int j = 0;
        for (int i = 0; i < mapInfos.length; i ++) {
            if (mapInfos[i].getCheeseAmount() != 0) {
                cheeseInVision[j] = mapInfos[i];
                j ++;
            }
        }
    }

    private void updateCheeseMineRelayLoc(MapLocation loc) throws GameActionException {
        MapLocation[] cheeseMines = Global.readCheeseMineLocations();
        for (int i = 0; i < cheeseMines.length; i++) {
            if (cheeseMines[i] == loc) return;
        }
        cheeseMineRelayLoc = loc;
    }

    private MapLocation randomCheeseMine() throws GameActionException {
        MapLocation[] cheeseMines = Global.readCheeseMineLocations();
        if (cheeseMines.length == 0) return null;
        return cheeseMines[RNG.rng.nextInt(cheeseMines.length)];
    }

    private void updateRushLocation() throws GameActionException {
        boolean validLocation = false;
        boolean remainingLocation = false;
        for (MapLocation loc : possibleKingLocations) {
            if (loc != null) {
                if (rushLocation == loc) validLocation = true;
                remainingLocation = true;
            }
        }

        if (!validLocation) {
            rushLocation = null;
            if (remainingLocation) {
                while (true) {
                    int rndm = RNG.rng.nextInt(3);
                    rushLocation = possibleKingLocations[rndm];
                    if (rushLocation != null) break;
                }
                validLocation = true;
            }
        }

        if (validLocation) {
            if (rc.canSenseLocation(rushLocation)) {
                RobotInfo robot = rc.senseRobotAtLocation(rushLocation);
                if (robot == null) {
                    for (int i = 0; i < possibleKingLocations.length; i ++) {
                        if (rushLocation == possibleKingLocations[i]) {
                            possibleKingLocations[i] = null;
                            validLocation = false;
                            rushLocation = null;
                        }
                    }
                }
            }
        }
    }
}
