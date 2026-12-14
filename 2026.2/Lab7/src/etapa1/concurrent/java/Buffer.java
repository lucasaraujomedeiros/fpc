import java.util.ArrayList;
import java.util.List;

class Buffer {
    private final List<Integer> data = new ArrayList<>();
    private final int length = 50;
    
    public synchronized void put(int value) throws Exception {
        while (isFull()) {
            wait();
        }
        data.add(value);
        System.out.println("Inserted: " + value + " | Buffer size: " + data.size());
        notifyAll();
    }
    
    public synchronized int remove() throws Exception {
        while (isEmpty()) {
            wait();
        }

            int value = data.remove(0);
            System.out.println("Removed: " + value + " | Buffer size: " + data.size());
            notifyAll();
            return value;
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public boolean isFull() {
        return data.size() >= length;
    }
}
