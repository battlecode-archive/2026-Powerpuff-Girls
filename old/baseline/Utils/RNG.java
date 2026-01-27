package baseline.Utils;

import java.util.Random;

public class RNG {
    public static Random rng;
    public static void init(int RobotID) {
        rng = new Random(RobotID);
    }
}
