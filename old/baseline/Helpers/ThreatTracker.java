package baseline.Helpers;

import battlecode.common.*;

public class ThreatTracker {
    RobotController rc;

    public final int roundInterval = 5;

    // within 5 rounds
    public int totalCatsAround = 0; 
    public int totalAlliesAround = 0;
    public int totalEnemiesAround = 0;

    public int averageCatsAround = 0;
    public int averageAlliesAround = 0;
    public int averageEnemiesAround = 0;

    public int dangerLevelCats = 0;
    public int dangerLevelEnemies = 0;
    public int safetyLevel = 0;

    public ThreatTracker(RobotController rc) {
        this.rc = rc;
    }

    public void updateThreat(RobotInfo[] enemies, RobotInfo[] cats, RobotInfo[] allies) {

        int enemyCount = enemies.length;
        int catCount = cats.length;
        int allyCount = allies.length;

        totalCatsAround += catCount;
        totalAlliesAround += allyCount;
        totalEnemiesAround += enemyCount;
        
        if (rc.getRoundNum() % roundInterval == 0) { // update every 5 rounds
            averageCatsAround = totalCatsAround * 100 / roundInterval;
            averageAlliesAround = totalAlliesAround * 100 / roundInterval;
            averageEnemiesAround = totalEnemiesAround * 100 / roundInterval;


            totalCatsAround = 0;
            totalAlliesAround = 0;
            totalEnemiesAround = 0;
        }

        dangerLevelCats = averageCatsAround;
        dangerLevelEnemies = averageEnemiesAround;
        safetyLevel = averageAlliesAround;
    }

    // 1 - 100 threat level 1 being safe 100 being dangerous
    public int getDangerLevelCats() {
        return dangerLevelCats;
    }

    public int getDangerLevelEnemies() {
        return dangerLevelEnemies;
    }

    public int getSafetyLevel() {
        return safetyLevel;
    }

    public String getDangerLevelCatsString() {
        return convertThreeDigitsToString(dangerLevelCats);
    }

    public String getDangerLevelEnemiesString() {
        return convertThreeDigitsToString(dangerLevelEnemies);
    }

    public String getSafetyLevelString() {
        return convertThreeDigitsToString(safetyLevel);
    }

    public boolean isSafe() {
        return false;
    }

    private String convertThreeDigitsToString(int num) {
        int h = num / 100;
        int t = (num / 10) % 10;
        int i = num % 10;
        return h + "." + t + i;
    }
}
