package sprint1v2.Units;
import sprint1v2.Creature;
import battlecode.common.*;

public class BabyRat extends Creature {
    public BabyRat(RobotController robot) throws GameActionException {
        super(robot);
        state = RatState.CHEESE_GATHER;
    }

    @Override
    public void turn() throws GameActionException {
        switch (state) {
            case RatState.CHEESE_GATHER -> {
                CheeseGather();
            }
            case RatState.CREATE_RAT_KING -> {
                createRatKing();
            }
            default -> throw new IllegalArgumentException("Unexpected value: " + state);
        }
    }
    private void CheeseGather() {

    }
    private void createRatKing() {

    }
}