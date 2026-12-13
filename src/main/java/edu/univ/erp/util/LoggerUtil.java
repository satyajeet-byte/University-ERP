package edu.univ.erp.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerUtil {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static String timestamp() {
        return "[" + LocalDateTime.now().format(FORMAT) + "]";
    }

    public static void warn(String msg) {
        System.out.println(timestamp() + " [WARN] " + msg);
    }
}
