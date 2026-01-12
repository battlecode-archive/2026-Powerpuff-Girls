package sprint2.Helpers;
import battlecode.common.*;
import sprint2.Rat;

public class Vision {
    public static RobotInfo getClosestRobot(MapLocation location, RobotInfo[] robots) throws GameActionException {
        RobotInfo cRobot = null;
        for (RobotInfo robot : robots) {
            if (cRobot == null || location.distanceSquaredTo(cRobot.getLocation()) > location.distanceSquaredTo(robot.getLocation()))
                cRobot = robot;
        }
        return cRobot;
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
}

