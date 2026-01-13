package sprint2;

import battlecode.common.*;
import sprint2.Helpers.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Managers.Vision;
import sprint2.Utils.RNG;

abstract public class Rat {
    public static RobotController rc;
    public static MapLocation currentLocation;
    public static MapLocation spawnLocation;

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

    protected enum RatState {
        SPAWN
    }

    protected RatState state = null;
    protected RatState prevState = null;

    protected int spawnRound;

    public Rat(RobotController robot) throws GameActionException {
        rc = robot;
        spawnRound = rc.getRoundNum();
        spawnLocation = rc.getLocation();

        
        RNG.init();
        MapData.init();
        Explore.init();
    }

    // ==========================================================================

    public void start() throws GameActionException {
        currentLocation = rc.getLocation(); 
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

        Global.update();
        MapData.update(mapInfos);
    };

    abstract public void turn() throws GameActionException;
    abstract public void end() throws GameActionException;

    // ==========================================================================

    public static int distTo(MapLocation loc) throws GameActionException {
        return rc.getLocation().distanceSquaredTo(loc);
    }

    public static Direction dirTo(MapLocation loc) throws GameActionException {
        return rc.getLocation().directionTo(loc);
    }

    public void run() {
        while (true) {
            try {
                start();
                turn();
                end();
            } catch (GameActionException e) {

            } finally {
                Clock.yield();
            }
        }
    }
}
