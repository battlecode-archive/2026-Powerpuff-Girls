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

        // MANAGER INITIALIZATION
        VisionManager.init(robot);
        ActionManager.init(robot);
        MovementManager.init(robot);
    }

    // ==========================================================================

    public void start() throws GameActionException {
        currentLocation = rc.getLocation(); 
        // update all vision
        VisionManager.update();
        Global.update();
        MapData.update(VisionManager.mapInfos);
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
