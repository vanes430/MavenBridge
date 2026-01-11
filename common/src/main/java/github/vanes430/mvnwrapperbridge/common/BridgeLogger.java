package github.vanes430.mvnwrapperbridge.common;

public interface BridgeLogger {
    void info(String message);
    void warning(String message);
    void error(String message);
}