package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.MapData;
import sprint2.Managers.VisionManager;

public class BugNavigator {
    private static int MAX_STACK_SIZE = 100;
    private static Direction[] bugStack = new Direction[MAX_STACK_SIZE];
    private static int bugStackIndex = 0;
    private static MapLocation lastTargetLocation = null;
    private static MapLocation lastLocation;
    private static MapLocation currentLocation;

    public static boolean turnRight; // BugNav alternate
    public static boolean lookRight = true; // Rat direction

    public static void moveTo(MapLocation loc) throws GameActionException {
        RobotController rc = Rat.rc;
        currentLocation = rc.getLocation();

        if (loc.equals(currentLocation))
            return;

        //rc.setIndicatorLine(rc.getLocation(),loc,0,255,0);
        if(!rc.isMovementReady()){
            return;
        }
        lastLocation = currentLocation;
        currentLocation = rc.getLocation();
        if(lastTargetLocation == null || lastTargetLocation.distanceSquaredTo(loc) > 8 || bugStackIndex >= MAX_STACK_SIZE-10){
            bugStack = new Direction[MAX_STACK_SIZE];
            bugStackIndex = 0;
            lastTargetLocation = loc;
            lastLocation = rc.getLocation();
        }
        if(lastTargetLocation != null && lastTargetLocation.distanceSquaredTo(loc) <= 8){
            lastTargetLocation = loc;
        }

        while(bugStackIndex != 0 && (rc.canMove(bugStack[bugStackIndex-1]) && !tooCloseToEnemyTower(rc.getLocation().add(bugStack[bugStackIndex-1])) || (bugStackIndex > 1 && rc.canMove(bugStack[bugStackIndex-2]) && !tooCloseToEnemyTower(rc.getLocation().add(bugStack[bugStackIndex-2])) && !rc.getLocation().add(bugStack[bugStackIndex-2]).equals(lastLocation)))){
            bugStackIndex--;
        }
        if(reachableFrom(rc.getLocation(), loc)){
            bugStack = new Direction[MAX_STACK_SIZE];
            bugStackIndex = 0;
        }

        // going directly to the target
        if(bugStackIndex == 0){
            Direction dirToTarget = Rat.dirTo(loc);
            if (dirToTarget == Direction.CENTER)
                return;
            Direction bestDir = null;
            int bestScore = -9999;
            boolean ignoreEmpty = false; // rc.getType() == UnitType.SOLDIER && state != UnitState.REFILLING;
            int score1 = tileScore(rc.getLocation().add(dirToTarget), ignoreEmpty);
            int score2 = tileScore(rc.getLocation().add(dirToTarget.rotateLeft()), ignoreEmpty);
            int score3 = tileScore(rc.getLocation().add(dirToTarget.rotateRight()), ignoreEmpty);

            // jiggle if cardinal
            // if(dirToTarget.ordinal() % 2 == 0 && Rat.distTo(loc) > 50){
            //     if(rc.getRoundNum()%4 < 2) score2++;
            //     else score3++;
            // }
            if((rc.canMove(dirToTarget) || rc.canRemoveDirt(rc.getLocation().add(dirToTarget))) && score1 > bestScore && !rc.getLocation().add(dirToTarget).equals(lastLocation)){
                bestDir = dirToTarget;
                bestScore = score1;
            }
            if((rc.canMove(dirToTarget.rotateLeft()) || rc.canRemoveDirt(rc.getLocation().add(dirToTarget.rotateLeft()))) && score2 > bestScore && !rc.getLocation().add(dirToTarget.rotateLeft()).equals(lastLocation)){
                bestDir = dirToTarget.rotateLeft();
                bestScore = score2;
            }
            if((rc.canMove(dirToTarget.rotateRight()) || rc.canRemoveDirt(rc.getLocation().add(dirToTarget.rotateRight()))) && score3 > bestScore && !rc.getLocation().add(dirToTarget.rotateRight()).equals(lastLocation)){
                bestDir = dirToTarget.rotateRight();
                bestScore = score3;
            }
            if(bestDir != null && bestScore > -20){
//                debugString.append("Direct Move");
                wrappedStrafeMove(bestDir);
                return;
            }

            // check if all units are robots
            MapLocation locCheck = rc.getLocation().add(dirToTarget);
            boolean checkFrontRobot = rc.onTheMap(locCheck) && rc.canSenseRobotAtLocation(locCheck);
            locCheck = rc.getLocation().add(dirToTarget.rotateLeft());
            boolean checkLeftRobot = rc.onTheMap(locCheck) && rc.canSenseRobotAtLocation(locCheck);
            locCheck = rc.getLocation().add(dirToTarget.rotateRight());
            boolean checkRightRobot = rc.onTheMap(locCheck) && rc.canSenseRobotAtLocation(locCheck);
            if(checkFrontRobot && checkLeftRobot && checkRightRobot){
                fuzzyMove(dirToTarget.opposite());
                return;
            }

            bugStack[bugStackIndex] = turnRight ? dirToTarget.rotateLeft() : dirToTarget.rotateRight();
            bugStackIndex++;
        }
        // add subsequent directions if cant move towards the target
        if (turnRight) {
            Direction dir = bugStack[bugStackIndex - 1].rotateRight();
            for (int i = 0; i < 8; i++) {
                if (!rc.canMove(dir) || tooCloseToEnemyTower(rc.getLocation().add(dir))) {
                    if(!rc.onTheMap(rc.getLocation().add(dir))){
                        bugStack = new Direction[MAX_STACK_SIZE];
                        bugStackIndex = 0;
                        turnRight = !turnRight;
                        break;
                    }
                    bugStack[bugStackIndex] = dir;
                    bugStackIndex++;
                } else {
//                    debugString.append("Wall Following ");
                    wrappedStrafeMove(dir);
                    return;
                }
                dir = dir.rotateRight();
            }
        } else {
            Direction dir = bugStack[bugStackIndex - 1].rotateLeft();
            for (int i = 0; i < 8; i++) {
                if (!rc.canMove(dir) || tooCloseToEnemyTower(rc.getLocation().add(dir))) {
                    if(!rc.onTheMap(rc.getLocation().add(dir))){
                        bugStack = new Direction[MAX_STACK_SIZE];
                        bugStackIndex = 0;
                        turnRight = !turnRight;
                        break;
                    }
                    bugStack[bugStackIndex] = dir;
                    bugStackIndex++;
                } else {
//                    debugString.append("Wall Following ");
                    wrappedStrafeMove(dir);
                    return;
                }
                dir = dir.rotateLeft();
            }
        }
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

    public static void reset() throws GameActionException {
        bugStackIndex = 0; 
        lastTargetLocation = null; 
        lastLocation = null; 
        turnRight = !turnRight;
    }

    public static boolean tooCloseToEnemyTower(MapLocation loc) throws GameActionException{
        // for(RobotInfo enemyTower : enemyTowers){
        //     if(enemyTower.location.distanceSquaredTo(loc) <= enemyTower.type.actionRadiusSquared){
        //         return true;
        //     }
        // }
        // if(mapData.enemyDefenseTowers.size() != 0){
        //     for(RobotInfo enemyTower : mapData.enemyDefenseTowers.getArray()){
        //         if(enemyTower.location.distanceSquaredTo(loc) <= enemyTower.type.actionRadiusSquared){
        //             return true;
        //         }
        //     }
        // }
        // return !Nav.valid(loc);
        return false;
    }

    public static int tileScore(MapLocation loc, boolean ignoreEmpty) throws GameActionException{
        return tileScore(loc, ignoreEmpty, false);
    }

    public static int tileScore(MapLocation loc, boolean ignoreEmpty, boolean checkAllyBehind) throws GameActionException{
        RobotController rc = Rat.rc;
        int score = 0;
        if (!rc.onTheMap(loc)) return -9999;
        MapInfo info = MapData.getMapInfo(loc);
        if (info == null) return 0;
        if (info.isWall()) return -9999;
        if (info.isDirt()) {
            if (rc.getActionCooldownTurns() != 0) return -5000;
            // else score -= 5;
        }
        if (VisionManager.lastSeenClosestCat != null)
            score += Rat.distTo(VisionManager.lastSeenClosestCat.getLocation());
        return score;
        // if(tooCloseToEnemyTower(loc)){
        //     score -= 20;
        // }
        // if(mapData.enemyDefenseTowers.size() != 0){
        //     for(RobotInfo enemyTower : mapData.enemyDefenseTowers.getArray()){
        //         if(enemyTower.location.distanceSquaredTo(loc) <= enemyTower.type.actionRadiusSquared){
        //             score -= 10000;
        //             break;
        //         }
        //     }
        // }

        // if(info.getPaint().isAlly()){
        //     score -= mapData.getAdjacentAllies(loc);
        //     return score;
        // }

        // boolean allyBehind = false;
        // if(checkAllyBehind) {
        //     Direction dirToTile = rc.getLocation().directionTo(loc);
        //     MapLocation loc1 = loc.add(dirToTile);
        //     MapLocation loc2 = loc.add(dirToTile.rotateLeft());
        //     MapLocation loc3 = loc.add(dirToTile.rotateRight());
        //     allyBehind = (rc.onTheMap(loc1) && mapData.getMapInfo(loc1).getPaint().isAlly()) ||
        //             (rc.onTheMap(loc2) && mapData.getMapInfo(loc2).getPaint().isAlly()) ||
        //             (rc.onTheMap(loc3) && mapData.getMapInfo(loc3).getPaint().isAlly());
        // }
        // if(info.getPaint() == PaintType.EMPTY){
        //     score -= mapData.getAdjacentAllies(loc);
        //     if(!allyBehind) score -= emptyPenalty;
        // }else{
        //     score -= 2 * mapData.getAdjacentAllies(loc);
        //     if(!allyBehind) score -= 2;
        // }
        // return score;
    }

    public static void wrappedStrafeMove(Direction d) throws GameActionException {
        Nav.removeDirtPriority(d);
        if (Rat.rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT) {
            Nav.simpleMove(d);
        } else {
            Direction turnDirection;
            if (lookRight) 
                turnDirection = d.rotateRight();
            else
                turnDirection = d.rotateLeft();
            boolean success = Nav.strafeMove(d, turnDirection);
            if (success)
                lookRight = !lookRight;
        }
    
    }

    public static boolean reachableFrom(MapLocation loc, MapLocation target) throws GameActionException {
        MapInfo targetInfo = MapData.mapInfos[target.x][target.y];
        if (targetInfo == null || targetInfo.isWall()) {
            return false;
        }
        MapLocation checkLoc = loc;
        while(!checkLoc.equals(target)){
            MapInfo info = MapData.mapInfos[checkLoc.x][checkLoc.y];
            if(!Rat.rc.onTheMap(checkLoc) || (info == null || info.isWall())){
                return false;
            }
            checkLoc = checkLoc.add(checkLoc.directionTo(target));
        }
        return true;
    }
}