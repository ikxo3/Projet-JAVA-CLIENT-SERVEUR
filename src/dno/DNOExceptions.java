package dno;

public final class DNOExceptions {

    // Empêche la création d'objets de cette classe
    private DNOExceptions() {}

    // Exception principale (la mère de toutes les erreurs du projet)
    public static class DNOException extends Exception {
        public DNOException(String msg) { super(msg); }
        public DNOException(String msg, Throwable c) { super(msg, c); }
    }

    // Erreur quand le nom ou le code d'un DN est vide ou invalide
    public static class InvalidCodeException extends DNOException {
        public InvalidCodeException(String msg) { super(msg); }
    }

    // Erreur pendant l'encodage ou le décodage
    public static class EncodingException extends DNOException {
        public EncodingException(String msg) { super(msg); }
    }

    // Erreur quand le propriétaire de l'objet n'est pas le bon
    public static class OwnerMismatchException extends DNOException {
        public OwnerMismatchException(String msg) { super(msg); }
    }

    // Erreur pendant le transfert de données sur le réseau
    public static class TransferException extends DNOException {
        public TransferException(String msg) { super(msg); }
        public TransferException(String msg, Throwable c) { super(msg, c); }
    }
}