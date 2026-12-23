package org.stocktrading.repository;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StockPriceRepository {

    private final Path filePath;
    private boolean available;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public StockPriceRepository(Path directory, String stockSymbol) throws IOException {
        Files.createDirectories(directory);

        if (stockSymbol == null || !stockSymbol.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid stock symbol.");
        }
        String fileName = stockSymbol.toLowerCase(Locale.ROOT) + "_stock_values.txt";
        this.filePath = directory.resolve(fileName);
    }

    public synchronized void append(BigDecimal price) throws IOException {
        available = false;

        try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "rw")) {
            long fileLength = file.length();
            if (fileLength > 0) {
                file.seek(fileLength - 1);
                if (file.read() != '\n') {
                    file.writeBytes("\n");
                }
            }

            file.seek(file.length());

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String record = timestamp + " " + price.toPlainString() + "\n";

            file.writeBytes(record);
        }

        available = true;
    }

    public synchronized BigDecimal readLatestPrice() throws IOException {
        if (!available) {
            throw new IOException("Stock price unavailable.");
        }

        try (RandomAccessFile file = new RandomAccessFile(filePath.toFile(), "r")) {
            long fileLength = file.length();

            if (fileLength == 0) {
                throw new IOException("Stock price file is empty.");
            }
            file.seek(fileLength - 1);

            if (file.read() != '\n') {
                throw new IOException("Incomplete stock price record.");
            }

            long position = fileLength - 1;
            while (position > 0) {
                file.seek(position - 1);

                if (file.read() == '\n') {
                    break;
                }
                position--;

                if (fileLength - position > 128) {
                    throw new IOException("Invalid stock price record.");
                }
            }

            file.seek(position);
            String lastLine = file.readLine();
            String[] data = lastLine.trim().split("\\s+");

            if (data.length != 3 || !data[2].matches("[0-9]+[.][0-9]{2}")) {
                throw new IOException("Invalid stock price format.");
            }

            LocalDateTime.parse(data[0] + " " + data[1], FORMATTER);
            BigDecimal price = new BigDecimal(data[2]);

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IOException("Invalid stock price.");
            }

            return price;

        } catch (DateTimeParseException e) {
            throw new IOException("Invalid timestamp.", e);
        }
    }
}