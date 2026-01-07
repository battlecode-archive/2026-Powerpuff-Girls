package sprint1.Units;
import sprint1.Creature;
import sprint1.Units.SubBehaviours.Spawner;
import battlecode.common.*;

public class RatKing extends Creature {
    boolean oneRat = false;
    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void initializeBehaviour() {
        // logic for deciding behaviour here
        subBehaviour = new Spawner(rc);
    }
}