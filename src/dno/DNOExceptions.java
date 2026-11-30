package dno;

/**
 * Hiérarchie des exceptions du projet DNO.
 */
public final class DNOExceptions {
    private DNOExceptions() {}

    public static class DNOException extends Exception {
        public DNOException(String msg) { super(msg); }
        public DNOException(String msg, Throwable c) { super(msg, c); }
    }

    public static class InvalidCodeException extends DNOException {
        public InvalidCodeException(String msg) { super(msg); }
    }

    public static class EncodingException extends DNOException {
        public EncodingException(String msg) { super(msg); }
    }

    public static class OwnerMismatchException extends DNOException {
        public OwnerMismatchException(String msg) { super(msg); }
    }

    public static class TransferException extends DNOException {
        public TransferException(String msg) { super(msg); }
        public TransferException(String msg, Throwable c) { super(msg, c); }
    }
}