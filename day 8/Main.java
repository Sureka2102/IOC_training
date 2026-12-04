public class Main {
    public static void main(String[] args) {
        LRUCache cache = new LRUCache(3);

        cache.put(1, 10);
        displayAfterPut(cache, 1, 10);

        cache.put(2, 20);
        displayAfterPut(cache, 2, 20);

        cache.put(3, 30);
        displayAfterPut(cache, 3, 30);

        displayAfterGet(cache, 1);

        cache.put(4, 40);
        displayAfterPut(cache, 4, 40);

        displayAfterGet(cache, 2);

        cache.put(3, 300);
        displayAfterPut(cache, 3, 300);
    }

    private static void displayAfterPut(LRUCache cache, int key, int value) {
        System.out.println("put(" + key + ", " + value + ")");
        cache.displayCache();
        System.out.println();
    }

    private static void displayAfterGet(LRUCache cache, int key) {
        Integer value = cache.get(key);
        if (value == null) {
            System.out.println("get(" + key + ") = not found");
        } else {
            System.out.println("get(" + key + ") = " + value);
        }
        cache.displayCache();
        System.out.println();
    }
}
