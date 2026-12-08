import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Console memory-allocation simulator: First Fit, Best Fit, Worst Fit.
 *
 * Original team project (Mizbanausheen/Memory-Allocation), kept + completed.
 * Pure allocation methods return block indexes (or -1); printing wrappers keep
 * original output. Blocks are cloned per algorithm; original sizes aren't changed.
 */
public class MemoryAllocation {

    // ------------------------------ pure algorithms ------------------------------

    /** First Fit: allocate each process to the first block (in block order) that fits. */
    public static int[] firstFitAllocation(int[] blockSize, int[] processSize) {
        validate(blockSize, processSize);
        int m = blockSize.length;
        int n = processSize.length;
        int[] allocation = new int[n];
        int[] blocks = blockSize.clone();

        for (int i = 0; i < n; i++) {
            allocation[i] = -1;
            for (int j = 0; j < m; j++) {
                if (blocks[j] >= processSize[i]) {
                    allocation[i] = j;
                    blocks[j] -= processSize[i];
                    break;
                }
            }
        }
        return allocation;
    }

    /** Best Fit: allocate to the smallest currently-free block that fits. */
    public static int[] bestFitAllocation(int[] blockSize, int[] processSize) {
        validate(blockSize, processSize);
        int m = blockSize.length;
        int n = processSize.length;
        int[] allocation = new int[n];
        int[] blocks = blockSize.clone();

        for (int i = 0; i < n; i++) {
            allocation[i] = -1;
            int bestIdx = -1;

            for (int j = 0; j < m; j++) {
                if (blocks[j] >= processSize[i]) {
                    if (bestIdx == -1 || blocks[j] < blocks[bestIdx]) {
                        bestIdx = j;
                    }
                }
            }

            if (bestIdx != -1) {
                allocation[i] = bestIdx;
                blocks[bestIdx] -= processSize[i];
            }
        }
        return allocation;
    }

    /** Worst Fit: allocate to the largest currently-free block that fits. */
    public static int[] worstFitAllocation(int[] blockSize, int[] processSize) {
        validate(blockSize, processSize);
        int m = blockSize.length;
        int n = processSize.length;
        int[] allocation = new int[n];
        int[] blocks = blockSize.clone();

        for (int i = 0; i < n; i++) {
            allocation[i] = -1;
            int worstIdx = -1;

            for (int j = 0; j < m; j++) {
                if (blocks[j] >= processSize[i]) {
                    if (worstIdx == -1 || blocks[j] > blocks[worstIdx]) {
                        worstIdx = j;
                    }
                }
            }

            if (worstIdx != -1) {
                allocation[i] = worstIdx;
                blocks[worstIdx] -= processSize[i];
            }
        }
        return allocation;
    }

    private static void validate(int[] blockSize, int[] processSize) {
        if (blockSize == null || processSize == null) {
            throw new IllegalArgumentException("blockSize and processSize must not be null");
        }
        for (int size : blockSize) {
            if (size < 0) throw new IllegalArgumentException("memory block sizes cannot be negative");
        }
        for (int size : processSize) {
            if (size < 0) throw new IllegalArgumentException("process sizes cannot be negative");
        }
    }

    // ----------------------- original printing wrappers ------------------------

    public static void firstFit(int[] blockSize, int[] processSize) {
        int[] allocation = firstFitAllocation(blockSize, processSize);
        System.out.println("\nFIRST FIT");
        display(allocation, processSize);
    }

    public static void bestFit(int[] blockSize, int[] processSize) {
        int[] allocation = bestFitAllocation(blockSize, processSize);
        System.out.println("\nBEST FIT");
        display(allocation, processSize);
    }

    public static void worstFit(int[] blockSize, int[] processSize) {
        int[] allocation = worstFitAllocation(blockSize, processSize);
        System.out.println("\nWORST FIT");
        display(allocation, processSize);
    }

    /** Display process, size, allocated block (B1-based) or Not Allocated. */
    public static void display(int[] allocation, int[] processSize) {
        if (allocation == null || processSize == null) {
            throw new IllegalArgumentException("allocation and processSize must not be null");
        }
        if (allocation.length != processSize.length) {
            throw new IllegalArgumentException("allocation and processSize lengths differ");
        }

        System.out.println("--------------------------------------");
        System.out.println("Process\tSize\tBlock");
        System.out.println("--------------------------------------");

        for (int i = 0; i < processSize.length; i++) {
            System.out.print("P" + (i + 1) + "\t" + processSize[i] + "\t");
            if (allocation[i] != -1) {
                System.out.println("B" + (allocation[i] + 1));
            } else {
                System.out.println("Not Allocated");
            }
        }
    }

    // --------------------------------- CLI -------------------------------------

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            try {
                int m = readInt(sc, "Enter number of memory blocks: ", 1);

                int[] blockSize = new int[m];
                System.out.println("Enter memory block sizes:");
                for (int i = 0; i < m; i++) {
                    blockSize[i] = readInt(sc, "Memory block B" + (i + 1) + " size: ", 0);
                }

                int n = readInt(sc, "Enter number of processes: ", 1);

                int[] processSize = new int[n];
                System.out.println("Enter process sizes:");
                for (int i = 0; i < n; i++) {
                    processSize[i] = readInt(sc, "Process P" + (i + 1) + " size: ", 0);
                }

                firstFit(blockSize, processSize);
                bestFit(blockSize, processSize);
                worstFit(blockSize, processSize);
            } catch (InputMismatchException e) {
                System.err.println("Invalid numeric input; please run again and enter integers.");
            } catch (IllegalStateException e) {
                System.err.println("No more input; please run again with all values.");
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private static int readInt(Scanner sc, String prompt, int min) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                throw new IllegalStateException("EOF");
            }
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min) {
                    System.out.println("Please enter an integer >= " + min + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
}
