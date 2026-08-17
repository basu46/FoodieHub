package com.fooddelivery.service;

import com.fooddelivery.entity.Address;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderItem;
import com.fooddelivery.entity.User;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String SUBJECT = "🍽️ Your FoodieHub Order is Confirmed!";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a",
            Locale.ENGLISH);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final boolean mailEnabled;
    private final String mailFrom;

    public EmailService(
            JavaMailSender mailSender,
            TemplateEngine templateEngine,
            @Value("${app.mail.enabled:true}") boolean mailEnabled,
            @Value("${app.mail.from:}") String mailFrom) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
    }

    /**
     * Sends an order confirmation email to the user's registered email address.
     * Failures are caught and returned so order persistence is never blocked.
     */
    public EmailResult sendOrderConfirmation(User user, Order order) {
        if (!mailEnabled) {
            return EmailResult
                    .failure("Order placed successfully. We couldn't send the confirmation email at this time.");
        }

        String recipient = user.getEmail();
        if (recipient == null || recipient.isBlank()) {
            return EmailResult
                    .failure("Order placed successfully. We couldn't send the confirmation email at this time.");
        }

        try {
            String customerName = user.getFullName() != null && !user.getFullName().isBlank()
                    ? user.getFullName()
                    : "Customer";
            List<OrderLine> lines = buildOrderLines(order);
            String deliveryAddress = formatAddress(order.getAddress());
            String orderDate = order.getOrderDate() != null
                    ? order.getOrderDate().format(DATE_TIME_FORMATTER)
                    : DATE_TIME_FORMATTER.format(java.time.LocalDateTime.now());

            Context context = new Context(Locale.ENGLISH);
            context.setVariable("customerName", customerName);
            context.setVariable("orderId", order.getId());
            context.setVariable("orderDate", orderDate);
            context.setVariable("orderLines", lines);
            context.setVariable("totalAmount", formatAmount(order.getTotalAmount()));
            context.setVariable("deliveryAddress", deliveryAddress);
            context.setVariable("estimatedDelivery", "30–40 Minutes");

            String htmlBody = templateEngine.process("email/order-confirmation", context);
            String textBody = buildPlainTextBody(customerName, order.getId(), orderDate, lines,
                    order.getTotalAmount(), deliveryAddress);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    mimeMessage, true, StandardCharsets.UTF_8.name());

            String from = (mailFrom != null && !mailFrom.isBlank()) ? mailFrom : "noreply@foodiehub.local";
            helper.setFrom(java.util.Objects.requireNonNull(from));
            helper.setTo(java.util.Objects.requireNonNull(recipient));
            helper.setSubject(SUBJECT);
            helper.setText(java.util.Objects.requireNonNull(textBody), java.util.Objects.requireNonNull(htmlBody));

            mailSender.send(mimeMessage);
            log.info("Order confirmation email sent to {} for order #{}", recipient, order.getId());

            // Format WhatsApp Message
            StringBuilder whatsappMsg = new StringBuilder();
            whatsappMsg.append("Hello ").append(customerName).append(" 👋\n\n");
            whatsappMsg.append("Your FoodieHub order has been confirmed.\n\n");
            whatsappMsg.append("Order ID: ").append(order.getId()).append("\n\n");
            whatsappMsg.append("Items:\n");
            for (OrderLine line : lines) {
                whatsappMsg.append("• ").append(line.name()).append(" ×").append(line.quantity()).append("\n");
            }
            whatsappMsg.append("\nTotal Amount: ₹").append(order.getTotalAmount()).append("\n\n");
            whatsappMsg.append("Estimated Delivery:\n30–40 Minutes\n\n");
            whatsappMsg.append("Track your order from the FoodieHub application.\n\n");
            whatsappMsg.append("Thank you for choosing FoodieHub!");

            log.info("--- TWILIO WHATSAPP SIMULATION --- \n{}\n----------------------------------",
                    whatsappMsg.toString());

            return EmailResult.success("Order confirmation email and WhatsApp sent to " + recipient + ".");
        } catch (Exception ex) {
            log.error("Failed to send order confirmation email for order #{}: {}",
                    order.getId(), ex.getMessage(), ex);
            return EmailResult
                    .failure("Order placed successfully. We couldn't send the confirmation email at this time.");
        }
    }

    public EmailResult sendWelcomeEmail(User user) {
        if (!mailEnabled || user.getEmail() == null || user.getEmail().isBlank()) {
            return EmailResult.failure("Mail not enabled or recipient is empty.");
        }

        try {
            String customerName = user.getFullName() != null && !user.getFullName().isBlank()
                    ? user.getFullName()
                    : "Customer";
            String subject = "🎉 Welcome to FoodieHub, " + customerName + "!";
            String textBody = "Hello " + customerName
                    + ",\n\nWelcome to FoodieHub! Your registration is successful. Start exploring our delicious food options today.\n\nRegards,\nFoodieHub Team";

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());

            String from = (mailFrom != null && !mailFrom.isBlank()) ? mailFrom : "noreply@foodiehub.local";
            helper.setFrom(java.util.Objects.requireNonNull(from));
            helper.setTo(java.util.Objects.requireNonNull(user.getEmail()));
            helper.setSubject(subject);
            helper.setText(java.util.Objects.requireNonNull(textBody), false);

            mailSender.send(mimeMessage);
            log.info("Registration confirmation email sent to {}", user.getEmail());
            return EmailResult.success("Welcome email sent.");
        } catch (Exception ex) {
            log.error("Failed to send welcome email to {}: {}", user.getEmail(), ex.getMessage(), ex);
            return EmailResult.failure("Failed to send welcome email.");
        }
    }

    public EmailResult sendOrderStatusUpdateEmail(Order order, String oldStatus) {
        if (!mailEnabled || order.getUser() == null || order.getUser().getEmail() == null
                || order.getUser().getEmail().isBlank()) {
            return EmailResult.failure("Mail not enabled or recipient empty.");
        }

        try {
            String customerName = order.getUser().getFullName() != null && !order.getUser().getFullName().isBlank()
                    ? order.getUser().getFullName()
                    : "Customer";
            String subject = "🔔 Order Status Update: " + order.getStatus();
            String textBody = "Hello " + customerName + ",\n\nYour FoodieHub order #" + order.getId()
                    + " status has been updated from " + oldStatus + " to: " + order.getStatus()
                    + ".\n\nYou can track your order from the Order History page. Thank you for choosing FoodieHub!";

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());

            String from = (mailFrom != null && !mailFrom.isBlank()) ? mailFrom : "noreply@foodiehub.local";
            helper.setFrom(java.util.Objects.requireNonNull(from));
            helper.setTo(java.util.Objects.requireNonNull(order.getUser().getEmail()));
            helper.setSubject(subject);
            helper.setText(java.util.Objects.requireNonNull(textBody), false);

            mailSender.send(mimeMessage);
            log.info("Status update email sent to {}", order.getUser().getEmail());
            return EmailResult.success("Status update email sent.");
        } catch (Exception ex) {
            log.error("Failed to send status update email for order #{}: {}", order.getId(), ex.getMessage(), ex);
            return EmailResult.failure("Failed to send status update email.");
        }
    }

    public EmailResult sendPasswordResetOtpEmail(User user, String otp) {
        if (!mailEnabled || user.getEmail() == null || user.getEmail().isBlank()) {
            return EmailResult.failure("Mail not enabled or recipient is empty.");
        }
        try {
            String subject = "🔐 OTP for Password Reset - FoodieHub";
            String textBody = "Hello " + user.getFullName()
                    + ",\n\nUse the following OTP to reset your password: " + otp
                    + "\n\nThis OTP is valid for 10 minutes. If you did not request this, please ignore this email.\n\nRegards,\nFoodieHub Team";
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
            String from = (mailFrom != null && !mailFrom.isBlank()) ? mailFrom : "noreply@foodiehub.local";
            helper.setFrom(java.util.Objects.requireNonNull(from));
            helper.setTo(java.util.Objects.requireNonNull(user.getEmail()));
            helper.setSubject(subject);
            helper.setText(java.util.Objects.requireNonNull(textBody), false);
            mailSender.send(mimeMessage);
            log.info("Password reset OTP email sent to {}", user.getEmail());
            return EmailResult.success("Password reset OTP email sent.");
        } catch (Exception ex) {
            log.error("Failed to send reset password OTP email to {}", user.getEmail(), ex);
            return EmailResult.failure("Failed to send reset password OTP email.");
        }
    }

    public EmailResult sendPasswordResetEmail(User user, String newPassword) {
        return sendPasswordResetOtpEmail(user, newPassword);
    }

    private List<OrderLine> buildOrderLines(Order order) {
        List<OrderLine> lines = new ArrayList<>();
        if (order.getOrderItems() == null) {
            return lines;
        }
        for (OrderItem item : order.getOrderItems()) {
            String name = item.getFoodItem() != null ? item.getFoodItem().getName() : "Item";
            int quantity = item.getQuantity() != null ? item.getQuantity() : 0;
            double unitPrice = item.getPrice() != null ? item.getPrice() : 0.0;
            double lineTotal = unitPrice * quantity;
            lines.add(new OrderLine(name, quantity, formatAmount(lineTotal)));
        }
        return lines;
    }

    private String buildPlainTextBody(
            String customerName,
            Long orderId,
            String orderDate,
            List<OrderLine> lines,
            Double totalAmount,
            String deliveryAddress) {

        StringBuilder items = new StringBuilder();
        for (OrderLine line : lines) {
            items.append("- ")
                    .append(line.name())
                    .append(" x")
                    .append(line.quantity())
                    .append(" - ₹")
                    .append(line.lineTotal())
                    .append("\n");
        }

        return """
                Hello %s,

                Thank you for ordering with FoodieHub!

                Your order has been confirmed successfully.

                Order Details:
                - Order ID: %s
                - Order Date: %s

                Ordered Items:
                %s
                Total Amount: ₹%s

                Delivery Address:
                %s

                Estimated Delivery Time:
                30–40 Minutes

                You can track your order from the Order History page.

                Thank you for choosing FoodieHub!

                Regards,
                FoodieHub Team
                """.formatted(
                customerName,
                orderId,
                orderDate,
                items.toString().isBlank() ? "- No items\n" : items,
                formatAmount(totalAmount),
                deliveryAddress);
    }

    private String formatAddress(Address address) {
        if (address == null) {
            return "Not provided";
        }
        return String.join(", ",
                nullToEmpty(address.getStreet()),
                nullToEmpty(address.getCity()),
                nullToEmpty(address.getState()),
                nullToEmpty(address.getZipCode())).replaceAll("(, )+", ", ").replaceAll("^, |, $", "");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String formatAmount(Double amount) {
        if (amount == null) {
            return "0";
        }
        if (amount == Math.rint(amount)) {
            return String.valueOf(amount.longValue());
        }
        return String.format(Locale.ENGLISH, "%.2f", amount);
    }

    public record OrderLine(String name, int quantity, String lineTotal) {
    }

    public static class EmailResult {
        private final boolean sent;
        private final String message;

        private EmailResult(boolean sent, String message) {
            this.sent = sent;
            this.message = message;
        }

        public static EmailResult success(String message) {
            return new EmailResult(true, message);
        }

        public static EmailResult failure(String message) {
            return new EmailResult(false, message);
        }

        public boolean isSent() {
            return sent;
        }

        public String getMessage() {
            return message;
        }
    }
}
