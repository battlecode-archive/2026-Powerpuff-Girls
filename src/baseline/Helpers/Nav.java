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
    
    public void bugNav(MapData mapData, MapLocation loc) throws GameActionException {
        bugNavImpl(mapData, loc, true, 0, 1);
    }

    public void oppositeBugNav(MapData mapData, MapLocation loc) throws GameActionException {
        Direction away = dirTo(loc).opposite();
        MapLocation targetLoc = rc.getLocation().add(away).add(away).add(away);
        bugNavImpl(mapData, targetLoc, false, 0, 1);
    }

    public void baitBugNav(MapData mapData, MapLocation loc) throws GameActionException {
        bugNavImpl(mapData, loc, true, 1, 1);
    }

    public void directBugNav(MapData mapData, MapLocation loc) throws GameActionException {
        bugNavImpl(mapData, loc, true, 0, 0);
    }

    private void bugNavImpl(MapData mapData, MapLocation loc, boolean unclump, int badTileType, int moveType) throws GameActionException {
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
        while(bugStackIndex != 0 && (rc.canMove(bugStack[bugStackIndex-1]) && !badTile(rc.getLocation().add(bugStack[bugStackIndex-1]), badTileType) || (bugStackIndex > 1 && rc.canMove(bugStack[bugStackIndex-2]) && !badTile(rc.getLocation().add(bugStack[bugStackIndex-2]), badTileType) && !rc.getLocation().add(bugStack[bugStackIndex-2]).equals(lastLocation)))){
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
            // if(dirToTarget.ordinal() % 2 == 0 && distTo(loc) > 50){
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

            if(bestDir != null && bestScore > -20) {
                if (rc.canRemoveDirt(rc.getLocation().add(bestDir))) {
                    rc.removeDirt(rc.getLocation().add(bestDir));
                }
                typeMove(moveType, bestDir);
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
                fuzzyMove(moveType, dirToTarget.opposite());
                return;
            }

            bugStack[bugStackIndex] = RIGHT ? dirToTarget.rotateLeft() : dirToTarget.rotateRight();
            bugStackIndex++;
        }
        // add subsequent directions if cant move towards the target
        if(RIGHT) {
            Direction dir = bugStack[bugStackIndex - 1].rotateRight();
            for (int i = 0; i < 8; i++) {
                if (!rc.canMove(dir) || badTile(rc.getLocation().add(dir), badTileType)) {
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
                    typeMove(moveType, dir);
                    return;
                }
                dir = dir.rotateRight();
            }
        }else{
            Direction dir = bugStack[bugStackIndex - 1].rotateLeft();
            for (int i = 0; i < 8; i++) {
                if (!rc.canMove(dir) || badTile(rc.getLocation().add(dir), badTileType)) {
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
                    typeMove(moveType, dir);;
                    return;
                }
                dir = dir.rotateLeft();
            }
        }
    };

    public void fuzzyMove(int moveType, Direction dir) throws GameActionException {
        for(Direction d: fuzzyDirs(dir)){
            typeMove(moveType, d);
        }
    }

    public void fuzzyMove(int moveType, MapLocation loc) throws GameActionException{
        fuzzyMove(moveType, dirTo(loc));
    }

    public void typeMove(int type, Direction d) throws GameActionException {
        if (type == 0) simpleMove(d);
        if (type == 1) strafeMove(d);
    }

    private boolean turnRight = true;
    public void strafeMove(Direction d) throws GameActionException {
        Direction currDir = rc.getDirection();
        if (rc.canMove(d)) {
            if (rc.canTurn()) {
                if (currDir == d) {
                    Direction turnDir = (turnRight) ? d.rotateRight() : d.rotateLeft();
                    rc.move(d);
                    rc.turn(turnDir);
                    turnRight = !turnRight;
                } else {
                    rc.turn(d);
                    rc.move(d);
                }
            } else {
                rc.move(d);
            }
        }
    }

    public void simpleMove(Direction d) throws GameActionException {
        if (rc.canTurn() && rc.getDirection() != d) {
            rc.turn(d);
        }
        if (rc.canMove(d)) rc.move(d);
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
        MapInfo targetInfo = mapData.getMapInfo(target);
        if (targetInfo == null || targetInfo.isWall()) {
            return false;
        }
        MapLocation checkLoc = loc;
        while(!checkLoc.equals(target)){
            MapInfo info = mapData.getMapInfo(checkLoc);
            if(!rc.onTheMap(checkLoc) || (info == null || info.isWall())){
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
            else score -= 2;
        }
        if (rc.canSenseLocation(loc)) {
            RobotInfo robot = rc.senseRobotAtLocation(loc);
            if (Creature.cats.length > 0) {
                score += loc.distanceSquaredTo(Creature.cats[0].getLocation()) * 2;
            }
            if (robot != null && robot.type == UnitType.RAT_KING && robot.getTeam() == rc.getTeam()) score -= 3;
        }
        return score;
    }

    public boolean badTile(MapLocation loc, int condition) throws GameActionException {
        if (condition == 1) {
            if (Global.readRatKingLoc(0).isWithinDistanceSquared(loc, 24)) return false;
            if (Creature.enemies.length > Creature.allies.length) return true;
            if (Creature.allies.length > 2) return false;
            if (Creature.cats.length > 0) return false;
        }
        return false;
    }

    private enum Wall {
        LEFT,
        RIGHT,
        TOP,
        BOTTOM
    }
    private boolean isTracingWall = false;
    Wall wall = null;
    private boolean left = false;
    private MapLocation closestLocation = null;
    public void indirectBugNav(MapData mapData, MapLocation location) throws GameActionException {
        if (rc.getLocation().equals(location))
            isTracingWall = false;
        if (rc.getLocation() == closestLocation)
            isTracingWall = false;
        if (closestLocation == null || closestLocation.distanceSquaredTo(location) > rc.getLocation().distanceSquaredTo(location)) {
            closestLocation = rc.getLocation();
        }
        int x = Math.min(location.x, mapData.mapWidth - 1 - location.x);
        int y = Math.min(location.y, mapData.mapHeight - 1 - location.y);
        int leastDist = Math.min(x, y);
        if (rc.getTurningCooldownTurns() != 0 || rc.getMovementCooldownTurns() != 0) {
            return;
        }
        if (rc.getLocation().x == 0 || rc.getLocation().x == rc.getMapWidth() - 1) {
            isTracingWall = true;
        }
        if (rc.getLocation().y == 0 || rc.getLocation().y == rc.getMapHeight() - 1) {
            isTracingWall = true;
        }
        if (!isTracingWall) {
            // closest wall
            MapLocation wallLocation = null;
            boolean bottomWall = false;
            boolean leftWall = false; 
            // if closer to bottom wall
            int xDist = Math.abs(mapData.mapWidth - rc.getLocation().x);
            int yDist = Math.abs(mapData.mapHeight - rc.getLocation().y);
            // find closest wall
            if (Math.abs(mapData.mapHeight - 1 - rc.getLocation().y) > Math.abs(0 - rc.getLocation().y)) { 
                bottomWall = true;
                yDist = Math.abs(0 - rc.getLocation().y);
            }
            if (Math.abs(mapData.mapWidth - 1 - rc.getLocation().x) > Math.abs(0 - rc.getLocation().x)) { 
                leftWall = true;
                xDist = Math.abs(0 - rc.getLocation().x);
            } 

            if (xDist <= yDist) {
                if (leftWall) {
                    wallLocation = new MapLocation(0, rc.getLocation().y);
                    wall = Wall.LEFT;
                } else {
                    wallLocation = new MapLocation(mapData.mapWidth - 1, rc.getLocation().y);
                    wall = Wall.RIGHT;
                }
            }
            else {
                if (bottomWall) {
                    wallLocation = new MapLocation(rc.getLocation().x, 0);
                    wall = Wall.BOTTOM;
                } else {
                    wallLocation = new MapLocation(rc.getLocation().x, mapData.mapHeight - 1);
                    wall = Wall.TOP;
                }
            }
            // if final location is closer than wall, just go to the location
            if (rc.getLocation().distanceSquaredTo(wallLocation) < rc.getLocation().distanceSquaredTo(location))
                bugNav(mapData, wallLocation);
            else
                bugNav(mapData, location);
        } 
        else if (rc.getLocation().distanceSquaredTo(location) <= Math.pow(leastDist + 4, 2)){
            bugNav(mapData, location);
        }
        else {
            switch (wall) {
                case Wall.LEFT -> {
                    if (location.y/(double)mapData.mapHeight > 0.5) {
                        left = false;
                    }
                    else
                        left = true;
                }
                case Wall.RIGHT -> {
                    if (location.y/(double)mapData.mapHeight <= 0.5) {
                        left = true;
                    }
                    else
                        left = false;
                }
                case Wall.TOP -> {
                    if (location.x/(double)mapData.mapWidth > 0.5) {
                        left = false;
                    }
                    else
                        left = true;
                }
                case Wall.BOTTOM -> {
                    if (location.x/(double)mapData.mapWidth <= 0.5) {
                        left = true;
                    }
                    else
                        left = false;
                }
            }
            if (left) {
                if (!rc.canMove(rc.getDirection())) {
                    while(!rc.canMove(rc.getDirection())) {
                        if (rc.canTurn())
                            rc.turn(rc.getDirection().rotateLeft());
                    }
                    rc.moveForward();
                }
                if (rc.canMove(rc.getDirection().rotateRight())) {
                    if (rc.canTurn()) {
                        rc.turn(rc.getDirection().rotateRight());
                        rc.moveForward();
                    }
                }
                else if (rc.canMove(rc.getDirection())) {
                    rc.moveForward();
                } 
            }
            else {
                if (!rc.canMove(rc.getDirection())) {
                    while(!rc.canMove(rc.getDirection())) {
                        if (rc.canTurn())
                            rc.turn(rc.getDirection().rotateRight());
                    }
                    rc.moveForward();
                }
                if (rc.canMove(rc.getDirection().rotateLeft())) {
                    if (rc.canTurn()) {
                        rc.turn(rc.getDirection().rotateLeft());
                        rc.moveForward();
                    }
                }
                else if (rc.canMove(rc.getDirection())) {
                    rc.moveForward();
                } 
            }
        }
    }
}
