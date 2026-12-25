package exception;

// Serviste bos yatak yoksa, checked exception.
public class YatakDoluException extends Exception {

    public YatakDoluException(String mesaj) {
        super(mesaj);
    }
}
