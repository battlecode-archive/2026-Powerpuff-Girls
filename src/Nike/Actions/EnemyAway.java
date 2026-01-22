package Nike.Actions;

import Nike.Rat;
import Nike.Helpers.Comms;
import Nike.Helpers.Target;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class EnemyAway {
    public static void run() throws GameActionException {
        if (
            VisionManager.enemies.length >= 3 &&
            VisionManager.messages.length == 0
        ) {
            Target.setAwayCatLocation(VisionManager.closestEnemy.getLocation());
            Direction toEnemy = Rat.dirTo(VisionManager.closestEnemy.getLocation());
            if (Rat.rc.canTurn() && toEnemy != Direction.CENTER) {
                Rat.rc.turn(toEnemy.opposite());
            }
            Comms.squeakEnemyBabyRatLocation(VisionManager.closestEnemy.getLocation());
        }
    }
}
