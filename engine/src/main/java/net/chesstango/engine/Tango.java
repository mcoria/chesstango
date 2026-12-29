package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.gardel.fen.FEN;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;

import static net.chesstango.search.alphabeta.Constants.DEFAULT_TT_HASH_SIZE_KB;
import static net.chesstango.search.alphabeta.Constants.DEFAULT_TT_STALE_AGE;

/**
 * @author Mauricio Corial
 */
@Slf4j
public class Tango implements AutoCloseable {
    public static final Properties PROPERTIES = loadProperties();
    public static final String ENGINE_VERSION = PROPERTIES.getProperty("version");
    public static final String ENGINE_NAME = PROPERTIES.getProperty("engine_name");
    public static final String ENGINE_AUTHOR = PROPERTIES.getProperty("engine_author");
    public static final int INFINITE_DEPTH = Integer.parseInt(PROPERTIES.getProperty("infinite_depth"));
    public static final int HASH_SIZE_MB = DEFAULT_TT_HASH_SIZE_KB / 1024;
    public static final int STALE_AGE = DEFAULT_TT_STALE_AGE;


    public static Tango open(Config config) {
        log.info("Opening engine");

        TangoFactorySmart tangoFactorySmart = new TangoFactorySmart(new TangoFactoryImp());

        // Configure search execution mode:
        // - Async mode: Executes search asynchronously
        // - Sync mode: Executes search synchronously in the calling thread
        Manager manager = new ManagerBuilder(tangoFactorySmart)
                .withConfig(config)
                .build();

        return new Tango(tangoFactorySmart, manager);
    }

    private final TangoFactorySmart tangoFactorySmart;

    private final Manager manager;

    Tango(TangoFactorySmart tangoFactorySmart,
          Manager manager) {
        this.tangoFactorySmart = tangoFactorySmart;
        this.manager = manager;
    }

    public Session newSession(FEN fen) {
        return manager.newSession(fen);
    }

    public void setTangoListener(TangoListener tangoListener) {
        manager.setTangoListener(tangoListener);
    }

    public void setPolyglotFile(Path polyglotFile) {
        manager.setPolyglotFile(polyglotFile);
    }

    public void setSyzygyPath(Set<Path> syzygyDirs) {
        manager.setSyzygyPath(syzygyDirs);
    }

    public void setHashSize(int hashSizeMB) {
        manager.setHashSize(hashSizeMB);
    }

    @Override
    public void close() {
        tangoFactorySmart.close();
    }

    private static Properties loadProperties() {
        Properties properties;
        try (InputStream inputStream = Tango.class.getResourceAsStream("/chesstango.properties")) {
            // create Properties class object
            properties = new Properties();
            // load properties file into it
            properties.load(inputStream);
        } catch (IOException e) {
            e.printStackTrace(System.err);
            throw new RuntimeException(e);
        }
        return properties;
    }
}
