package util;

public enum ConnState {
    WAIT,
    CANCEL,
    START;

    public String toString() {
        return "ConnState : " + this.name();
    }
}
