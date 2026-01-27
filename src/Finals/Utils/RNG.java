package Finals.Utils;

import java.util.Random;

import Finals.Rat;

public class RNG {
    public static Random rng;
    public static void init() {
        rng = new Random(Rat.rc.getID());
    }
}
