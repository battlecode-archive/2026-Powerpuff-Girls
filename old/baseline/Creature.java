package baseline;

import battlecode.common.*;
import baseline.Helpers.*;
import baseline.Utils.RNG;

abstract public class Creature {
    public static RobotController rc;
    public static MapLocation spawnLocation;
    public static MapInfo[] mapInfos;
    public static RobotInfo[] allies;
    public static RobotInfo[] enemies;
    public static RobotInfo[] cats;

    protected enum RatState {
        EXPLORE,
        PICK,
        RETREAT,
        SPAWN,
        GATHER, // gather cheese
        DELIVER, // deliver cheese to rat king
        FIGHT,
        MISSILE,
        DEFEND,
        CHEESE_MINE,
        SACRIFICE, // navigate to summoning loc
        ASSASSINATE, // rush the ratking
        BAIT,
        TRACK
    }
    protected RatState state = null;
    protected RatState prevState = null;

    protected Explore explore;
    protected MapData mapData;
    protected Nav nav;
    protected Team team;
    protected ThreatTracker threatTracker;

    protected int spawnRound;

    public Creature(RobotController robot) throws GameActionException {
        rc = robot;
        RNG.init(rc.getID());
        spawnRound = rc.getRoundNum();
        spawnLocation = rc.getLocation();
        mapData = new MapData(rc.getMapHeight(), rc.getMapWidth());
        explore = new Explore(rc, mapData);
        nav = new Nav(rc);
        team = rc.getTeam();
        threatTracker = new ThreatTracker(rc);
    }

    protected void senseNearby() throws GameActionException {
        mapInfos = rc.senseNearbyMapInfos();
        mapData.updateMapData(mapInfos);
        allies = rc.senseNearbyRobots(-1, team);
        enemies = rc.senseNearbyRobots(-1, team.opponent());
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);
        threatTracker.updateThreat(enemies, cats, allies);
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
