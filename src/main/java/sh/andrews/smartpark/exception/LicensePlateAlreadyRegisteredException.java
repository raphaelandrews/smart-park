package sh.andrews.smartpark.exception;

public class LicensePlateAlreadyRegisteredException extends BusinessRuleException {
    public LicensePlateAlreadyRegisteredException(String licensePlate) {
        super("Placa " + licensePlate + " já cadastrada.");
    }
}
