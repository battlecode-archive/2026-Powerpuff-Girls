package sprint1.Units;
import sprint1.Creature;
import sprint1.Units.States.Spawner;
import battlecode.common.*;

public class RatKing extends Creature {
    boolean oneRat = false;
    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void initializeState() {
        // logic for deciding behaviour here
        state = new Spawner(rc);
    }
}