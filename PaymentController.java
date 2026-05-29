package controllers;

import models.Payment;
import services.PaymentService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Buyer submits a payment (status = PENDING)
    public String submitPayment(String auctionId, String buyerId, String sellerId, double amount) {
        Payment payment = new Payment();
        payment.setAuctionId(auctionId);
        payment.setBuyerId(buyerId);
        payment.setSellerId(sellerId);
        payment.setAmount(amount);
        payment.setStatus("PENDING");
        payment.setCreatedAt(LocalDateTime.now());

        boolean success = paymentService.processPayment(payment);
        return success ? "SUCCESS: Payment submitted and pending admin approval."
                       : "ERROR: Payment submission failed.";
    }

    // Admin approves payment
    public String approvePayment(String paymentId) {
        boolean success = paymentService.approvePayment(paymentId);
        return success ? "SUCCESS: Payment approved and completed."
                       : "ERROR: Payment not found.";
    }

    // Admin rejects payment
    public String rejectPayment(String paymentId) {
        boolean success = paymentService.rejectPayment(paymentId);
        return success ? "SUCCESS: Payment rejected."
                       : "ERROR: Payment not found.";
    }

    // Get all payments for a specific buyer
    public List<Payment> getPaymentsByBuyer(String buyerId) {
        return paymentService.getPaymentsByBuyer(buyerId);
    }

    // Get all payments for a specific seller
    public List<Payment> getPaymentsBySeller(String sellerId) {
        return paymentService.getPaymentsBySeller(sellerId);
    }

    // Get all payments for a specific auction
    public List<Payment> getPaymentsByAuction(String auctionId) {
        return paymentService.getPaymentsByAuction(auctionId);
    }

    // Get all payments (admin view)
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    // Delete a payment (admin cleanup)
    public String deletePayment(String paymentId) {
        boolean deleted = paymentService.deletePayment(paymentId);
        return deleted ? "SUCCESS: Payment deleted."
                       : "ERROR: Payment not found.";
    }

    // Refund a payment
    public String refundPayment(String paymentId) {
        boolean refunded = paymentService.refundPayment(paymentId);
        return refunded ? "SUCCESS: Payment refunded."
                        : "ERROR: Payment not found or refund failed.";
    }
}
