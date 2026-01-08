package baseline.DataStructs;

import battlecode.common.MapLocation;

public class BasicLocSet {
    private MapLocation[] locs;
    public int size;
    
    public BasicLocSet(int maxSize) {
        locs = new MapLocation[maxSize];
        size = 0;
    }
    
    public boolean add(MapLocation loc) {
        if (!contains(loc) && size < locs.length) {
            locs[size] = loc;
            size++;
            return true;
        }
        return false;
    }
    
    public void remove(MapLocation loc) {
        for (int i = 0; i < size; i++) {
            if (locs[i].equals(loc)) {
                // Move last element to this position
                size--;
                locs[i] = locs[size];
                locs[size] = null;
                break;
            }
        }
    }
    
    public boolean contains(MapLocation loc) {
        for (int i = 0; i < size; i++) {
            if (locs[i].equals(loc)) {
                return true;
            }
        }
        return false;
    }
    
    public void clear() {
        for (int i = 0; i < size; i++) {
            locs[i] = null;
        }
        size = 0;
    }
    
    // Direct iteration access
    public MapLocation get(int i) {
        return locs[i];
    }
}