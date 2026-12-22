package si.prodriver.services.exception;

public class NapacnaPrijavaException extends RuntimeException {

    public NapacnaPrijavaException(String sporocilo) {
        super(sporocilo);
    }
}