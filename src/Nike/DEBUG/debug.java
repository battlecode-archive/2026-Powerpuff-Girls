package Nike.Debug;

import java.util.Arrays;

import battlecode.common.*;
import Nike.Managers.Global;
import Nike.Rat;

public class Debug {
    public static void printGlobalArray() throws GameActionException {
        System.out.print("GLOBAL ARRAY: ");
        for (int i = 0; i < Global.globalArray.length; i ++) {
            System.out.print(i + ": [" + Rat.rc.readSharedArray(i) + "] ");
        }
        System.out.println("");
    }
}
