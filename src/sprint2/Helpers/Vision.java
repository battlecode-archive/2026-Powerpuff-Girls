package sprint2.Helpers;
import battlecode.common.*;
import sprint2.Rat;

public class Vision {
    // 
    public static RobotInfo getClosestRobot(MapLocation location, RobotInfo[] robots) throws GameActionException {
        RobotInfo cRobot = null;
        for (RobotInfo robot : robots) {
            if (cRobot == null || location.distanceSquaredTo(cRobot.getLocation()) > location.distanceSquaredTo(robot.getLocation()))
                cRobot = robot;
        }
        return cRobot;
    }
    // return robots surrounding the square
    public static RobotInfo[] squareSurroundingRobots(MapLocation location, RobotInfo[] robots) {
        int numEnemiesNearSquare = 0;
        for (RobotInfo robot : robots) {
            if (robot.getLocation().isAdjacentTo(location))
                numEnemiesNearSquare ++;
        }
        RobotInfo[] nearbyEnemies = new RobotInfo[numEnemiesNearSquare];
        int i = 0;
        for (RobotInfo robot : robots) {
            if (robot.getLocation().isAdjacentTo(location)) {
                nearbyEnemies[i] = robot;
                i ++;
            }
        }
        return nearbyEnemies;
    }
    // return MapInfo surrounding this square
    public static MapInfo[] senseSurroundingMapInfos(MapLocation location, MapInfo[] vision) {
        int squares = 0;
        for (MapInfo square : vision) {
            if (square.getMapLocation().isAdjacentTo(location))
                squares ++;
        }
        MapInfo[] nearbySquares = new MapInfo[squares];
        int i = 0;
        for (MapInfo square : vision) {
            if (square.getMapLocation().isAdjacentTo(location)) {
                nearbySquares[i] = square;
                i ++;
            }
        }
        return nearbySquares;
    }
    // return MapInfo on this square
    public static MapInfo mapInfoOnSquare(MapLocation location, MapInfo[] vision) {
        for (MapInfo info : vision) {
            if (info.getMapLocation().equals(location))
                return info;
        }
        return null;
    }
    public static MapInfo[] senseNearbyCheeseMines(MapLocation location, MapInfo[] visionCone) throws GameActionException {
        int numCheeseMines = 0;
        for (MapInfo info : visionCone) {
            if (info.hasCheeseMine())
                numCheeseMines ++;
        }
        MapInfo[] cheeseMines = new MapInfo[numCheeseMines];
        int i = 0;
        for (MapInfo info : visionCone) {
            if (info.hasCheeseMine()) {
                cheeseMines[i] = info;
                i ++;
            }
        }
        return cheeseMines;
    }

    public static MapInfo[] senseNearbyCheese(MapLocation location, MapInfo[] visionCone) {
        int numCheese = 0;
        for (MapInfo info : visionCone) {
            if (info.getCheeseAmount() != 0)
                numCheese ++;
        }
        MapInfo[] cheese = new MapInfo[numCheese];
        int i = 0;
        for (MapInfo info : visionCone) {
            if (info.getCheeseAmount() != 0) {
                cheese[i] = info;
                i ++;
            }
        }
        return cheese;
    }
    
    public static MapInfo getClosestMapInfo(MapLocation location, MapInfo[] visionCone) {
        MapInfo closestInfo = null;
        for (MapInfo info : visionCone) {
            if (closestInfo == null || location.distanceSquaredTo(info.getMapLocation()) < location.distanceSquaredTo(closestInfo.getMapLocation()))
                closestInfo = info;
        }
        return closestInfo;
    }

    public static MapLocation getClosestRatKingLoc(RobotInfo[] robotInfos) throws GameActionException {
        for (RobotInfo robot: robotInfos) {
            if (robot.getType() == UnitType.RAT_KING) 
                return robot.getLocation();
        }
        return null;
    }
    //append squeaks with key on right to represent type of message
    public static Message[] filterSqueaks(Message[] allSqueaks, int filter) throws GameActionException {
        Message[] messages = null;
        int count = 0;
        for (int i = 0; i < allSqueaks.length; i ++) {
            if (allSqueaks[i].getBytes() % 10 == filter)
                count ++;
        }
        messages = new Message[count];
        int idx = 0;
        for (int i = 0; i < allSqueaks.length; i ++) {
            if (allSqueaks[i].getBytes() % 10 == filter) {
                messages[idx] = allSqueaks[i];
                idx ++;
            }
        }
        return messages;
    }
}

