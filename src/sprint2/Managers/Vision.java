package sprint2.Managers;
import battlecode.common.*;
import sprint2.Rat;

public class Vision {
    public static MapLocation curLocation = null;

    public static RobotInfo[] enemies = null;
    public static RobotInfo[] allies = null;
    public static RobotInfo[] cats = null;
    public static RobotInfo[] ratKings = null;
    public static RobotInfo closestEnemy = null;
    public static RobotInfo closestAlly = null;
    public static RobotInfo closestCat = null;

    public static MapInfo[] visionCone = null;
    public static MapInfo[] cheeseMines = null;
    public static MapInfo[] cheese = null;


    public static void update() throws GameActionException {
        RobotController rc = Rat.rc;
        curLocation = rc.getLocation();

        allies = rc.senseNearbyRobots(-1, Rat.rc.getTeam());
        enemies = rc.senseNearbyRobots(-1, Rat.rc.getTeam().opponent());
        cats = rc.senseNearbyRobots(-1, Team.NEUTRAL);    
        visionCone = rc.senseNearbyMapInfos(); 
        
        updateClosestAlly();
        updateClosestEnemy();
        updateClosestCat();
    }

    public static void updateClosestEnemy() throws GameActionException {
        closestEnemy = null;
        for (RobotInfo enemy : enemies) {
            if (closestEnemy == null)
                closestEnemy = enemy;
            else if (curLocation.distanceSquaredTo(enemy.getLocation()) < curLocation.distanceSquaredTo(closestEnemy.getLocation())) 
                closestEnemy = enemy;
        }
    }
    public static void updateClosestAlly() throws GameActionException {
        closestAlly = null;
        for (RobotInfo ally : allies) {
            if (closestAlly == null)
                closestAlly = ally;
            else if (curLocation.distanceSquaredTo(ally.getLocation()) < curLocation.distanceSquaredTo(closestAlly.getLocation())) 
                closestAlly = ally;
        }
    }
    public static void updateClosestCat() throws GameActionException {
        closestCat = null;
        for (RobotInfo cat : cats) {
            if (closestCat == null) 
                closestCat = cat;
            else if (curLocation.distanceSquaredTo(cat.getLocation()) < curLocation.distanceSquaredTo(closestCat.getLocation()))
                closestCat = cat;
        }
    }
}

