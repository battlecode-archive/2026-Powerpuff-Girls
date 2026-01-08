package baseline.Helpers;

import baseline.Utils.RNG;
import battlecode.common.*;

public class BugNav {

    private static boolean isTracing = false;
    private static Direction tracingDirection = null;
    private static MapLocation closestLocation = null;
    private static int smallestDistance = 10000000;
    
    // TODO: MOST LIKELY NEED TO ADD A VERSION OF BUGNAV THAT DOESN'T TRACE THE ENTIRE OBJECT (TRACES ENTIRE MAP WALL)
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

    // EXPLORES IN A DIRECTION WHILE RANDOMLY TURNING WHEN POSSIBLE
    public static void RandomExplore(RobotController rc, Direction direction) {
        // check if robot can move
        if (rc.getMovementCooldownTurns() != 0) {
            return;
        }
        int chance = RNG.rng.nextInt(10);
        // 60% CHANCE
        if (chance <= 2) {
            // RANDOMLY TURN
            //if (chance <= 2)
                direction = Direction.values()[RNG.rng.nextInt(8)];
            // TURN TOWARDS THE CENTER
            // else
            //     direction = rc.getLocation().directionTo(new MapLocation(rc.getMapWidth()/2, rc.getMapHeight()/2));
        }
        Direction movDirection = direction;
        int attempts = 0;
        int val = RNG.rng.nextInt(2);
        while (attempts < 8) {
            if (rc.canMove(movDirection)) {
                try {
                    rc.turn(movDirection);
                    rc.moveForward();
                } catch (GameActionException e) {

                }
            } 
            else {
                if (val == 0) {
                    movDirection = movDirection.rotateRight();
                    attempts ++;
                }
                else {
                    movDirection = movDirection.rotateLeft();
                    attempts ++;
                }
            }
        }
    }

    public static void SimpleMove(RobotController rc, Direction d) throws GameActionException {
        if (rc.getDirection() != d) {
            if (rc.canTurn()) rc.turn(d);
        }
        if (rc.canMove(d)) rc.move(d);
    }
}
