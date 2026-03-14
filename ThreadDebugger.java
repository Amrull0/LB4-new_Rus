import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;

/**
 * Отдельный класс для отладки многопоточности
 */
public class ThreadDebugger {
    private static final ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();

    private ThreadDebugger() {}

    /**
     * Показать информацию о потоках
     */
    public static void printThreadInfo(String stage) {
        System.out.println("\n[" + stage + "] ПОТОКИ:");
        System.out.println("   Активных потоков: " + threadBean.getThreadCount());
        System.out.println("   Пиковое значение: " + threadBean.getPeakThreadCount());
        System.out.println("   Демон-потоков: " + threadBean.getDaemonThreadCount());
        System.out.println("   Всего создано: " + threadBean.getTotalStartedThreadCount());

        // Проверка на deadlock
        checkDeadlocks();

        DebugLogger.debug("Информация о потоке" + stage + ": " + threadBean.getThreadCount() + " потоки");
    }

    /**
     * Проверка на взаимные блокировки
     */
    public static void checkDeadlocks() {
        long[] deadlockedThreads = threadBean.findDeadlockedThreads();
        if (deadlockedThreads != null && deadlockedThreads.length > 0) {
            System.err.println("\nОбнаружен DEADLOCK!");
            System.err.println("   Заблокированные потоки: " + Arrays.toString(deadlockedThreads));

            ThreadInfo[] threadInfos = threadBean.getThreadInfo(deadlockedThreads);
            for (ThreadInfo info : threadInfos) {
                System.err.println("   - " + info.getThreadName() +
                        " ждёт: " + info.getLockName() +
                        " (владелец: " + info.getLockOwnerName() + ")");
            }

            DebugLogger.error("Обнаружен DEADLOCK! Потоки: " + Arrays.toString(deadlockedThreads));
        }
    }

    /**
     * Создать отчёт о потоках
     */
    public static String generateThreadReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== THREAD REPORT ===\n");
        report.append("Время: ").append(new java.util.Date()).append("\n");
        report.append("Активных потоков: ").append(threadBean.getThreadCount()).append("\n");
        report.append("Пик активности: ").append(threadBean.getPeakThreadCount()).append("\n");
        report.append("Всего запущено: ").append(threadBean.getTotalStartedThreadCount()).append("\n");

        return report.toString();
    }
}