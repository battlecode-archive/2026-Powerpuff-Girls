package baseline;

import battlecode.common.*;
import baseline.Helpers.*;
import baseline.Utils.RNG;

abstract public class Creature {
    public RobotController rc;
    protected MapLocation spawnLocation;
    protected MapInfo[] mapInfos;
    protected RobotInfo[] allies;
    protected RobotInfo[] enemies;

    protected enum RatState {
        EXPLORE,
        PICK,
        RETREAT,
        SPAWN,
        GATHER, // gather cheese
        DELIVER, // deliver cheese to rat king
        MESSAGE, // send location of mine, king, etc
    }
    protected RatState state = null;
    protected RatState prevState = null;

    protected Explore explore;
    protected MapData mapData;
    protected Nav nav;

    protected int message = -1;

    public Creature(RobotController robot) throws GameActionException {
        rc = robot;
        spawnLocation = rc.getLocation();
        explore = new Explore(rc);
        mapData = new MapData(rc.getMapWidth(), rc.getMapHeight());
        nav = new Nav(rc);

        RNG.init(rc.getID());
    }

    protected void senseNearby() throws GameActionException {
        mapInfos = rc.senseNearbyMapInfos();
        mapData.updateMapData(mapInfos);
        allies = rc.senseNearbyRobots(-1, rc.getTeam());

        // NOT SURE IF THIS SENSE CATS PLEASE FIX
        enemies = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
    }

    abstract public void turn() throws GameActionException;

    public void run() {
        while (true) {
            try {
                turn();
            } catch (GameActionException e) {

            } finally {
                Clock.yield();
            }
        }
    }
}
