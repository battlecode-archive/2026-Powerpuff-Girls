package sprint2.Utils;

import java.util.Random;

import sprint2.Rat;

public class RNG {
    public static Random rng;
    public static void init() {
        rng = new Random(Rat.rc.getID());
    }
}
