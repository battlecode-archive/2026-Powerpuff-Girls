package sprint1v2;

import battlecode.common.*;


abstract public class Creature {
    public RobotController rc;
    protected enum RatState {
        EXPLORE,
        GATHER,
        SUMMON,
        HARASSER,
        SPAWN,
    }

    protected RatState state = null;
    protected MapLocation spawnLocation;
    public Creature(RobotController robot) throws GameActionException {
        rc = robot;
        spawnLocation = rc.getLocation();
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
