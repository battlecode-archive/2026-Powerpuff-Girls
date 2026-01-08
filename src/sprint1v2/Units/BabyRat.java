package sprint1v2.Units;
import sprint1v2.Creature;
import sprint1v2.Navigation.*;
import battlecode.common.*;

public class BabyRat extends Creature {
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.EXPLORE;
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
    private void exploreState() {
        BugNav.BugNavExplore(rc, Direction.NORTH);
    }
    private void gatherState() {}
    private void summonState() {}
    private void harassState() {
        BugNav.BugNav1(rc, new MapLocation(0, 0));
    }
}
