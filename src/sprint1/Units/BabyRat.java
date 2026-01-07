package sprint1.Units;
import sprint1.Creature;

import battlecode.common.*;
import sprint1.Units.SubBehaviours.CheeseGatherer;

public class BabyRat extends Creature {
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void initializeBehaviour() {
        // logic for deciding behaviour here
        subBehaviour = new CheeseGatherer(rc);
    }
}