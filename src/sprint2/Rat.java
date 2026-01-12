package sprint2;

import battlecode.common.*;
import sprint2.Helpers.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Utils.RNG;

abstract public class Rat {
    public static RobotController rc;
    public static MapLocation spawnLocation;
    protected int spawnRound;

    public static int W;
    public static int H;

    public static MapInfo[] mapInfos;

    public static RobotInfo[] allies;
    public static RobotInfo[] enemies;
    public static RobotInfo[] cats;

    protected enum RatState {
        SPAWN
    }

    protected RatState state = null;
    protected RatState prevState = null;


    public Rat(RobotController robot) throws GameActionException {
        rc = robot;
        spawnRound = rc.getRoundNum();
        spawnLocation = rc.getLocation();

        W = rc.getMapWidth();
        H = rc.getMapHeight();

        RNG.init();
        MapData.init();
    }

    // ==========================================================================

    public void start() throws GameActionException {
        mapInfos = rc.senseNearbyMapInfos();
        allies = rc.senseNearbyRobots(-1, rc.getTeam());
        enemies = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);

        MapData.update(mapInfos); // Update mapData
        Global.update(); // Update local copy of the global array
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
