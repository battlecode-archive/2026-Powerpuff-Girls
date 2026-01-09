package baseline.Helpers;

import battlecode.common.*;

import baseline.Creature;

public class Nav {
    RobotController rc;
    boolean RIGHT;

    int MAX_STACK_SIZE = 100;
    Direction[] bugStack = new Direction[MAX_STACK_SIZE];
    int bugStackIndex = 0;
    MapLocation lastTargetLocation = null;
    MapLocation lastLocation;
    MapLocation currentLocation;
    int stuckTurns = 0;
    boolean jiggleRight = false;

    int exploreBugNavCooldown = 3;
    int directBugNavCooldown = 2;

    // Need to add dirt
    public Nav(RobotController rc) {
        this.rc = rc;
        RIGHT = rc.getID() % 2 == 0;
    }

    // AVOIDS CLUMPING
    public void bugNav(MapData mapData, MapLocation loc) throws GameActionException {
        rc.setIndicatorLine(rc.getLocation(),loc,0,255,0);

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

        // pop directions off of the stack
        while(bugStackIndex != 0 && (rc.canMove(bugStack[bugStackIndex-1]) && !badTile(rc.getLocation().add(bugStack[bugStackIndex-1])) || (bugStackIndex > 1 && rc.canMove(bugStack[bugStackIndex-2]) && !badTile(rc.getLocation().add(bugStack[bugStackIndex-2])) && !rc.getLocation().add(bugStack[bugStackIndex-2]).equals(lastLocation)))){
            bugStackIndex--;
        }

        if(reachableFrom(mapData, rc.getLocation(), loc)){
            bugStack = new Direction[MAX_STACK_SIZE];
            bugStackIndex = 0;
        }

        // going directly to the target
        if(bugStackIndex == 0){
            Direction dirToTarget = dirTo(loc);
            Direction bestDir = null;
            int bestScore = -9999;
            int score1 = tileScore(mapData, rc.getLocation().add(dirToTarget));
            int score2 = tileScore(mapData, rc.getLocation().add(dirToTarget.rotateLeft()));
            int score3 = tileScore(mapData, rc.getLocation().add(dirToTarget.rotateRight()));

            // DO NOT DELETE jiggle if cardinal
            if(dirToTarget.ordinal() % 2 == 0 && distTo(loc) > 50){
                if(rc.getRoundNum()%4 < 2) score2++;
                else score3++;
            }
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

            if(bestDir != null && bestScore > -20) {
                if (rc.canRemoveDirt(rc.getLocation().add(bestDir))) {
                    rc.removeDirt(rc.getLocation().add(bestDir));
                }
                if (rc.canTurn(bestDir)) rc.turn(bestDir);
                rc.move(bestDir);
                return;
            }

            // check if all units are robots
            MapLocation locCheck = rc.getLocation().add(dirToTarget);
            boolean checkFrontRobot = rc.onTheMap(locCheck) && rc.canSenseRobotAtLocation(locCheck);
            locCheck = rc.getLocation().add(dirToTarget.rotateLeft());
            boolean checkLeftRobot = rc.onTheMap(locCheck) && rc.canSenseRobotAtLocation(locCheck);
            locCheck = rc.getLocation().add(dirToTarget.rotateRight());
            boolean checkRightRobot = rc.onTheMap(locCheck) && rc.canSenseRobotAtLocation(locCheck);
            if(Creature.allies.length >= 2 || (checkFrontRobot && checkLeftRobot && checkRightRobot)){
                fuzzyMove(dirToTarget.opposite());
                return;
            }

            bugStack[bugStackIndex] = RIGHT ? dirToTarget.rotateLeft() : dirToTarget.rotateRight();
            bugStackIndex++;
        }
        // add subsequent directions if cant move towards the target
        if(RIGHT) {
            Direction dir = bugStack[bugStackIndex - 1].rotateRight();
            for (int i = 0; i < 8; i++) {
                if (!rc.canMove(dir) || badTile(rc.getLocation().add(dir))) {
                    if(!rc.onTheMap(rc.getLocation().add(dir))){
                        bugStack = new Direction[MAX_STACK_SIZE];
                        bugStackIndex = 0;
                        RIGHT = !RIGHT;
                        break;
                    }
                    bugStack[bugStackIndex] = dir;
                    bugStackIndex++;
                } else {
//                    debugString.append("Wall Following ");
                    simpleMove(dir);
                    return;
                }
                dir = dir.rotateRight();
            }
        }else{
            Direction dir = bugStack[bugStackIndex - 1].rotateLeft();
            for (int i = 0; i < 8; i++) {
                if (!rc.canMove(dir) || badTile(rc.getLocation().add(dir))) {
                    if(!rc.onTheMap(rc.getLocation().add(dir))){
                        bugStack = new Direction[MAX_STACK_SIZE];
                        bugStackIndex = 0;
                        RIGHT = !RIGHT;
                        break;
                    }
                    bugStack[bugStackIndex] = dir;
                    bugStackIndex++;
                } else {
//                    debugString.append("Wall Following ");
                    simpleMove(dir);;
                    return;
                }
                dir = dir.rotateLeft();
            }
        }
    };

    public void oppositeBugNav(MapData mapData, MapLocation loc) throws GameActionException {
        Direction away = dirTo(loc).opposite();
        MapLocation targetLoc = rc.getLocation().add(away).add(away).add(away);
        bugNav(mapData, targetLoc);
    }

    public void fuzzyMove(Direction dir) throws GameActionException {
        for(Direction d: fuzzyDirs(dir)){
            simpleMove(d);
        }
    }

    public void fuzzyMove(MapLocation loc) throws GameActionException{
        fuzzyMove(dirTo(loc));
    }

    public void simpleMove(Direction d) throws GameActionException {
        if (rc.canMove(d)) {
            if (rc.getDirection() != d) {
                if (rc.canTurn()) rc.turn(d);
            }
            rc.move(d);
        }
    }

    public Direction[] fuzzyDirs(Direction dir) throws GameActionException{
        if (!RIGHT) {
            return new Direction[]{
                dir,
                dir.rotateLeft(),
                dir.rotateRight(),
                dir.rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight().rotateRight()
            };
        }else{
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

    public Direction dirTo(MapLocation loc) {
        return rc.getLocation().directionTo(loc);
    }

    public int distTo(MapLocation loc) {
        return rc.getLocation().distanceSquaredTo(loc);
    }

    public boolean reachableFrom(MapData mapData, MapLocation loc, MapLocation target) throws GameActionException {
        MapInfo targetInfo = mapData.mapInfos[target.x][target.y];
        if (targetInfo == null || targetInfo.isWall()) {
            return false;
        }
        MapLocation checkLoc = loc;
        while(!checkLoc.equals(target)){
            MapInfo info = mapData.mapInfos[checkLoc.x][checkLoc.y];
            if(!rc.onTheMap(checkLoc) || (info == null || mapData.mapInfos[checkLoc.x][checkLoc.y].isWall())){
                return false;
            }
            checkLoc = checkLoc.add(checkLoc.directionTo(target));
        }
        return true;
    }

    // Improve tile scoring later
    public int tileScore(MapData mapData, MapLocation loc) throws GameActionException {
        int score = 0;
        if (!rc.onTheMap(loc)) return -9999;
        MapInfo info = mapData.getMapInfo(loc);
        if (info == null) return -9999;
        if (info.isWall()) return -9999;
        if (info.isDirt()) {
            if (rc.getActionCooldownTurns() != 0) return -9999;
            else score -= 5;
        }
        return score;
    }

    public boolean badTile(MapLocation loc) {
        return false;
    }
}
