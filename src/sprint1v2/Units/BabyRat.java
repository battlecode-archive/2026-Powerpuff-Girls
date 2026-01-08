package sprint1v2.Units;
import sprint1v2.Creature;
import sprint1v2.Helpers.*;

import java.util.LinkedList;
import java.util.Random;

import battlecode.common.*;

public class BabyRat extends Creature {
    Direction d;
    Random rng;
    LinkedList<MapLocation> recentLocations;
    
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
        // USE FOR RANDOMNESS
        rng = new Random(rc.getID()* 123);
        // INITIALIZE RANDOM IN STATIC BUGNAV CLASS
        BugNav.initRNG(rc);
        recentLocations = new LinkedList<>();
    }

    @Override
    public void turn() throws GameActionException {
        switch (state) {
            case RatState.EXPLORE -> {
                exploreState();
            }
            case RatState.GATHER -> {
                gatherState();
            }
            case RatState.SUMMON -> {
                summonState();
            }
            case RatState.HARASSER -> {
                harassState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }
    // tracker for whether to switch to bug nav or not (in case rat is stuck)
    private static boolean bugNav = false;
    private void exploreState() {
        int x = rc.getMapWidth();
        int y = rc.getMapHeight();
        int sectorWidth = x/3;
        int sectorHeight = y/3;
        
        // hold the center of each sector of the map
        MapLocation[] sectors = new MapLocation[9];

        sectors[0] = new MapLocation(sectorWidth/2, 2*sectorHeight + sectorHeight/2); // top left
        sectors[1] = new MapLocation(sectorWidth + sectorWidth/2, 2*sectorHeight + sectorHeight/2); // top center
        sectors[2] = new MapLocation(2*sectorWidth + sectorWidth/2, 2*sectorHeight + sectorHeight/2); // top right
        sectors[3] = new MapLocation(sectorWidth/2, sectorHeight + sectorHeight/2); // middle left
        sectors[4] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle
        sectors[5] = new MapLocation(2*sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle right
        sectors[6] = new MapLocation(sectorWidth/2, sectorHeight/2); // bottom left
        sectors[7] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight/2); // bottom middle
        sectors[8] = new MapLocation(2*sectorWidth + sectorWidth/2, sectorHeight/2); // bottom right 

        // based on id, explores a sector of the map
        int idx = rc.getID() % 9;
        
        // spawn sector (we don't want to explore the area we spawned in)
        // NEEDS TO BE CHANGED
        if ((spawnLocation.x < sectors[idx].x + sectorWidth/2 && spawnLocation.x >= sectors[idx].x - sectorWidth/2) && 
                (spawnLocation.y < sectors[idx].y + sectorHeight/2 && spawnLocation.y >= sectors[idx].y - sectorHeight/2)) {
            int oldIdx = idx;
            while (idx == oldIdx) {
                idx = rng.nextInt(9);
            }      
        }

        Direction d = rc.getLocation().directionTo(sectors[idx]);
        BugNav.RandomExplore(rc, d);

        // USE BELOW CODE WHEN BUGNAV THAT DOESN'T TRACE ENTIRE WALL IS CREATED

        // recentLocations.add(rc.getLocation());
        // if (recentLocations.size() > 7) {
        //     recentLocations.removeFirst();
        // }
        // //if most recent square is within 3 distance of just computed square, use bugnav instead of randomexplore
        // if (recentLocations.size() >= 7) {
        //     if (recentLocations.getFirst().distanceSquaredTo(recentLocations.getLast()) < 9) {
        //         bugNav = true;
        //     }
        // }
        // if (!bugNav) {
        //     BugNav.RandomExplore(rc, d);
        // }
        // else {
        //     BugNav.BugNav1(rc, sectors[idx]);
        // }
    }
    private void gatherState() {}
    private void summonState() {}
    private void harassState() {
        BugNav.BugNav1(rc, new MapLocation(0, 0));
    }
}
