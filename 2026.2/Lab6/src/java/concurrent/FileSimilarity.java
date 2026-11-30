import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class FileSimilarity {

    // Total sum of all files
    static long totalSum = 0;
    static Semaphore mutex = new Semaphore(1);
    static Semaphore multiplex;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java Sum filepath1 filepath2 filepathN");
            System.exit(1);
        }

        multiplex = new Semaphore((int)args.length/2);

        // Create a map to store the fingerprint for each file
        Map<String, List<Long>> fileFingerprints = new HashMap<>();
        ArrayList<Thread> threads = new ArrayList<Thread>();
        // Calculate the fingerprint for each file
        for (String path : args) {
            Work w = new Work(path, fileFingerprints, multiplex);
            Thread t = new Thread(w);
            threads.add(t);
        }

        for (Thread t : threads) {
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        ArrayList<Thread> threadsSimilarity = new ArrayList<Thread>();

        ArrayList<Pair> pares = new ArrayList<Pair>();
        for (int i = 0; i < args.length-1; i++) {
            for (int j = i+1; j < args.length; j++) {
                Pair p = new Pair(i, j);
                pares.add(p);
            }
        }

        int nThreads;
        if (args.length % 2 == 0) {
            nThreads = args.length+1;
        } else {
            nThreads = args.length;
        }

        // Compare each pair of files
        for (int i = 0; i < nThreads; i++) {
            int nPares = pares.size() / nThreads;
            Pair[] paresThread = new Pair[nPares]; 
            for (int j = 0; j < nPares; j++) {
                paresThread[j] = pares.get(i*nPares+j);
            }

            WorkSimilarity w = new WorkSimilarity(args, paresThread, fileFingerprints);
            Thread t = new Thread(w);
            threadsSimilarity.add(t);
        }

        for (Thread t : threadsSimilarity) {
            t.start();
        }

        for (Thread t : threadsSimilarity) {
            t.join();
        }

        // Printing totalSum
        System.out.println("Total sum: " + totalSum);
    }

    public static List<Long> fileSum(String filePath) throws Exception {
	Thread.sleep(1000); // emulating an additional delay of 1 second
        File file = new File(filePath);
        List<Long> chunks = new ArrayList<>();
        try (FileInputStream inputStream = new FileInputStream(file)) {
            byte[] buffer = new byte[100];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                long sum = sum(buffer, bytesRead);
                chunks.add(sum);
                mutex.acquire();
                totalSum += sum;
                mutex.release();
            }
        }
        return chunks;
    }

    private static long sum(byte[] buffer, int length) {
        long sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Byte.toUnsignedInt(buffer[i]);
        }
        return sum;
    }

    static float similarity(List<Long> base, List<Long> target) {
        int counter = 0;
        List<Long> targetCopy = new ArrayList<>(target);

        for (Long value : base) {
            if (targetCopy.contains(value)) {
                counter++;
                targetCopy.remove(value);
            }
        }

        return (float) counter / base.size();
    }
}

class Work implements Runnable {
    String path;
    Map<String, List<Long>> fileFingerprints;
    Semaphore multiplex;

    public Work(String path, Map<String, List<Long>> fileFingerprints, Semaphore multiplex) {
        this.path = path;
        this.fileFingerprints = fileFingerprints;
        this.multiplex = multiplex;
    }


    @Override
    public void run() {
        try {
            multiplex.acquire();
            List<Long> fingerprint = FileSimilarity.fileSum(path);
            multiplex.release();
            fileFingerprints.put(path, fingerprint);
        } catch (Exception e) {
            System.err.println("erro no cálculo da fingerprint para file " + path);
        }
        
    }
}

class WorkSimilarity implements Runnable {
    String[] args;
    Pair[] pares;
    Map<String, List<Long>> fileFingerprints;


    

    public WorkSimilarity(String[] args, Pair[] pares, Map<String, List<Long>> fileFingerprints) {
        this.args = args;
        this.pares = pares;
        this.fileFingerprints = fileFingerprints;
    }



    @Override
    public void run() {
        for (Pair par : pares) {
            int i = par.i;
            int j = par.j;
            String file1 = args[i];
            String file2 = args[j];
            List<Long> fingerprint1 = fileFingerprints.get(file1);
            List<Long> fingerprint2 = fileFingerprints.get(file2);
            float similarityScore = FileSimilarity.similarity(fingerprint1, fingerprint2);
            System.out.println("Similarity between " + file1 + " and " + file2 + ": " + (similarityScore * 100) + "%");
        }
    }
}

class Pair {
    public int i;
    public int j;

    public Pair(int i, int j) {
        this.i = i;
        this.j = j;
    }
}