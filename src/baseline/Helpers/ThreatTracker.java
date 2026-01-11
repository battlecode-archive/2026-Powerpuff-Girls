package baseline.Helpers;

import battlecode.common.*;

public class ThreatTracker {
    RobotController rc;

    public int lastCatSeenRound = -1;
    public int lastEnemySeenRound = -1;
    public int catCount = 0;
    public int visibleEnemyCount = 0;
    public double estimatedEnemyCount = 0;

    private static final double DECAY_RATE = 0.8;


    public ThreatTracker(RobotController rc) {
        this.rc = rc;
    }

    public void update(RobotInfo[] enemies, RobotInfo[] cats) {
        this.visibleEnemyCount = enemies.length;
        this.catCount = cats.length;
        int currentRound = rc.getRoundNum();

        if (catCount > 0) {
            lastCatSeenRound = currentRound;
        }
        if (visibleEnemyCount > 0) {
            lastEnemySeenRound = currentRound;
        }
        
        double decayedMemory = estimatedEnemyCount * DECAY_RATE;
        estimatedEnemyCount = Math.max(decayedMemory, visibleEnemyCount);

        if (estimatedEnemyCount < 0.5) {
            estimatedEnemyCount = 0;
        }
    }

    public int getEstimatedEnemyCount() {
        return (int) Math.ceil(estimatedEnemyCount);
    }
}
