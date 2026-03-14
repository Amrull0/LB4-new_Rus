import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.HashMap;
import java.util.Map;

/**
 * Отдельный класс для мониторинга производительности
 */
public class PerformanceMonitor {
    private static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    private static final Map<String, Long> timers = new HashMap<>();

    private PerformanceMonitor() {}

    /**
     * Показать использование памяти
     */
    public static void printMemoryUsage(String stage) {
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();

        System.out.println("\n[" + stage + "] ПАМЯТЬ:");
        System.out.println("   Использовано: " + formatBytes(heapUsage.getUsed()));
        System.out.println("   Свободно: " + formatBytes(heapUsage.getMax() - heapUsage.getUsed()));
        System.out.println("   Закоммичено: " + formatBytes(heapUsage.getCommitted()));
        System.out.println("   Максимум: " + formatBytes(heapUsage.getMax()));

        DebugLogger.debug("Память в " + stage + ": " + formatBytes(heapUsage.getUsed()) + " \n" + "использовал");
    }

    /**
     * Запустить таймер
     */
    public static void startTimer(String timerName) {
        timers.put(timerName, System.nanoTime());
        DebugLogger.debug("Таймер запущен: " + timerName);
    }

    /**
     * Остановить таймер и получить время в мс
     */
    public static long stopTimer(String timerName) {
        Long start = timers.remove(timerName);
        if (start == null) {
            DebugLogger.error("Таймер не найден: " + timerName);
            return 0;
        }

        long duration = System.nanoTime() - start;
        long durationMs = duration / 1_000_000;

        DebugLogger.debug("Таймер " + timerName + " Остоновлен: " + durationMs + " мс");
        return durationMs;
    }

    /**
     * Измерить время выполнения операции
     */
    public static long measureTime(Runnable operation, String operationName) {
        startTimer(operationName);
        operation.run();
        return stopTimer(operationName);
    }

    /**
     * Форматирование байтов
     */
    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)) + " MB";
        return (bytes / (1024 * 1024 * 1024)) + " GB";
    }
}