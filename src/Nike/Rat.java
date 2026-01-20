package Nike;

import battlecode.common.*;
import Nike.Helpers.*;
import Nike.Managers.Global;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import Nike.RatKing.KingManager;
import Nike.Helpers.Vision;
import Nike.Utils.RNG;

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
        KingManager.init(robot);

        // NAV INITIALIZATION
        BugNavigator.turnRight = rc.getRoundNum() % 2 == 0;
    }

    // ==========================================================================

    public void start() throws GameActionException {
        Global.update();
        //VisionManager.update();
        //MapData.update(VisionManager.mapInfos);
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
}
