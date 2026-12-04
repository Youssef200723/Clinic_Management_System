package clinic.model;

public enum PaymentType {
    PAYMENT("Payment"), REFUND_DUE("Refund DUE"), REFUND("Refund");
    private final String paymentType;

    PaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getPaymentType() {
        return paymentType;
    }
}
