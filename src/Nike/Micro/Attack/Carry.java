package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class Carry {
    public static boolean cost() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation currLoc = rc.getLocation();

        Direction[] movement = new Direction[6];
        Direction[] attack = new Direction[6];

        Direction d = rc.getDirection();
        movement[0] = Direction.CENTER;
        movement[1] = d.rotateLeft().rotateLeft();
        movement[2] = d.rotateLeft();
        movement[3] = d;
        movement[4] = d.rotateRight();
        movement[5] = d.rotateRight().rotateRight();
        
        boolean found = false;
        int health = rc.getHealth();

        for (int i = 0; i < 6; i++) {
            Direction move = movement[i];
            MapLocation newLoc = currLoc.add(move);
            if (rc.onTheMap(currLoc)) continue;

            int highestEnemyRatHealth = 0;
            for (RobotInfo enemy: VisionManager.enemies) {
                MapLocation enemyLoc = enemy.getLocation();
                Direction enemyFacing = enemy.getDirection();
                int enemyHealth = enemy.getHealth();

                if (
                    (enemyLoc.isAdjacentTo(newLoc)) &&
                    (
                        enemyHealth < health ||
                        ! (
                            enemyFacing != d &&
                            enemyFacing.rotateLeft() != d &&
                            enemyFacing.rotateRight() != d 
                        )
                    ) 
                )   {
                    if (enemyHealth > highestEnemyRatHealth) {
                        attack[i] = newLoc.directionTo(enemyLoc);
                        found = true;
                        break;
                    }
                }
            }
        }
        
        return found;
    }
}
