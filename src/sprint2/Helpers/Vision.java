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
    public static RobotInfo getClosestType(MapLocation location, RobotInfo[] robots, UnitType type) throws GameActionException {
        RobotInfo closestRobot = null;
        for (RobotInfo robot : robots) {
            if ((closestRobot == null || 
                location.distanceSquaredTo(robot.getLocation()) < location.distanceSquaredTo(closestRobot.getLocation())) && 
                robot.getType() == type)
            closestRobot = robot;
        }
        return closestRobot;
    }
    public static boolean checkRobotInfoOnMapInfo(MapInfo[] mapInfo, MapLocation robotLastSeen, RobotInfo RobotInVision) {
        for (MapInfo info : mapInfo) {
            if (info.getMapLocation().equals(robotLastSeen) && RobotInVision == null)
                return false;
        }
        return true;
    }
    public static boolean locationOccupiedByRobot(MapLocation loc, RobotInfo[] robotInfo)  throws GameActionException{
        for (RobotInfo robot : robotInfo) {
            if (robot.getLocation().equals(loc))
                return true;
        }
        return false;
    }
    public static MapLocation updateTargetRobotInfo(MapLocation self, MapLocation[] robots) throws GameActionException {
        MapLocation bestLoc = null;
        int bestScore = Integer.MIN_VALUE;

        // iterate through ally/enemy pairs
        for (int i = 0; i < robots.length; i += 2) {
            MapLocation ally = robots[i];
            MapLocation enemy = robots[i + 1];

            // skip invalid/uninitialized enemies
            if (enemy.x == 1023 && enemy.y == 1023)
                continue;

            // compute score: closer to ally = higher score
            // you can also factor your own distance if you want
            int score = -self.distanceSquaredTo(enemy) - ally.distanceSquaredTo(enemy);

            // deterministic tie-breaker: lower x, then lower y
            if (bestLoc == null || score > bestScore ||
            (score == bestScore && (enemy.x < bestLoc.x || (enemy.x == bestLoc.x && enemy.y < bestLoc.y)))) {
                bestScore = score;
                bestLoc = enemy;
            }
        }

        return bestLoc;
    }
}

