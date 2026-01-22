package Nike.Actions;

import Nike.Rat;
import Nike.Helpers.Comms;
import Nike.Utils.Encoder;
import battlecode.common.*;
import Nike.Managers.VisionManager;

public class TurnToEnemy {
    public static boolean run() throws GameActionException {
        RobotController rc = Rat.rc;
        int roundNum = rc.getRoundNum();
        Message[] thisTurn = rc.readSqueaks(roundNum);
        Message[] lastTurn = rc.readSqueaks(roundNum - 1);

        if (VisionManager.closestEnemy != null) return false;

        MapLocation closest = null;
        for (Message m: thisTurn) {
            MapLocation enemyLoc = parse(m);
            if (enemyLoc == null) continue;
            if (closest == null)
                closest = enemyLoc;
            else if (Rat.distTo(enemyLoc) < Rat.distTo(closest))
                closest = enemyLoc;
        }

        for (Message m: lastTurn) {
            MapLocation enemyLoc = parse(m);
            if (enemyLoc == null) continue;
            if (closest == null)
                closest = enemyLoc;
            else if (Rat.distTo(enemyLoc) < Rat.distTo(closest))
                closest = enemyLoc;
        }

        if (closest != null) {
            Direction d = Rat.dirTo(closest);
            if (d != Direction.CENTER && rc.canTurn()) {
                rc.turn(d);
                return true;
            }
        }

        return false;
    }

    public static MapLocation parse(Message m) throws GameActionException {
        int bytes = m.getBytes();
        int type = Encoder.getType(bytes);
        if (type == Comms.ENEMY_LOCATION) {
            int x = Encoder.getX(bytes);
            int y = Encoder.getY(bytes);
            return new MapLocation(x, y);
        }
        return null;
    }
}
