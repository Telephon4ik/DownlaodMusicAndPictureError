import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    private static final String IN_FILE_TXT = "inFile.txt";
    private static final String PATH_TO_MUSIC = "music/";
    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get(PATH_TO_MUSIC));
            try (BufferedReader reader = new BufferedReader(new FileReader(IN_FILE_TXT))) {
                String urlLine;
                int count = 1;

                while ((urlLine = reader.readLine()) != null) {
                    String extension = getFileExtension(urlLine);
                    if (!extension.equalsIgnoreCase(".mp3")) {

                        String fileName = "image_" + count + extension;
                        System.out.println("Скачиваю картинку: " + urlLine);
                        downloadUsingNIO(urlLine, fileName);
                        System.out.println("Файл сохранён: " + fileName);
                        openInPaint(fileName);
                        count++;
                    }
                }
            }
            try (BufferedReader reader = new BufferedReader(new FileReader(IN_FILE_TXT))) {
                String urlLine;
                int count = 1;
                while ((urlLine = reader.readLine()) != null) {
                    String extension = getFileExtension(urlLine);
                    if (extension.equalsIgnoreCase(".mp3")) {
                        String fileName = PATH_TO_MUSIC + "track_" + count + extension;
                        System.out.println("Скачиваю музыку: " + urlLine);
                        downloadUsingNIO(urlLine, fileName);
                        System.out.println("Файл сохранён: " + fileName);
                        long durationMs = getTrackDuration(count);
                        playMusic(fileName, durationMs);
                        count++;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
    private static void downloadUsingNIO(String strUrl, String file) throws IOException {
        URL url = new URL(strUrl);
        try (ReadableByteChannel byteChannel = Channels.newChannel(url.openStream());
             FileOutputStream stream = new FileOutputStream(file)) {
            stream.getChannel().transferFrom(byteChannel, 0, Long.MAX_VALUE);
        }
    }
    private static String getFileExtension(String url) {
        int lastDot = url.lastIndexOf('.');
        if (lastDot != -1) {
            return url.substring(lastDot);
        }
        return ".jpg";
    }
    private static long getTrackDuration(int trackNumber) {
        return switch (trackNumber) {
            case 1 -> 389000;
            case 2 -> 420000;
            case 3 -> 325000;
            default -> 30000;
        };
    }
    private static void playMusic(String filePath, long durationMs) {
        try {
            File file = new File(filePath);
            String absolutePath = file.getAbsolutePath();
            System.out.println("Воспроизведение через WMP: " + absolutePath);

            String wmp = "C:\\Program Files\\Windows Media Player\\wmplayer.exe";
            ProcessBuilder pb = new ProcessBuilder(
                    wmp,
                    absolutePath
            );
            Process process = pb.start();
            Thread.sleep(durationMs);
            process.destroy();
            System.out.println("Трек завершён: " + absolutePath);
        } catch (Exception e) {
            System.err.println("Ошибка при запуске плеера: " + e.getMessage());
        }
    }
    private static void openInPaint(String filePath) {
        try {
            String paintPath = "mspaint.exe";
            new ProcessBuilder(paintPath, filePath).start();
            System.out.println("Открыта картинка в Paint: " + filePath);
        } catch (IOException e) {
            System.err.println("Ошибка при запуске Paint: " + e.getMessage());
        }
    }
}
