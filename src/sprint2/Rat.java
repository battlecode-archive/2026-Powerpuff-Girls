package sprint2;

import battlecode.common.*;
import sprint2.Helpers.*;
import sprint2.Managers.ActionManager;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Managers.MovementManager;
import sprint2.Managers.VisionManager;
import sprint2.Helpers.Vision;
import sprint2.Utils.RNG;

abstract public class Rat {
    public static RobotController rc;
    public static MapLocation currentLocation;
    public static MapLocation spawnLocation;

    protected enum RatState {
        SPAWN
    }

    public static int W;
    public static int H;

    protected RatState state = null;
    protected RatState prevState = null;

    public static int spawnRound;

    public Rat(RobotController robot) throws GameActionException {
        rc = robot;
        spawnRound = rc.getRoundNum();
        spawnLocation = rc.getLocation();
        W = rc.getMapWidth();
        H = rc.getMapHeight();

        // ORDER MATTERS
        RNG.init();
        MapData.init();
        VisionManager.init(rc);

        // MANAGER INITIALIZATION
        VisionManager.init(robot);
        ActionManager.init(robot);
        MovementManager.init(robot);
    }

    // ==========================================================================

    public void start() throws GameActionException {
        Global.update();
        VisionManager.update();
        MapData.update(VisionManager.mapInfos);
        currentLocation = rc.getLocation(); 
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
