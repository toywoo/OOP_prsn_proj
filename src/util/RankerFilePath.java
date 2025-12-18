package util;

public enum RankerFilePath {
    CLIENT_RANKER_PATH("resource/rankers.dat"),
    SERVER_RANKER_PATH("resource/worldRankers.dat");

    private final String path;

    RankerFilePath(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
