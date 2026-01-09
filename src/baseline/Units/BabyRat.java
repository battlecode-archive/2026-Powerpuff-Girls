package baseline.Units;
import baseline.Creature;
import baseline.Helpers.*;
import baseline.Utils.Encoder;


import java.util.LinkedList;

import battlecode.common.*;

public class BabyRat extends Creature {
    int CHEESE_LIMIT = 30;
    
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
    }

    @Override
    public void turn() throws GameActionException {
        senseNearby();

        prevState = state;
        state = determineState();

        switch (state) {
            case RatState.EXPLORE -> {
                rc.setIndicatorString("EXPLORE");
                exploreState();
            }
            case RatState.GATHER -> {
                rc.setIndicatorString("GATHER");
                gatherState();
            }
            case RatState.MESSAGE -> {
                rc.setIndicatorString("MESSAGE");
                messageState();
            }
            case RatState.DELIVER -> {
                rc.setIndicatorString("DELIVER");
                deliverState();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }

    private RatState determineState() {
        if (rc.getRawCheese() >= CHEESE_LIMIT) return RatState.DELIVER;

        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.getCheeseAmount() > 0) {
                cheeseInfo = mapInfo;
                return RatState.GATHER;
            }
            if (mapInfo.hasCheeseMine()) {
                messageInfo = mapInfo;
                return RatState.MESSAGE;
            }
        }
        return RatState.EXPLORE;
    }

    private void exploreState() throws GameActionException {
        MapLocation tg = explore.getExploreTarget();
        nav.exploreBugNav(mapData, tg);
    }

    MapInfo cheeseInfo = null;
    private void gatherState() throws GameActionException {
        if (cheeseInfo != null) {
            MapLocation cheeseLoc = cheeseInfo.getMapLocation();
            nav.bugNav(mapData, cheeseLoc);

            if (rc.canPickUpCheese(cheeseLoc)) {
                rc.pickUpCheese(cheeseLoc);
                cheeseInfo = null;
            }
        }
    }

    MapInfo messageInfo = null;
    private void messageState() throws GameActionException {
        if (message == -1) {
            int messageEncoded = Encoder.Encode(messageInfo.getMapLocation());
            message = messageEncoded;
            messageInfo = null;
        }
        else {
            for (RobotInfo ally : allies) {
                MapLocation kingLoc = ally.getLocation();
                if (ally.type == UnitType.RAT_KING) {
                    rc.squeak(message);
                    message = -1;
                } else {
                    nav.simpleMove(rc.getLocation().directionTo(kingLoc));
                }
            }
            nav.bugNav(mapData, spawnLocation);
        }
    }

    private void deliverState() throws GameActionException {
        for (RobotInfo ally : allies) {
            if (ally.type == UnitType.RAT_KING) {
                MapLocation kingLoc = ally.getLocation();
                if (rc.canTransferCheese(kingLoc, rc.getRawCheese())) {
                    rc.transferCheese(kingLoc, rc.getRawCheese());
                } else {
                    nav.simpleMove(rc.getLocation().directionTo(kingLoc));
                }
            }
        }
        nav.bugNav(mapData, spawnLocation);
    }
}
