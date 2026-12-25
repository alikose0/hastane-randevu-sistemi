package exception;

// Hatali veri icin, unchecked exception.
public class GecersizVeriException extends RuntimeException {

    public GecersizVeriException(String mesaj) {
        super(mesaj);
    }
}
