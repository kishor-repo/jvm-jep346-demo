import java.util.ArrayList;
import java.util.List;

/**
 * Test to reproduce staging issue: committed memory grows and stays high
 */
public class App {
    private static final int ALLOCATION_SIZE_MB = 80;
    private static final int ALLOCATION_COUNT = 10;  // ~800 MB
    private static final long ALLOCATION_PHASE_MS = 120000;  // 2 min: Allocate and hold
    private static final long IDLE_PHASE_MS = 60000;       // 1 min: Idle
    private static final long REPORT_INTERVAL_MS = 15000;   // Report every 15s
    
    public static void main(String[] args) {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("=== JVM Memory Test Application ===");
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("VM Name: " + System.getProperty("java.vm.name"));
        System.out.println("==============");
        
        List<byte[]> allocations = new ArrayList<>();
        long phaseStartTime = System.currentTimeMillis();
        long lastReportTime = System.currentTimeMillis();
        boolean isAllocationPhase = true;
        int cycleCount = 0;
        
        while (true) {
            long currentTime = System.currentTimeMillis();
            long phaseElapsed = currentTime - phaseStartTime;
            
            if (isAllocationPhase) {
                if (allocations.isEmpty()) {
                    cycleCount++;
                    System.out.println("\n========== CYCLE #" + cycleCount + " ==========");
                    System.out.println("PHASE: ALLOCATION (will hold for 2 min)");
                    System.out.println("=====================================");
                    
                    // Allocate ~1.8GB to match staging
                    for (int i = 0; i < ALLOCATION_COUNT; i++) {
                        try {
                            byte[] data = new byte[ALLOCATION_SIZE_MB * 1024 * 1024];
                            for (int j = 0; j < data.length; j += 1024 * 1024) {
                                data[j] = (byte) (i % 256);
                            }
                            allocations.add(data);
                        } catch (OutOfMemoryError e) {
                            System.out.println("⚠️  OutOfMemoryError at chunk " + (i + 1));
                            break;
                        }
                    }
                    printMemoryStats(runtime, "After allocation");
                }
                
                if (phaseElapsed >= ALLOCATION_PHASE_MS) {
                    System.out.println("\n--- End of ALLOCATION phase ---");
                    printMemoryStats(runtime, "Before GC");
                    
                    System.out.println("\n--- Triggering GC ---");
                    allocations.clear();
                    System.gc();
                    
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        break;
                    }
                    
                    printMemoryStats(runtime, "After GC");
                    
                    isAllocationPhase = false;
                    phaseStartTime = System.currentTimeMillis();
                    allocations = new ArrayList<>();
                    System.out.println("\n--- Starting IDLE phase (1 min) ---");
                }
            } else {
                if (phaseElapsed >= IDLE_PHASE_MS) {
                    isAllocationPhase = true;
                    phaseStartTime = System.currentTimeMillis();
                    System.out.println("\n--- Starting next ALLOCATION phase ---\n");
                }
            }
            
            if (currentTime - lastReportTime >= REPORT_INTERVAL_MS) {
                String phaseName = isAllocationPhase ? "Allocation" : "Idle";
                printMemoryStats(runtime, phaseName + " phase");
                lastReportTime = currentTime;
            }
            
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    private static void printMemoryStats(Runtime runtime, String context) {
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        System.out.println("\n[" + context + "]");
        System.out.printf("  Max Memory:    %10.2f MB%n", maxMemory / (1024.0 * 1024.0));
        System.out.printf("  Total Memory:  %10.2f MB%n", totalMemory / (1024.0 * 1024.0));
        System.out.printf("  Used Memory:   %10.2f MB%n", usedMemory / (1024.0 * 1024.0));
        System.out.printf("  Memory Usage:  %10.2f%%%n", (double) usedMemory * 100.0 / totalMemory);
    }
}