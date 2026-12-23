package si.prodriver.services.exception;

public class UporabnikZeObstajaException extends RuntimeException {

    public UporabnikZeObstajaException(String sporocilo) {
        super(sporocilo);
    }
}
