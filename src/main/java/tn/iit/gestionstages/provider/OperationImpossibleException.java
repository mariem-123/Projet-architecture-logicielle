package tn.iit.gestionstages.provider;

/** Opération refusée par une règle métier. Le message, en français, est montré à l'utilisateur. */
public class OperationImpossibleException extends RuntimeException {

    public OperationImpossibleException(String message) {
        super(message);
    }
}
