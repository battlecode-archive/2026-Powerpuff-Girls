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
        Gain.init((int) ((Rat.H + Rat.W) / 8));

        KingManager.init(robot);
        ratKingIdx = KingManager.spawnAndTakeGlobalIndex();
        Global.editRatKingLoc(ratKingIdx, rc.getLocation());
        MapData.init();
        VisionManager.init(rc);

        // ratKingIdx = Global.addRatKing(rc.getLocation().x, rc.getLocation().y);
        this.state = RatState.SPAWN;
        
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
        System.out.println("1");
        KingManager.emergencyAction();
        if (Global.getLivingKings() > 2 && ratKingIdx == 0) {
            System.out.print("DISINTEGRATE");
            Rat.rc.disintegrate();
        }
        KingManager.runKingSpawn();
        System.out.println("2");
        printGlobalArray();
        if (VisionManager.cats.length > 0)
            turnsSinceLastCat = 0;
        else
            turnsSinceLastCat++;

        if (VisionManager.cats.length > 0 || turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT) {
            Escape.fleeCat();
            if (VisionManager.closestCat != null && Global.getFirstRatKingIdx() == RatKing.ratKingIdx)
                Escape.blockEnemyWithDirt(VisionManager.closestCat.getLocation());
        }
        System.out.println("3");
        if (Spawn.check() && Rat.rc.getRoundNum() < 200) {
            Spawn.defaultSpawn();
        }

        CheeseMove.run();

        if (VisionManager.closestCheese != null && rc.canPickUpCheese(VisionManager.closestCheese.getMapLocation()))
            rc.pickUpCheese(VisionManager.closestCheese.getMapLocation());

        prevCheeseAmountExcludingRatCost = rc.getAllCheese();
        Escape.removeSurroundingDirt();
        System.out.println("4");
        // Debug.printMapLocArray(Global.readKingLocations());
    }

    public void end() throws GameActionException {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
        int amountToRead = Math.min(messages.length, 3);
        for (int i = 0; i < amountToRead; i++) {
            Comms.ratKingParse(messages[i].getBytes());
        }
    }
    public static void printGlobalArray() throws GameActionException {
        String x = "GLOBAL ARRAY: ";
        for (int i = 0; i < 10; i ++) {
            x += i + ": (" + Rat.rc.readSharedArray(i) + ") ";
        }
        System.out.println(" FLAG: " + Global.readBuildKingFlag());
        System.out.println(x);
    }

}