package Nike.Helpers;

import Nike.Utils.RNG;
import battlecode.common.*;
import Nike.Rat;
import Nike.Managers.*;

// UPDATE VISION MANAGER AND MAPDATA
public class Nav {
    public static final int ROUNDS_STUCK_IN_FORD = 5;
    public static final int FORD_BYTECODE_REQ = 12000;
    public static final int FORD_BYTECODE_AFTER = 4000;
    public static final int ROUNDS_STUCK_SAME_POS = 3;

    public static final int STARTING_BUGNAV_ROUNDS = 3;
    public static final int BUGNAV_ROUNDS = 20;

    private static MapLocation currentTarget = null;
    private static int minDistanceToTarget;
    private static int roundsSinceMovingCloserToTarget;
    private static int roundsSinceSamePosition;

    private static MapLocation prevLoc;

    private static boolean turnRight = true;
    private static int bugnavRounds = STARTING_BUGNAV_ROUNDS;    

    public static void moveTo(MapLocation target) throws GameActionException {
        //System.out.println("BYTES LEFT " + Clock.getBytecodesLeft());
        if (bugnavRounds > 0) {
            bugnavRounds--;
            BugNavigator.moveTo(target);
            return;
        }

        if (Rat.distTo(target) <= GameConstants.CHEESE_TRANSFER_RADIUS_SQUARED) if (Rat.rc.canTurn()) Rat.rc.turn(Rat.dirTo(target));

        Rat.rc.setIndicatorLine(Rat.rc.getLocation(), target, 255, 255, 255);

        RobotController rc = Rat.rc;
        MapLocation myLocation = rc.getLocation();
        Direction currDir = rc.getDirection();
        if (myLocation.equals(target)) {
            return;
        }

        if (currentTarget == null || !currentTarget.equals(target)) {
            reset();
        }

        currentTarget = target;

        if (!rc.isMovementReady()) {
            return;
        }

        int distanceToTarget = myLocation.distanceSquaredTo(target);
        if (distanceToTarget < minDistanceToTarget) {
            minDistanceToTarget = distanceToTarget;
            roundsSinceMovingCloserToTarget = 0;
        } else {
            roundsSinceMovingCloserToTarget++;
        }

        if (prevLoc != null && prevLoc.equals(myLocation)) {
            roundsSinceSamePosition++;
        } else {
            roundsSinceSamePosition = 0;
        }
        prevLoc = rc.getLocation();

        // if (roundsSinceSamePosition > 2) {
        //     BugNavigator.reset();
        // }

        if (roundsSinceMovingCloserToTarget < ROUNDS_STUCK_IN_FORD && Clock.getBytecodesLeft() > FORD_BYTECODE_REQ) {
            Direction bellmanFordDirection; //= BellmanFordNavigator.getBestDirection(target);;
            if (rc.getRawCheese() >= Constants.CHEESE_RETREAT_LIMIT)
                bellmanFordDirection = BellmanFordNavigator.getBestDirection(target);
            else
                bellmanFordDirection = BellmanFordCheeseNavigator.getBestDirection(target);
            if (bellmanFordDirection != null) {
                Direction turnDir;
                if (turnRight)
                    turnDir = bellmanFordDirection.rotateRight();
                else
                    turnDir = bellmanFordDirection.rotateLeft();
                rc.setIndicatorDot(rc.adjacentLocation(bellmanFordDirection), 255, 0, 0);

                removeDirtPriority(bellmanFordDirection);
                if (rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT) {
                    simpleMove(bellmanFordDirection);
                } else {
                    boolean success = strafeMove(bellmanFordDirection, turnDir);
                    if (success)
                        turnRight = !turnRight;
                }
                // System.out.println("bf " + bellmanFordDirection);
                return;
            } else {

            }
        } else {
            //System.out.println("bf n/a");
        }

        bugnavRounds = BUGNAV_ROUNDS;
        BugNavigator.reset();
        BugNavigator.moveTo(target);
    }

    public static void reset() {
        currentTarget = null;

        minDistanceToTarget = Integer.MAX_VALUE;
        roundsSinceMovingCloserToTarget = 0;
        roundsSinceSamePosition = 0;
    }

    public static void removeDirtPriority(Direction d) throws GameActionException {
        RobotController rc = Rat.rc;
        Direction currDir = rc.getDirection();
        MapLocation loc = rc.adjacentLocation(d);
        MapInfo knownInfo = MapData.getMapInfo(loc);
        if (
            knownInfo != null && 
            knownInfo.isDirt() && (
                d != currDir &&
                d != currDir.rotateLeft() &&
                d != currDir.rotateRight()
            )
        ) {
            if (rc.canTurn())
                rc.turn(d);
        }
        if (rc.canRemoveDirt(loc))
            rc.removeDirt(loc);
    }

    public static void fuzzyMove(Direction dir) throws GameActionException {
        if (dir == Direction.CENTER) return;
        for(Direction d: fuzzyDirs(dir)){
            Nav.simpleMove(d);
        }
    }

    public static void fuzzyMove(MapLocation loc) throws GameActionException{
        fuzzyMove(Rat.dirTo(loc));
    }

    public static Direction[] fuzzyDirs(Direction dir) throws GameActionException{
        if (!turnRight) {
            return new Direction[]{
                dir,
                dir.rotateLeft(),
                dir.rotateRight(),
                dir.rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight().rotateRight()
            };
        } else {
            return new Direction[] {
                dir,
                dir.rotateRight(),
                dir.rotateLeft(),
                dir.rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft().rotateLeft(),
            };
        }
    }

    // Return strafe
    public static boolean strafeMove(Direction moveDir, Direction turnDir) throws GameActionException {
        RobotController rc = Rat.rc;
        Direction currDir = rc.getDirection();
        if (rc.canMove(moveDir)) {
            if (rc.canTurn()) {
                if (currDir == moveDir) {
                    rc.move(moveDir);
                    rc.turn(turnDir);
                    return false;
                } else {
                    rc.turn(moveDir);
                    rc.move(moveDir);
                    return true;
                }
            } else {
                rc.move(moveDir);
                return moveDir != currDir;
            }
        }
        return false;
    }

    public static boolean simpleMove(Direction d) throws GameActionException {
        RobotController rc = Rat.rc;   
        if (rc.canMove(d)) {
            if (rc.canTurn() && rc.getDirection() != d)
                rc.turn(d);
            if (rc.canRemoveDirt(rc.getLocation()))
                rc.removeDirt(rc.getLocation());
            rc.move(d);
            return true;
        }
        return false;
    }

    // General valid function
    public static boolean valid(MapLocation loc) throws GameActionException {
        if (!Rat.rc.onTheMap(loc)) return false;
        MapInfo mapInfo = MapData.mapInfos[loc.x][loc.y];
        if (mapInfo != null)
            if (mapInfo.isWall()) return false;
        // if (VisionManager.cats.length > 0) {
        //     for (RobotInfo cat: VisionManager.cats) {
        //         if (Rat.distTo(cat.getLocation()) <= Constants.NAV_AVOID_CAT_DISTANCE)
        //             return false;
        //     }
        // }   
        if (VisionManager.lastSeenClosestCat != null && Rat.distTo(VisionManager.lastSeenClosestCat.getLocation()) <= Constants.NAV_AVOID_CAT_DISTANCE)
            return false;
        MapLocation allyRatKingLocation = Global.readRatKingLoc(0);
        if (
            Math.abs(allyRatKingLocation.x - loc.x) <= 1 &&
            Math.abs(allyRatKingLocation.y - loc.y) <= 1
        )
            return false;

        if (Rat.rc.canSenseLocation(loc)) {
            RobotInfo robot = Rat.rc.senseRobotAtLocation(loc);
            if (robot != null) {
                return false;
            }
        }

        return true;
    }

    public static void randomMove() throws GameActionException {
        int idx = RNG.rng.nextInt(8);
        for (int i = 0; i < 8; i++) {
            boolean success = simpleMove(Constants.adjacentDirections[(idx + i) % 8]);
            if (success) return;
        }
    }
}