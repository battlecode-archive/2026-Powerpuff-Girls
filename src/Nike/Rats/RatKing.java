package sprint2.Rats;
import sprint2.Rat;
import sprint2.Actions.MergeKing;
import sprint2.DEBUG.debug;
import sprint2.DataStructures.Gain;
import battlecode.common.*;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Micro;
import sprint2.Helpers.Vision;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.RatKing.CheeseMove;
import sprint2.RatKing.Dirt;
import sprint2.RatKing.KingManager;
import sprint2.Utils.Calc;
import sprint2.Utils.RNG;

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

    public static int lastSeenEnemyRound = -100;
    public static int prevCheeseAmountExcludingRatCost = 2500;
    Message[] messages;

    public static int ratKingIdx;
    public static int turnsSinceLastCat = 100;
    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        if (rc.getRoundNum() == 1) {
            Global.init();            
            Global.writeToSpawn(rc.getLocation().x, rc.getLocation().y);
        }
        else {
            Global.initSelfGlobal();
        }

        Gain.init((int) ((Rat.H + Rat.W) / 4));
        
        MAX_COST_CAP = (LOW_MAX_COST_CAP) + (HIGH_MAX_COST_CAP - LOW_MAX_COST_CAP) * ((rc.getMapHeight() - 30) / 30);
        //ratKingIdx = Global.addRatKing(rc.getLocation().x, rc.getLocation().y);
        this.state = RatState.SPAWN;
        ratKingIdx = KingManager.spawnAndTakeGlobalIndex();
        System.out.println("RatKing idx: " + ratKingIdx);
        System.out.println("living kings: " + Global.getLivingKings());
    }

    public void start() throws GameActionException {
        super.start();
        Global.editRatKingLoc(ratKingIdx, rc.getLocation());
    }

    boolean callOnce = false;
    public void turn() throws GameActionException {
        
        // pulse the heart and kill dead rat kings from global array
        KingManager.manageHearts(ratKingIdx);

        Global.writeAlarm(0);
        Global.writeGatherCheeseScore(KingManager.calculateGatherCheeseScore());
        Gain.add(rc.getAllCheese() - prevCheeseAmountExcludingRatCost);

        KingManager.emergencyAction();
        
        Global.update();
        // if (rc.getRoundNum() == 1100 && rc.getGlobalCheese() > Constants.WEALTHY_CHEESE_THRESHOLD) {    
        //     KingManager.spawnKing(Global.readCheeseMineLocations()[0]);
        // }
        if (rc.getRoundNum() == 1920 && rc.getGlobalCheese() > Constants.WEALTHY_CHEESE_THRESHOLD) {
            KingManager.spawnKing(Global.readCheeseMineLocations()[0]);
        }
        
        //debug.printGlobalArray();

        if (VisionManager.cats.length > 0)
            turnsSinceLastCat = 0;
        else
            turnsSinceLastCat++;

        if (VisionManager.cats.length > 0 || turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT) {
            KingManager.fleeCat();
            if (VisionManager.closestCat != null)
                Dirt.blockEnemyWithDirt(VisionManager.closestCat.getLocation());
            // VisionManager.update();
        }

        if (spawnCondition()) {
            KingManager.spawn();
        }

        CheeseMove.run();

        if (VisionManager.closestCheese != null && rc.canPickUpCheese(VisionManager.closestCheese.getMapLocation()))
            rc.pickUpCheese(VisionManager.closestCheese.getMapLocation());

        prevCheeseAmountExcludingRatCost = rc.getAllCheese();
        Dirt.removeSurroundingDirt();
    }

    public void end() throws GameActionException {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
        int amountToRead = Math.min(messages.length, 3);
        for (int i = 0; i < amountToRead; i++) {
            Comms.ratKingParse(messages[i].getBytes());
        }
    }

    private static boolean spawnCondition() throws GameActionException {
        int ratCount = Calc.determineNumBabyRats(rc.getCurrentRatCost());
        int allCheese = rc.getAllCheese();
        
        if (rc.getRoundNum() <= 100) {
            return (ratCount < 18);
        } 

        if (allCheese < Constants.DANGER_CHEESE_THRESHOLD) 
            return (ratCount < Constants.DANGER_BABY_RAT_LIMIT);
        if (allCheese < Constants.MIN_CHEESE_THRESHOLD) {
            return (ratCount < Constants.MIN_BABY_RAT_LIMIT);
        }
        
        if (allCheese < Constants.MAX_CHEESE_THRESHOLD) {
            if (Gain.getAverage() <= Constants.NEUTRAL_CHEESE_GAIN_THERSHOLD) {
                if (ratCount <= Constants.MAX_BABY_RAT_LIMIT) return true;
                return rc.getRoundNum() % spawnInterval() == 0;
            }
        } else if (allCheese < Constants.WEALTHY_CHEESE_THRESHOLD) {
            if (Gain.getAverage() <= Constants.GOOD_CHEESE_GAIN_THRESHOLD) {
                if (ratCount <= Constants.WEALTHY_BABY_RAT_LIMIT) return true;
                return rc.getRoundNum() % spawnInterval() == 0;
            }
        } else {
            if (rc.getAllCheese() - rc.getCurrentRatCost() > Constants.WEALTHY_CHEESE_THRESHOLD) {
                return true;
            }
        }
        return false;
    }

    private static int spawnInterval() {
        return (Rat.H + Rat.W) / 12;
    }
}