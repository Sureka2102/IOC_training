import java.util.HashMap;
import java.util.Map;

public class LRUCache {
    private static class Node {
        private final int key;
        private int value;
        private Node previous;
        private Node next;

        private Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Node> cache;
    private final Node mostRecentlyUsed;
    private final Node leastRecentlyUsed;

    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Cache capacity must be greater than zero.");
        }

        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.mostRecentlyUsed = new Node(0, 0);
        this.leastRecentlyUsed = new Node(0, 0);

        mostRecentlyUsed.next = leastRecentlyUsed;
        leastRecentlyUsed.previous = mostRecentlyUsed;
    }

    public Integer get(int key) {
        Node node = cache.get(key);
        if (node == null) {
            return null;
        }

        moveToMostRecentlyUsed(node);
        return node.value;
    }

    public void put(int key, int value) {
        Node node = cache.get(key);
        if (node != null) {
            node.value = value;
            moveToMostRecentlyUsed(node);
            return;
        }

        node = new Node(key, value);
        cache.put(key, node);
        addAfterMostRecentlyUsed(node);

        if (cache.size() > capacity) {
            Node leastRecentlyUsedNode = leastRecentlyUsed.previous;
            remove(leastRecentlyUsedNode);
            cache.remove(leastRecentlyUsedNode.key);
        }
    }

    public void displayCache() {
        System.out.print("Cache (most to least recently used): ");
        Node current = mostRecentlyUsed.next;

        if (current == leastRecentlyUsed) {
            System.out.println("empty");
            return;
        }

        while (current != leastRecentlyUsed) {
            System.out.print("(" + current.key + "=" + current.value + ")");
            current = current.next;
            if (current != leastRecentlyUsed) {
                System.out.print(" -> ");
            }
        }
        System.out.println();
    }

    private void moveToMostRecentlyUsed(Node node) {
        remove(node);
        addAfterMostRecentlyUsed(node);
    }

    private void addAfterMostRecentlyUsed(Node node) {
        node.previous = mostRecentlyUsed;
        node.next = mostRecentlyUsed.next;
        mostRecentlyUsed.next.previous = node;
        mostRecentlyUsed.next = node;
    }

    private void remove(Node node) {
        node.previous.next = node.next;
        node.next.previous = node.previous;
    }
}
