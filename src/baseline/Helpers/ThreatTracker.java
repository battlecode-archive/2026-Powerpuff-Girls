package baseline.Helpers;

import battlecode.common.*;

public class ThreatTracker {
    RobotController rc;

    public int lastCatSeenRound = -1;
    public int lastEnemySeenRound = -1;
    public int enemyCount = 0;
    public int catCount = 0;

    public ThreatTracker(RobotController rc) {
        this.rc = rc;
    }

    public void update(RobotInfo[] enemies, RobotInfo[] cats) {
        this.enemyCount = enemies.length;
        this.catCount = cats.length;
        int currentRound = rc.getRoundNum();

        if (catCount > 0) {
            lastCatSeenRound = currentRound;
        }
        if (enemyCount > 0) {
            lastEnemySeenRound = currentRound;
        }
    }
}
