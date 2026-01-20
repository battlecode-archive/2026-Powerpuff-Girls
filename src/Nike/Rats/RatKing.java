package Nike.Rats;
import Nike.Rat;
import Nike.DataStructures.Gain;
import battlecode.common.*;
import Nike.Helpers.Comms;
import Nike.Helpers.Constants;
import Nike.Managers.Global;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import Nike.RatKing.CheeseMove;
import Nike.RatKing.Escape;
import Nike.RatKing.KingManager;
import Nike.RatKing.Spawn;

public class RatKing extends Rat {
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
        
        // ratKingIdx = Global.addRatKing(rc.getLocation().x, rc.getLocation().y);
        this.state = RatState.SPAWN;
        ratKingIdx = KingManager.spawnAndTakeGlobalIndex();
        System.out.println("RatKing idx: " + ratKingIdx);
        System.out.println("living kings: " + Global.getLivingKings());
    }

    public void start() throws GameActionException {
        super.start();
        VisionManager.update();
        MapData.update(VisionManager.mapInfos);
        Global.editRatKingLoc(ratKingIdx, rc.getLocation());
    }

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

        if (VisionManager.cats.length > 0)
            turnsSinceLastCat = 0;
        else
            turnsSinceLastCat++;

        if (VisionManager.cats.length > 0 || turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT) {
            Escape.fleeCat();
            if (VisionManager.closestCat != null)
                Escape.blockEnemyWithDirt(VisionManager.closestCat.getLocation());
        }

        if (Spawn.check()) {
            Spawn.defaultSpawn();
        }

        CheeseMove.run();

        if (VisionManager.closestCheese != null && rc.canPickUpCheese(VisionManager.closestCheese.getMapLocation()))
            rc.pickUpCheese(VisionManager.closestCheese.getMapLocation());

        prevCheeseAmountExcludingRatCost = rc.getAllCheese();
        Escape.removeSurroundingDirt();
    }

    public void end() throws GameActionException {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
        int amountToRead = Math.min(messages.length, 3);
        for (int i = 0; i < amountToRead; i++) {
            Comms.ratKingParse(messages[i].getBytes());
        }
    }
}