package sprint2.Managers;

import battlecode.common.*;
import sprint2.Helpers.Combat;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Nav;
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
    public static boolean moveDefault() throws GameActionException {
        int[] scores = null;
        scores = Combat.getAllScores(rc.getHealth(), rc.getCarrying(), rc.isActionReady(), rc.canThrowRat(), rc.getLocation(), 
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
        rc.turn(rc.getLocation().directionTo(Vision.getClosestRobot(rc.getLocation(), VisionManager.enemies).getLocation()));
        //rc.turn(rc.getLocation().directionTo(VisionManager.targetEnemy));
        rc.move(bestDir);
        return true;
    }


    public static void movePrototype() throws GameActionException {
        // move away if we have less allies than enemies
        Direction d = rc.getLocation().directionTo(VisionManager.closestEnemy.getLocation());
        if (Combat.facingAway(VisionManager.closestEnemy, rc.getLocation())) {
            moveAggresive();
        }
        if (VisionManager.estimatedAllies < VisionManager.enemies.length && rc.canMove(d.opposite())) {
            rc.move(d.opposite());
            return;
        }
        // if we have more allies/equal
        else {
            if (rc.getHealth() < VisionManager.closestEnemy.getHealth() && rc.canMove(d.opposite())) {
                rc.move(d.opposite());
            }
            moveAggresive();
            return;
        }
    }
    
}
