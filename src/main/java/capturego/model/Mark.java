package capturego.model;

public enum Mark {
    
    EMPTY, BB, WW;

    /**
     * Returns the other mark.
     * @return the other mark is this mark is not EMPTY or EMPTY
     */
    public Mark other() {
        if (this == BB) {
            return WW;
        } else if (this == WW) {
            return BB;
        } else {
            return EMPTY;
        }
    }
}