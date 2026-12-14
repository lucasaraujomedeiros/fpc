import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class Buffer {
    private final List<Integer> data = new ArrayList<>();
    final ReentrantLock lock = new ReentrantLock();
    final Condition notFull = lock.newCondition();
    final Condition notEmpty = lock.newCondition();
    final int length = 50;

    public void put(int value) {
        lock.lock();
        try {

            while (isFull()) {
                notFull.await();
            }
            data.add(value);
            System.out.println("Inserted: " + value + " | Buffer size: " + data.size());
            notEmpty.signalAll();
            lock.unlock();
        } catch (Exception e) {}
    }
    
    public int remove() {
        lock.lock();
        try {

            while (isEmpty()) {
                notEmpty.await();
            }
            int value = data.remove(0);
            System.out.println("Removed: " + value + " | Buffer size: " + data.size());
            notFull.signalAll();
            lock.unlock();
            return value;        
        } catch (Exception e) {
            return -1;
        }
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public boolean isFull() {
        return data.size() >= length;
    }
}

