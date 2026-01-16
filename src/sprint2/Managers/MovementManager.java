package sprint2.Managers;

import battlecode.common.*;
import sprint2.Helpers.Combat;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Vision;

public class MovementManager {

    private static RobotController rc;
    private static Direction[] directions;
    public static void init(RobotController robot) {
        rc = robot;
        directions = Direction.values();
    }
    public static boolean moveAggresive() throws GameActionException {
        int[] scores = null;
        scores = Combat.getAllScoresAggressive(rc.getHealth(), rc.getCarrying(), rc.isActionReady(), rc.canThrowRat(), rc.getLocation(), 
                                                    VisionManager.enemies, VisionManager.allies, VisionManager.cats);
        return moveHelper(scores);
    }
    public static boolean moveDefensive() throws GameActionException {
        int[] scores = null;
        scores = Combat.getAllScoresDefender(rc.getHealth(), rc.getCarrying(), rc.isActionReady(), rc.canThrowRat(), rc.getLocation(), 
                                                    VisionManager.enemies, VisionManager.allies, VisionManager.cats);
        return moveHelper(scores);
    }
    public static boolean moveRetreater() throws GameActionException {
        int[] scores = null;
        scores = Combat.getAllScoresRetreater(rc.getHealth(), rc.getCarrying(), rc.isActionReady(), rc.canThrowRat(), rc.getLocation(), 
                                                    VisionManager.enemies, VisionManager.allies, VisionManager.cats);
        return moveHelper(scores);
    }
    public static boolean moveHelper(int[] scores) throws GameActionException {
        if (scores == null) return false;
        if (!rc.isMovementReady()) return false;

        int bestIdx = -1;
        int bestScore = Integer.MIN_VALUE;

        for (int i = 0; i < scores.length; i++) {
            Direction d = directions[i];

            // Skip illegal moves EXCEPT center
            if (d != Direction.CENTER && !rc.canMove(d)) continue;

            if (scores[i] > bestScore) {
                bestScore = scores[i];
                bestIdx = i;
            }
        }

        if (bestIdx == -1) return false;

        Direction bestDir = directions[bestIdx];
        // If center wins, do nothing
        if (bestDir == Direction.CENTER) return false;
        // try to turn towards enemy
        if (VisionManager.secondClosestEnemy != null)
            if (rc.canTurn())
                rc.turn(rc.getLocation().directionTo(VisionManager.secondClosestEnemy.getLocation()));
                    if (rc.canMove(bestDir))
                        rc.move(bestDir);
        return true;
    }
}
