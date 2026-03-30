import java.util.Random;

class SharedResult {
    private int min = Integer.MAX_VALUE;
    private int minIndex = -1;
    public synchronized void updateMin(int localMin, int localMinIndex) {
        if (localMin < this.min) {
            this.min = localMin;
            this.minIndex = localMinIndex;
        }
    }
    public int getMin() { return min; }
    public int getMinIndex() { return minIndex; }
}
class MinThread extends Thread {
    private final int[] array;
    private final int startIndex;
    private final int endIndex;
    private final SharedResult sharedResult;
    public MinThread(int[] array, int startIndex, int endIndex, SharedResult sharedResult) {
        this.array = array;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.sharedResult = sharedResult;
    }
    @Override
    public void run() {
        int localMin = Integer.MAX_VALUE;
        int localMinIndex = -1;
        for (int i = startIndex; i < endIndex; i++) {
            if (array[i] < localMin) {
                localMin = array[i];
                localMinIndex = i;
            }
        }
        sharedResult.updateMin(localMin, localMinIndex);
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        int arraySize = 10_000_000;
        int numThreads = 2;
        int[] array = new int[arraySize];
        Random random = new Random();
        for (int i = 0; i < arraySize; i++) {
            array[i] = random.nextInt(10000) + 1;
        }
        int negativeIndex = random.nextInt(arraySize);
        array[negativeIndex] = -777;
        System.out.println("Очікуваний мінімум " + array[negativeIndex] + " за індексом " + negativeIndex);
        SharedResult sharedResult = new SharedResult();
        MinThread[] threads = new MinThread[numThreads];
        int chunkSize = arraySize / numThreads;
        for (int i = 0; i < numThreads; i++) {
            int startIndex = i * chunkSize;
            int endIndex = (i == numThreads - 1) ? arraySize : (i + 1) * chunkSize;
            threads[i] = new MinThread(array, startIndex, endIndex, sharedResult);
            threads[i].start();
        }
        for (int i = 0; i < numThreads; i++) {
            threads[i].join();
        }
        System.out.println("Знайдений мінімум: " + sharedResult.getMin());
        System.out.println("Індекс мінімуму: " + sharedResult.getMinIndex());
    }
}