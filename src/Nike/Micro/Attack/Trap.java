package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class Trap {
    public static Direction[] movement;
    public static Direction[] attack;

    public static boolean cost() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation currLoc = rc.getLocation();
        Direction d = rc.getDirection();

        Direction[] movement = new Direction[9];
        Direction[] attack = new Direction[9];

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
                    newLoc.add(dirToEnemy).isAdjacentTo(enemyLoc) &&
                    ! (
                        !MapData.getMapInfo(newLoc.add(dirToEnemy)).isPassable() ||
                        rc.senseRobotAtLocation(newLoc.add(dirToEnemy)) != null
                    ) &&
                    cheeseCondition() &&
                    (
                        dirToEnemy.rotateLeft() == d ||
                        dirToEnemy == d ||
                        dirToEnemy.rotateRight() == d ||
                        rc.canTurn()
                    )
                ) {
                    if (enemy.health >= 50) {
                        attack[i] = newLoc.directionTo(enemyLoc);
                        found = true;
                        break;
                    }
                }
            }
        }
        
        return found;
    }

    public static boolean cheeseCondition() {
        return true;
    }
}
