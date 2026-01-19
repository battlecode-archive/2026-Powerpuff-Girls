package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class Throw {
    public static boolean cost() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation currLoc = rc.getLocation();

        Direction[] movement = new Direction[9];
        Direction[] attack = new Direction[9];
        Direction[] kill = new Direction[9];

        Direction d = rc.getDirection();
        movement[0] = Direction.NORTH;
        movement[1] = Direction.NORTHEAST;
        movement[2] = Direction.EAST;
        movement[3] = Direction.SOUTHEAST;
        movement[4] = Direction.SOUTH;
        movement[5] = Direction.SOUTHWEST;
        movement[6] = Direction.WEST;
        movement[7] = Direction.NORTHWEST;
        movement[8] = Direction.CENTER;
        
        boolean found = false;

        for (int i = 0; i < 9; i++) {
            Direction move = movement[i];
            MapLocation newLoc = currLoc.add(move);
            if (rc.onTheMap(currLoc)) continue;

            for (RobotInfo enemy: VisionManager.enemies) {
                MapLocation enemyLoc = enemy.getLocation();
                Direction dirToEnemy = newLoc.directionTo(enemyLoc);

                if (
                    newLoc.add(dirToEnemy).add(dirToEnemy).equals(enemyLoc) &&
                    ! (
                        MapData.getMapInfo(newLoc.add(dirToEnemy)).isPassable() ||
                        rc.senseRobotAtLocation(newLoc.add(dirToEnemy)) != null
                    )
                ) {
                    if (enemy.getHealth() <= Constants.ONE_SHOT_THROW_THRESHOLD) {
                        kill[i] = newLoc.directionTo(enemyLoc);
                    } else {
                        attack[i] = newLoc.directionTo(enemyLoc);
                    }
                }

                if (kill[i] != null && attack[i] != null) break;
            }
        }
        
        return found;
    }
}
