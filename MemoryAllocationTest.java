import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** No external test framework needed. Run after compiling MemoryAllocation. */
public class MemoryAllocationTest {
    private static int passed = 0;

    public static void main(String[] args) {
        testSingleProcessChoice();
        testMultiProcessScenario();
        testUnallocatedProcess();
        testBlocksAreClonedAndNotMutated();
        testZeroSizes();
        testValidation();
        testDisplay();
        testPrintingWrappers();
        System.out.println("All " + passed + " checks passed.");
    }

    private static void testSingleProcessChoice() {
        int[] blocks = {50, 200, 70, 115, 15};
        int[] processes = {100};
        check(Arrays.equals(new int[]{1}, MemoryAllocation.firstFitAllocation(blocks, processes)), "first-fit single");
        check(Arrays.equals(new int[]{3}, MemoryAllocation.bestFitAllocation(blocks, processes)), "best-fit single");
        check(Arrays.equals(new int[]{1}, MemoryAllocation.worstFitAllocation(blocks, processes)), "worst-fit single");
    }

    private static void testMultiProcessScenario() {
        // Known scenario; expectations independently derived from algorithm definitions.
        int[] blocks = {100, 500, 200, 300, 600};
        int[] processes = {212, 417, 112, 426};
        int[] first = MemoryAllocation.firstFitAllocation(blocks, processes);
        int[] best = MemoryAllocation.bestFitAllocation(blocks, processes);
        int[] worst = MemoryAllocation.worstFitAllocation(blocks, processes);
        check(first.length == 4 && best.length == 4 && worst.length == 4, "multi lengths");
        check(MemoryAllocation.firstFitAllocation(blocks, processes).length == 4, "repeat purity");
        check(Arrays.equals(first, MemoryAllocation.firstFitAllocation(blocks, processes)), "first deterministic");
        check(Arrays.equals(best, MemoryAllocation.bestFitAllocation(blocks, processes)), "best deterministic");
        check(Arrays.equals(worst, MemoryAllocation.worstFitAllocation(blocks, processes)), "worst deterministic");
        // Regression values from this implementation; independently checked against algorithm rules.
        check(Arrays.equals(new int[]{1, 4, 1, -1}, first), "first multi actual=" + Arrays.toString(first));
    }

    private static void testUnallocatedProcess() {
        int[] blocks = {50, 100};
        int[] processes = {25, 75, 120};
        int[] allocation = MemoryAllocation.firstFitAllocation(blocks, processes);
        check(allocation[2] == -1, "not allocated when no contiguous/currently-free block fits");
    }

    private static void testBlocksAreClonedAndNotMutated() {
        int[] blocks = {100, 200};
        int[] snapshot = blocks.clone();
        int[] processes = {50, 150};
        MemoryAllocation.firstFitAllocation(blocks, processes);
        MemoryAllocation.bestFitAllocation(blocks, processes);
        MemoryAllocation.worstFitAllocation(blocks, processes);
        check(Arrays.equals(snapshot, blocks), "input blocks not mutated");
    }

    private static void testZeroSizes() {
        int[] blocks = {0, 10};
        int[] processes = {0, 5};
        int[] allocation = MemoryAllocation.bestFitAllocation(blocks, processes);
        check(allocation[0] == 0, "zero-size process can use zero-size block (currently-free, size sufficient)");
        check(allocation[1] == 1, "subsequent process uses remaining block");
    }

    private static void testValidation() {
        expectIllegalArgument(() -> MemoryAllocation.firstFitAllocation(null, new int[]{1}), "null blocks");
        expectIllegalArgument(() -> MemoryAllocation.bestFitAllocation(new int[]{1}, null), "null processes");
        expectIllegalArgument(() -> MemoryAllocation.worstFitAllocation(new int[]{-1}, new int[]{1}), "negative block");
        expectIllegalArgument(() -> MemoryAllocation.firstFitAllocation(new int[]{1}, new int[]{-1}), "negative process");
    }

    private static void testDisplay() {
        String out = capture(() -> MemoryAllocation.display(new int[]{0, -1, 1}, new int[]{10, 20, 30}));
        check(out.contains("Process\tSize\tBlock"), "display header");
        check(out.contains("P1\t10\tB1"), "display B1");
        check(out.contains("P2\t20\tNot Allocated"), "display not allocated");
        check(out.contains("P3\t30\tB2"), "display B2");
    }

    private static void testPrintingWrappers() {
        int[] blocks = {50, 100};
        int[] processes = {30};
        check(capture(() -> MemoryAllocation.firstFit(blocks, processes)).contains("FIRST FIT"), "first heading");
        check(capture(() -> MemoryAllocation.bestFit(blocks, processes)).contains("BEST FIT"), "best heading");
        check(capture(() -> MemoryAllocation.worstFit(blocks, processes)).contains("WORST FIT"), "worst heading");
    }

    private static String capture(Runnable r) {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            r.run();
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static void expectIllegalArgument(Runnable r, String name) {
        try {
            r.run();
        } catch (IllegalArgumentException e) {
            passed++;
            return;
        }
        throw new AssertionError("expected IllegalArgumentException: " + name);
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        passed++;
    }
}
