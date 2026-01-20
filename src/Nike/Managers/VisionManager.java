package Nike.Managers;

import battlecode.common.*;
import Nike.Rat;
import Nike.Helpers.Mine;
import Nike.Helpers.Vision;

public class VisionManager {
    public static MapInfo[] mapInfos;
    public static MapInfo[] cheeseMines;
    public static MapInfo[] cheese;
    public static MapInfo closestCheeseMine;
    public static MapInfo closestCheese;
    public static RobotInfo[] enemies;
    public static RobotInfo[] allies;
    public static RobotInfo[] cats;
    public static RobotInfo closestEnemy;
    public static RobotInfo closestAlly;
    public static RobotInfo closestCat;
    public static MapLocation allyRatKingLocation;
    public static RobotController rc;

    public static RobotInfo lastSeenClosestCat;
    public static RobotInfo closestEnemyRatKing;
    public static MapLocation learnedEnemyKingLocation;
    public static MapLocation unknownCheeseMine;
    public static MapLocation[] globalCheeseMines;
    public static int lastRoundSeenCheese = -1;

    public static Message[] messages;

    public static RobotInfo secondClosestEnemy;

    public static void init(RobotController robot) throws GameActionException {
        rc = robot;
        update();
    }
    public static void update() throws GameActionException {
        MapLocation currentLocation = rc.getLocation(); 
        // update all vision
        mapInfos = rc.senseNearbyMapInfos();
        allies = rc.senseNearbyRobots(-1, Rat.rc.getTeam());
        enemies = rc.senseNearbyRobots(-1, Rat.rc.getTeam().opponent());
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        cheeseMines = Vision.senseNearbyCheeseMines(currentLocation, mapInfos);
        cheese = Vision.senseNearbyCheese(currentLocation, mapInfos);
        // update closest
        closestEnemy = Vision.getClosestRobot(currentLocation, enemies);
        closestAlly = Vision.getClosestRobot(currentLocation, allies);
        closestCat = Vision.getClosestRobot(currentLocation, cats);
        closestCheeseMine = Vision.getClosestMapInfo(currentLocation, cheeseMines);
        closestCheese = Vision.getClosestMapInfo(currentLocation, cheese);
        closestEnemyRatKing = Vision.getClosestType(currentLocation, enemies, UnitType.RAT_KING);
        globalCheeseMines = Global.readCheeseMineLocations();

        messages = Rat.rc.readSqueaks(Rat.rc.getRoundNum() - 1);
        if (!Vision.checkRobotInfoOnMapInfo(mapInfos, learnedEnemyKingLocation, closestEnemyRatKing)) {
            learnedEnemyKingLocation = null;
        }

        if (lastSeenClosestCat == null) {
            lastSeenClosestCat = closestCat;
        } else if (closestCat != null) {
            lastSeenClosestCat = closestCat;
        }

        if (unknownCheeseMine == null) {
            for (MapInfo info: cheeseMines) {
                if (!Mine.knownCheeseMine(info.getMapLocation())) {
                    unknownCheeseMine = info.getMapLocation();
                }
            }
        } else {
            if (Mine.knownCheeseMine(unknownCheeseMine))
                unknownCheeseMine = null;
        }

        secondClosestEnemy = null;
        for (RobotInfo enemy: enemies) {
            if (enemy != closestEnemy) {
                if (secondClosestEnemy == null)
                    secondClosestEnemy = enemy;
                if (Rat.distTo(enemy.getLocation()) < Rat.distTo(secondClosestEnemy.getLocation()))
                    secondClosestEnemy = enemy;
            }
        }

        if (lastRoundSeenCheese == -1 || closestCheese != null) lastRoundSeenCheese = Rat.rc.getRoundNum();

        allyRatKingLocation = Vision.getClosestRatKing(currentLocation, Global.readKingLocations()); //Global.readRatKingLoc(0); // Vision.getClosestRatKingLoc(allies);
    };
    public static void updateForMicro() throws GameActionException {
        MapLocation currentLocation = rc.getLocation(); 
        enemies = rc.senseNearbyRobots(-1, Rat.rc.getTeam().opponent());
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);
    }
    public static void updateEnemies() throws GameActionException {

        MapLocation currentLocation = rc.getLocation(); 
        allies = rc.senseNearbyRobots(-1, Rat.rc.getTeam());
        enemies = rc.senseNearbyRobots(-1, Rat.rc.getTeam().opponent());
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        closestEnemy = Vision.getClosestRobot(currentLocation, enemies);
        closestAlly = Vision.getClosestRobot(currentLocation, allies);
        closestCat = Vision.getClosestRobot(currentLocation, cats);
        closestEnemyRatKing = Vision.getClosestType(currentLocation, enemies, UnitType.RAT_KING);
    }
    public static void updateLearnedEnemyKingLocation(MapLocation location) {
        learnedEnemyKingLocation = location;
    }
    public static void updateCat() throws GameActionException {
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        closestCat = Vision.getClosestRobot(Rat.rc.getLocation(), cats);
        if (lastSeenClosestCat == null || closestCat != null)
            lastSeenClosestCat = closestCat;
    }
    
}
