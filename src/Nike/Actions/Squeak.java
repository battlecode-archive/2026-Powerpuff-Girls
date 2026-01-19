package Nike.Actions;

import battlecode.common.*;
import Nike.Helpers.Comms;
import Nike.Helpers.Constants;
import Nike.Managers.VisionManager;
import Nike.Rat;

public class Squeak {
    private static int lastSqueaked = 2;
    public static void runSqueakEnemyKing() throws GameActionException {
        // only squeak if squeak cooldown is down or if the new seen position is not the old position
        if (VisionManager.closestEnemyRatKing != null && (lastSqueaked >= Constants.ENEMY_KING_SQUEAK_COOLDOWN ||
                                            !VisionManager.closestEnemyRatKing.getLocation().equals(VisionManager.learnedEnemyKingLocation))) {
            Comms.squeakEnemyKingLocation(VisionManager.closestEnemyRatKing.getLocation());
            VisionManager.updateLearnedEnemyKingLocation(VisionManager.closestEnemyRatKing.getLocation());
            lastSqueaked = 0;
        }
        else {
            Message[] messages = Comms.getSqueaksLastTurn();
            // only squeak if squeak cooldown is down or if the squeaked position received is a new location
            if (messages.length != 0 && lastSqueaked >= Constants.ENEMY_KING_SQUEAK_COOLDOWN) {
                MapLocation enemyRatKing = Comms.getClosestEnemyKingLocationSqueaked(messages);
                if (enemyRatKing != null) {
                    Comms.squeakEnemyKingLocation(enemyRatKing);
                    lastSqueaked = 0;
                    VisionManager.updateLearnedEnemyKingLocation(enemyRatKing);
                }
            }
            else {
                lastSqueaked ++;
            }
        }
    }
    public static void runSqueakCombat() throws GameActionException {
        if (VisionManager.closestEnemy != null) {

        }
    }

    public static void squeakBeingCarried(boolean carried) throws GameActionException {
        if (carried) {
            MapLocation currentLoc = Rat.rc.getLocation();
            Comms.squeakBeingCarried(currentLoc); 
        }
    }
}
