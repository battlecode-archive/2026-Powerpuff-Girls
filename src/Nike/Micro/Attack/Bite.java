package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class Bite {
    public static boolean cost() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation currLoc = rc.getLocation();

        Direction[] movement = new Direction[6];
        Direction[] attack = new Direction[6];
        Direction[] kill = new Direction[6];

        Direction d = rc.getDirection();
        movement[0] = Direction.CENTER;
        movement[1] = d.rotateLeft().rotateLeft();
        movement[2] = d.rotateLeft();
        movement[3] = d;
        movement[4] = d.rotateRight();
        movement[5] = d.rotateRight().rotateRight();
        
        boolean found = false;

        for (int i = 0; i < 6; i++) {
            Direction move = movement[i];
            MapLocation newLoc = currLoc.add(move);
            if (rc.onTheMap(currLoc)) continue;

            for (RobotInfo enemy: VisionManager.enemies) {
                MapLocation enemyLoc = enemy.getLocation();
                
                if (
                    enemyLoc.isAdjacentTo(newLoc)
                ) {
                    if (enemy.getHealth() <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                        kill[i] = newLoc.directionTo(enemyLoc);
                        found = true;
                        break;
                    } else {
                        attack[i] = newLoc.directionTo(enemyLoc);
                    }
                }
            }
        }
        
        return found;
    }
}
