import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.*;

public class Main {

    private static void copyFile(File source, File target) throws IOException {
        Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static void copyPosled(File src1, File dst1, File src2, File dst2) {
        System.out.println("= Последовательное копирование =");
        long start = System.nanoTime();
        try {
            copyFile(src1, dst1);
            copyFile(src2, dst2);
        } catch (IOException e) {
            System.err.println("Ошибка при копировании: " + e.getMessage());
        }
        long duration = System.nanoTime() - start;
        System.out.println("Время: " + (duration / 1_000_000) + " мс\n");
    }


    private static void copyParallel(File src1, File dst1, File src2, File dst2) {
        System.out.println("= Параллельное копирование =");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        long start = System.nanoTime();
        Callable<Void> task1 = () -> {
            copyFile(src1, dst1);
            return null;
        };
        Callable<Void> task2 = () -> {
            copyFile(src2, dst2);
            return null;
        };
        Future<Void> future1 = executor.submit(task1);
        Future<Void> future2 = executor.submit(task2);
        try {
            future1.get();
            future2.get();
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Ошибка при параллельном копировании: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
        long duration = System.nanoTime() - start;
        System.out.println("Время: " + (duration / 1_000_000) + " мс\n");
    }

    public static void main(String[] args) {
        File src1 = new File("Файл1.txt");
        File src2 = new File("Файл2.txt");
        File cop1pos = new File("Файл 1 копия последовательно");
        File cop2pos = new File("Файл 2 копия последовательно");
        File cop1par = new File("Файл 1 копия паралельно");
        File cop2par = new File("Файл 2 копия паралельно");
        if (!src1.exists() || !src2.exists()) {
            System.out.println("Один из исходных файлов не найден");
            return;
        }
        copyPosled(src1, cop1pos, src2, cop2pos);
        copyParallel(src1, cop1par, src2, cop2par);
    }
}