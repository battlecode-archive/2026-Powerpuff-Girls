package sprint2.Rats;
import sprint2.Rat;
import battlecode.common.*;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Vision;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.RatKing.KingManager;
import sprint2.Utils.Calc;

public class RatKing extends Rat {
    // ADJUSTABLE VARIABLES
    // prevents king from starving
    static final int SAFETY_BUFFER_ROUNDS = 70;
    // prevents overspending on new rats
    // 110 is about 40 rats
    int MAX_COST_CAP;
    static final int LOW_MAX_COST_CAP = 35;
    static final int HIGH_MAX_COST_CAP = 62;
    // Constants from spec
    static final int KING_UPKEEP = 2;

    static final int SHARED_ARRAY_SLOTS = 64;

    public static final int LOW_CHEESE_THRESHOLD = 400;
    public static final int HIGH_CHEESE_THRESHOLD = 1800;

    Message[] messages;

    int ratKingIdx;
    public static int turnsSinceLastCat = 100;
    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        if (rc.getRoundNum() == 1) {
            Global.init();
            Global.writeToSpawn(rc.getLocation().x, rc.getLocation().y);
        }
        
        MAX_COST_CAP = (LOW_MAX_COST_CAP) + (HIGH_MAX_COST_CAP - LOW_MAX_COST_CAP) * ((rc.getMapHeight() - 30) / 30);
        ratKingIdx = Global.addRatKing(rc.getLocation().x, rc.getLocation().y);
        this.state = RatState.SPAWN;
        KingManager.init(robot);
        //System.out.println(rc.readSharedArray(0));
    }

    public void start() throws GameActionException {
        super.start();
        Global.editRatKingLoc(ratKingIdx, rc.getLocation());
        if (ratKingIdx == 0)
            Global.writeDefenderCount(VisionManager.allies.length);
    }

    public void turn() throws GameActionException {
        // System.out.println(Global.readSymmetry());
        Global.writeAlarm(0);

        if (VisionManager.cats.length > 0)
            turnsSinceLastCat = 0;
        else
            turnsSinceLastCat++;

        if (VisionManager.cats.length > 0 || turnsSinceLastCat < 5) {
            KingManager.fleeCat();
            if (VisionManager.closestCat != null)
                KingManager.blockEnemyWithDirt(VisionManager.closestCat.getLocation());
            VisionManager.update();
        }

        KingManager.emergencyAction();

        if (Calc.determineNumBabyRats(rc.getCurrentRatCost()) < KingManager.getMaintainCount())
            KingManager.spawn();

        if (KingManager.moveToCheeseRatCondition())
            KingManager.moveToCheeseRat();
        if (VisionManager.closestCheese != null && rc.canPickUpCheese(VisionManager.closestCheese.getMapLocation()))
            rc.pickUpCheese(VisionManager.closestCheese.getMapLocation());

        KingManager.removeSurroundingDirt();
    }

    public void end() throws GameActionException {
        communicate();
        for (Message message: messages) Comms.ratKingParse(message.getBytes());
        // KingManager.fillRemainingCheeseMines();
    }

    private void communicate() {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
    }
}