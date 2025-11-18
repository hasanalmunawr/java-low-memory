package hasanalmunawar.my.id;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        garbageCollection();
    }

    private static void outOfMemory() {
        List<int[]> list = new ArrayList<>();
        while (true) {
            list.add(new int[1000000]); // 1 million int → around 4MB
        }
    }

    private static void garbageCollection() {
        List<byte[]> list = new ArrayList<>();
        while (true) {
            list.add(new byte[2_000_000]); // 2MB
            try { Thread.sleep(50); } catch (Exception e) {}
        }

    }
}