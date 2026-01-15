package sprint2.Utils;

public class Calc {
    public static int determineNumBabyRats(int ratSpawnCost) {
        // cost = 10 + 10(rats / 4)
        // 4 * (cost - 10) / 10 = rats
        ratSpawnCost -= 10;
        int cheeseAdditional = ratSpawnCost / 10;
        int numRats = cheeseAdditional * 4;
        return numRats + 2;
    }
}
