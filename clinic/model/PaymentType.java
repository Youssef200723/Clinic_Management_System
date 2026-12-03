package clinic.model;

public enum PaymentType {
    PAYMENT("Payment"), REFUND("Refund");
    private final String paymentType;

    PaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getPaymentType() {
        return paymentType;
    }
}
