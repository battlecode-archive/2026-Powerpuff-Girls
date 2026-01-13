package sprint2.Rats;

import sprint2.Rat;
import sprint2.Managers.ActionManager;
import sprint2.Managers.MovementManager;
import sprint2.Managers.VisionManager;
import battlecode.common.*;

public class BabyRat extends Rat {
    public BabyRat(RobotController rc) throws GameActionException {
        super(rc);
    }

    public void start() throws GameActionException {
        super.start();
    }

    public void turn() throws GameActionException {
        /*
        PLAN WITH BABY RATS: DEVELOP DIFFERENT BEHAVIORS DEPENDING ON AMOUNT OF CHEESE
        // should call start() again after moving, because need to update vision after moving positions
        */
        VisionManager.update();
        boolean succMove = MovementManager.move();
        if (succMove)
            start();
        VisionManager.update();
        ActionManager.doCombatAction();
        if (!succMove) {
            VisionManager.update();
            MovementManager.move();
        }
    }

    public void end() throws GameActionException {

    }
}
