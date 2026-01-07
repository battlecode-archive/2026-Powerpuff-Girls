package sprint1.Units;
import sprint1.Creature;
import sprint1.Units.States.CheeseGatherer;
import battlecode.common.*;

public class BabyRat extends Creature {
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void initializeState() {
        // logic for deciding behaviour here
        state = new CheeseGatherer(rc);
    }
}