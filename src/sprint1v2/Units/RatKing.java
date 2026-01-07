package sprint1v2.Units;
import sprint1v2.Creature;
import battlecode.common.*;

public class RatKing extends Creature {
    boolean oneRat = false;
    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void turn() throws GameActionException {
        switch (state) {
            case RatState.CHEESE_GATHER -> {
                spawn();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }
    private void spawn() {
        
    }
        
}