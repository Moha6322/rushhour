package rushhour;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** Sends all log records to the file rushhour.log. */
public final class GameLogging {

    private GameLogging() {
    }

    /** Replaces the default console handler with a file handler. */
    public static void init() throws IOException {
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        FileHandler file = new FileHandler("rushhour.log", true);
        file.setFormatter(new SimpleFormatter());
        root.addHandler(file);
        root.setLevel(Level.INFO);
    }
}
