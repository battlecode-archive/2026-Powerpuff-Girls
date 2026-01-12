package sprint2.Helpers;
import sprint2.Rat;

import battlecode.common.*;

public class Units {
    public static RobotInfo closestEnemy() throws GameActionException {
        return closestRobot(Rat.enemies);
    }

    public static RobotInfo closestAlly() throws GameActionException {
        return closestRobot(Rat.enemies);
    }

    // Enemy rat king robot info if seen, otherwise null
    public static RobotInfo enemyRatKingInfo() throws GameActionException {
        for (RobotInfo enemy : Rat.enemies) {
            if (enemy.getType() == UnitType.RAT_KING)
                return enemy;
        }
        return null;
    }

    public static RobotInfo closestRobot(RobotInfo[] robotInfos) throws GameActionException {
        RobotInfo closestRobot = null;
        for (RobotInfo robotInfo : robotInfos) {
            if (closestRobot == null)
                closestRobot = robotInfo;
            else if (Rat.distTo(robotInfo.getLocation()) < Rat.distTo(closestRobot.getLocation())) 
                closestRobot = robotInfo;
        }
        return closestRobot;
    }
}
