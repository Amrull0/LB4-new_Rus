import java.io.IOException;
import java.util.logging.*;

/**
 * Отдельный класс для управления логированием
 */
public class DebugLogger {
    private static final Logger LOGGER = Logger.getLogger("FileCopyDebug");
    private static boolean initialized = false;

    private DebugLogger() {}

    /**
     * Инициализация логгера
     */
    public static void init() {
        if (initialized) return;

        try {
            // Очищаем предыдущие обработчики
            for (Handler handler : LOGGER.getHandlers()) {
                LOGGER.removeHandler(handler);
            }

            // Файловый обработчик
            FileHandler fileHandler = new FileHandler("debug.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);

            // Консольный обработчик (только для ошибок)
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            LOGGER.addHandler(consoleHandler);

            LOGGER.setLevel(Level.ALL);
            initialized = true;

            info("\n" + "Регистратор инициализирован");
        } catch (IOException e) {
            System.err.println("Не удалось инициализировать регистратор: " + e.getMessage());
        }
    }

    public static void info(String message) {
        ensureInit();
        LOGGER.info(message);
    }

    public static void debug(String message) {
        ensureInit();
        LOGGER.fine(message);
    }

    public static void error(String message) {
        ensureInit();
        LOGGER.severe(message);
    }

    private static void ensureInit() {
        if (!initialized) {
            init();
        }
    }
}