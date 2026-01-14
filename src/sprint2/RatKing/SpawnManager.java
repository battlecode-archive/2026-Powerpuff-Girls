// package sprint2.RatKing;

// import battlecode.common.Direction;
// import battlecode.common.GameActionException;
// import battlecode.common.MapLocation;
// import battlecode.common.RobotInfo;
// import sprint2.Managers.Global;
// import sprint2.Managers.VisionManager;

// public class SpawnManager {

//     public static void spawnBabyRats(int ratSpawnCost) {

//     }

//     public static int determineNumBabyRats(int ratSpawnCost) {
//         ratSpawnCost -= 10;
//         int cheeseAdditional = ratSpawnCost / 10;
//         int numRats = cheeseAdditional * 4;
//         return numRats;
//     }
//     private void spawnRatInDefense(Direction d) throws GameActionException {
//         if (rc.getRoundNum() - lastSpawnedBait > 0) {
//             // rc.turn(rc.getLocation().directionTo(catLoc));
//             // System.out.println(rc.getLocation().add(d).add(d));
//             if (rc.canBuildRat(rc.getLocation().add(d).add(d.rotateLeft()))) {
//                 rc.buildRat(rc.getLocation().add(d).add(d.rotateLeft()));
//                 lastSpawnedBait = rc.getRoundNum();
//             }
//             else if (rc.canBuildRat(rc.getLocation().add(d).add(d))) {
//                 rc.buildRat(rc.getLocation().add(d).add(d));
//                 lastSpawnedBait = rc.getRoundNum();
//             }
//             else{
//                 Direction right = d.rotateRight();
//                 Direction left = d.rotateLeft();
//                 for (int i = 0; i < 4; i++) {
//                     MapLocation locRight = rc.getLocation().add(right).add(right);
//                     if (rc.canBuildRat(locRight)) {
//                         rc.buildRat(locRight);
//                         lastSpawnedBait = rc.getRoundNum();
//                         return;
//                     }
//                     MapLocation locLeft = rc.getLocation().add(left).add(left);
//                     if (rc.canBuildRat(locLeft)) {
//                         rc.buildRat(locLeft);
//                         lastSpawnedBait = rc.getRoundNum();
//                         return;
//                     }
//                     right = right.rotateRight();
//                     left = left.rotateLeft();
//                 }
//             }
//         }

//     }
//     private boolean canSummon() throws GameActionException {
//         int[] summonLocInts = Global.readSummonInts();
//         return (summonLocInts[0] == 1023 && summonLocInts[1] == 1023);
//     }

//     private void summonRatKing(int x, int y) throws GameActionException {
//         int summonAtRatCount = 30;
//         int ratCount = (rc.getCurrentRatCost() - 10) / 10 * 4;
//         if (ratCount >= summonAtRatCount) {
//             Global.writeToSummon(x, y);
//         }
//     }
    
//     private void runAwayFromCats() throws GameActionException {
//         RobotInfo closestCat = null;
//         int closestDist = Integer.MAX_VALUE;
//         for (RobotInfo cat : VisionManager.cats) {
//             int dist = rc.getLocation().distanceSquaredTo(cat.location);
//             if (dist < closestDist) {
//                 closestDist = dist;
//                 closestCat = cat;
//             }
//         }
//         // if (closestCat != null) {
//         //     nav.oppositeBugNav(mapData, closestCat.getLocation());
//         // }
//     }
//     private void manageSpawning() throws GameActionException {
//         int currentSpawnCost = rc.getCurrentRatCost();
//         int safetyReserves = SAFETY_BUFFER_ROUNDS * KING_UPKEEP;
//         int currentCheese = rc.getGlobalCheese();

//         // Decision Logic
//         boolean wealthyEnough = currentCheese > (currentSpawnCost + safetyReserves);
//         boolean armyNotTooBig = currentSpawnCost < MAX_COST_CAP;

//         if (rc.isActionReady() && ((wealthyEnough && armyNotTooBig) || rc.getAllCheese() > HIGH_CHEESE_THRESHOLD)) {
//             MapLocation myLoc = rc.getLocation();
//             MapLocation center = new MapLocation(rc.getMapWidth() / 2, rc.getMapHeight() / 2);
//             Direction toCenter = myLoc.directionTo(center);

//             // Define our two groups
//             Direction[] frontZone = {toCenter, toCenter.rotateLeft(), toCenter.rotateRight()};
//             Direction[] backZone = {toCenter.opposite(), toCenter.rotateLeft().rotateLeft(), 
//                                     toCenter.rotateRight().rotateRight(), toCenter.opposite().rotateLeft(), 
//                                     toCenter.opposite().rotateRight()};

//             Direction[] chosenGroup;

//             if (Math.random() < 0.7) {
//                 chosenGroup = frontZone;
//             } else {
//                 chosenGroup = backZone;
//             }

//             // 2. Try directions in the chosen group randomly
//             // We use a simple loop to find the first valid spot in our preferred group
//             int startIndex = (int)(Math.random() * chosenGroup.length);
//             for (int i = 0; i < chosenGroup.length; i++) {
//                 Direction dir = chosenGroup[(startIndex + i) % chosenGroup.length];
//                 MapLocation spawnLoc = myLoc.add(dir).add(dir); // Convert direction to location
                
//                 if (rc.canBuildRat(spawnLoc)) { // Battlecode check often uses Dir
//                     rc.buildRat(spawnLoc);
//                     break; // Exit once spawned
//                 }
//             }
//         }
//     }

    
// }
