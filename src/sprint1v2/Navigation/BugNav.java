package sprint1v2.Navigation;

import battlecode.common.*;
import java.util.Random;

public class BugNav {

    private enum Turn {
        LEFT,
        RIGHT
    }
    private static boolean isTracing = false;
    private static Direction tracingDirection = null;
    private static MapLocation closestLocation = null;
    private static int smallestDistance = 10000000;
    private static Turn turn = null;
    private static MapLocation previousLocation = null;
    static final Random rng = new Random(999);
    public BugNav(){};
    /**
     * moves one square toward target via bug nav algorithm, traces around obstacles
     * @param rc
     * @param target
     */
    public static void BugNav1(RobotController rc, MapLocation target) {
        // if out of movement turns, do nothing
        if (rc.getMovementCooldownTurns() != 0) {}
        else if (!isTracing) {
            MapLocation origin = rc.getLocation();
            Direction moveDirection = origin.directionTo(target);
            if (rc.canMove(moveDirection)) {
                try {
                    rc.move(moveDirection);
                } catch (GameActionException e) {

                }
            }
            // enter tracing mode
            else {
                isTracing = true;
                tracingDirection = moveDirection;
            }
        }
        // tracing mode
        else {
            if (rc.getLocation().equals(closestLocation)) {
                isTracing = false;
                tracingDirection = null;
                smallestDistance = 1000000;
                closestLocation = null;
            }
            else {
                int curDistance = rc.getLocation().distanceSquaredTo(target);
                if (curDistance < smallestDistance) {
                    smallestDistance = curDistance;
                    closestLocation = rc.getLocation();
                }

                if (rc.canMove(tracingDirection)) {
                    try {
                        rc.move(tracingDirection);
                        tracingDirection = tracingDirection.rotateRight();
                        tracingDirection = tracingDirection.rotateRight();

                    } catch (GameActionException e) {

                    }
                }
                else {
                    for (int i = 0; i < 8; i ++) {
                        tracingDirection = tracingDirection.rotateLeft();
                        if (rc.canMove(tracingDirection)) {
                            try {
                                rc.move(tracingDirection);
                                tracingDirection = tracingDirection.rotateRight();
                                tracingDirection = tracingDirection.rotateRight();
                            } catch (GameActionException e) {

                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    public static void BugNavExplore(RobotController rc, Direction direction) {
        if (rc.getMovementCooldownTurns() != 0) {}
        else if (!isTracing) {
            // move in that direction unless previous location is the location to move to, we don't want to backtrack
            if (rc.canMove(direction) && (previousLocation == null || !previousLocation.equals(rc.adjacentLocation(direction)))) {
                try {
                    previousLocation = rc.getLocation();
                    rc.move(direction);
                }
                catch (GameActionException e) {
                
                }
            }
            // enter tracing mode
            else {
                // trace along wall as right side or left side randomly
                int randomDirection = rng.nextInt(2);
                if (randomDirection == 0) {
                    turn = Turn.LEFT;
                }
                else {
                    turn = Turn.RIGHT;
                }
                isTracing = true;
                tracingDirection = direction;
                for (int i = 0; i < 8; i ++) {
                    if (turn == Turn.LEFT)
                        tracingDirection = tracingDirection.rotateLeft();
                    else
                        tracingDirection = tracingDirection.rotateRight();

                    if (rc.canMove(tracingDirection)) {
                        try {
                            previousLocation = rc.getLocation();
                            rc.move(tracingDirection);
                        } catch (GameActionException e) {

                        }
                        break;
                    }
                }
            }
        }
        // tracing mode
        else {
            // exit tracing mode
            if (rc.canMove(direction) && !previousLocation.equals(rc.adjacentLocation(direction))) {
                isTracing = false;
                tracingDirection = null;
                previousLocation = null;
            }
            // if you can turn right, you should. Otherwise, turn left
            else {
                Direction rightDirection;
                Direction doubleRightDirection;
                if (turn == Turn.LEFT) {
                    rightDirection = tracingDirection.rotateRight();
                    doubleRightDirection = rightDirection.rotateRight();
                }
                else {
                    rightDirection = tracingDirection.rotateLeft();
                    doubleRightDirection = rightDirection.rotateRight();
                }    

                if (rc.canMove(doubleRightDirection)) {
                    try {
                        previousLocation = rc.getLocation();
                        rc.move(doubleRightDirection);
                    } catch (GameActionException e) {

                    }
                }
                else if (rc.canMove(rightDirection)) {
                    try {
                        previousLocation = rc.getLocation();
                        rc.move(rightDirection);
                    } catch (GameActionException e) {

                    }
                }
                else {
                    for (int i = 0; i < 8; i ++) {
                        // maybe add to if statement later
                        if (rc.canMove(tracingDirection)) {
                            try {
                                previousLocation = rc.getLocation();
                                rc.move(tracingDirection);
                            } catch (GameActionException e) {

                            }
                            break;
                        }
                        if (turn == Turn.LEFT)
                            tracingDirection = tracingDirection.rotateLeft();
                        else
                            tracingDirection = tracingDirection.rotateRight();
                    }
                }
            }
        }
    }
}
