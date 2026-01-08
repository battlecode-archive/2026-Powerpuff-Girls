package baseline.Units;
import baseline.Creature;
import baseline.Helpers.*;

import java.util.LinkedList;

import battlecode.common.*;


public class BabyRat extends Creature {
    int CHEESE_LIMIT = 20;

    Direction d;
    LinkedList<MapLocation> recentLocations;
    
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
        recentLocations = new LinkedList<>();
    }

    @Override
    public void turn() throws GameActionException {
        senseNearby();

        prevState = state;
        state = determineState();

        switch (state) {
            case RatState.EXPLORE -> {
                exploreState();
            }
            case RatState.RETREAT -> {
                retreatState();
            }
            case RatState.PICK -> {
                pickState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }

    private RatState determineState() {
        if (rc.getRawCheese() >= CHEESE_LIMIT) return RatState.RETREAT;

        if (pickLocInfo != null) return RatState.PICK;
        boolean foundCheese = false;
        for (MapInfo mapInfo: mapInfos) {
            if (mapInfo.getCheeseAmount() > 0) {
                if (
                    pickLocInfo == null || 
                    pickLocInfo.getCheeseAmount() < mapInfo.getCheeseAmount() ||
                    (
                        pickLocInfo.getCheeseAmount() == mapInfo.getCheeseAmount() &&
                        pickLocInfo.getMapLocation().distanceSquaredTo(rc.getLocation()) < mapInfo.getMapLocation().distanceSquaredTo(rc.getLocation())
                    )
                ) {
                    pickLocInfo = mapInfo;
                    foundCheese = true;
                }
            }
        }
        if (foundCheese) return RatState.PICK;

        return RatState.EXPLORE;
    }

    private void exploreState() {
        MapLocation tg = explore.getExploreTarget();
        Direction d = rc.getLocation().directionTo(tg);
        BugNav.RandomExplore(rc, d);
    }

    MapInfo pickLocInfo = null;
    private void pickState() throws GameActionException {
        MapLocation pickLoc = pickLocInfo.getMapLocation();
        BugNav.SimpleMove(rc, rc.getLocation().directionTo(pickLoc));

        if (rc.canPickUpCheese(pickLoc)) {
            rc.pickUpCheese(pickLoc);
            pickLocInfo = null;
        }
    }

    private void retreatState() throws GameActionException {
        for (RobotInfo ally: allies) {
            if (ally.type == UnitType.RAT_KING) {
                MapLocation kingLoc = ally.getLocation();
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                } else {
                    BugNav.SimpleMove(rc, rc.getLocation().directionTo(kingLoc));
                }
            }
        }

        BugNav.BugNav1(rc, spawnLocation);
    }
}
