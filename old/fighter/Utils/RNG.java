package fighter.Utils;

import java.util.Random;

import fighter.Rat;

public class RNG {
    public static Random rng;
    public static void init() {
        rng = new Random(Rat.rc.getID());
    }
}
