package com.edube.backend.controller;

import com.edube.backend.enums.PaymentStatus;
import com.edube.backend.model.Course;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Payment;
import com.edube.backend.repository.CourseRepository;
import com.edube.backend.repository.LearnerRepository;
import com.edube.backend.repository.PaymentRepository;
import com.edube.backend.service.EnrollmentService;
import com.edube.backend.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/payos")
@RequiredArgsConstructor
public class PayOSController {

    private static final Logger logger = LoggerFactory.getLogger(PayOSController.class);

    private final PayOS payOS;
    private final PaymentRepository paymentRepository;
    private final LearnerRepository learnerRepository;
    private final EnrollmentService enrollmentService;
    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;
    private final CourseRepository courseRepository;

    @Getter @Setter
    public static class CreatePaymentRequest { private Integer courseId; }

    @PostMapping("/create-payment-link")
//    @PreAuthorize("hasAuthority('LEARNER')")
    public ResponseEntity<?> createPaymentLink(@RequestBody CreatePaymentRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            Learner learner = learnerRepository.findByUser_Username(username)
                    .orElseThrow(() -> new RuntimeException("Learner not found: " + username));

            Course course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found with id: " + request.getCourseId()));
            long amount = course.getPrice().longValue();

            if (amount <= 0) {
                // Trả về lỗi nếu ai đó cố gắng tạo link thanh toán cho khóa học miễn phí
                return ResponseEntity.badRequest().body("This course is free. Please use the free enrollment endpoint.");
            }

            long orderCode = System.currentTimeMillis();
            String description = "Thanh toan #" + orderCode;
            String returnUrl = "https://edube-sigma.vercel.app/learner/payment-success";
            String cancelUrl = "https://edube-sigma.vercel.app/learner/payment-failed";

            CreatePaymentLinkRequest paymentData = CreatePaymentLinkRequest.builder()
                    .orderCode(orderCode)
                    .description(description)
                    .amount(amount)
                    .returnUrl(returnUrl)
                    .cancelUrl(cancelUrl)
                    .build();

            CreatePaymentLinkResponse data = payOS.paymentRequests().create(paymentData);

            Payment payment = new Payment();
            payment.setLearner(learner);
            payment.setCourse(course);
            payment.setAmount(BigDecimal.valueOf(amount));
            payment.setStatus(PaymentStatus.pending);
            payment.setPaymentMethod("PAYOS");
            payment.setExternalReference(String.valueOf(orderCode));
            payment.setCheckoutUrl(data.getCheckoutUrl());
            paymentRepository.save(payment);

            return ResponseEntity.ok(data);
        } catch (Exception e) {
            logger.error("Failed to create PayOS payment link", e);
            return ResponseEntity.internalServerError().body("Failed to create payment link: " + e.getMessage());
        }
    }

    // ... (phần handleWebhook giữ nguyên)
    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String rawJson) {
        try {
            logger.info("Received PayOS Webhook: {}", rawJson);
            WebhookData payload = objectMapper.readValue(rawJson, WebhookData.class);

            if (payload == null || payload.getData() == null || payload.getData().getOrderCode() == null) {
                logger.warn("Invalid webhook payload received.");
                return ResponseEntity.badRequest().body("Invalid payload");
            }

            String orderCodeStr = String.valueOf(payload.getData().getOrderCode());
            Payment payment = paymentRepository.findByExternalReference(orderCodeStr).orElse(null);

            if (payment == null) {
                logger.warn("Webhook ignored: Payment not found for orderCode {}", orderCodeStr);
                return ResponseEntity.ok("Webhook ignored: Payment not found");
            }

            //--- START: SỬA LỖI LOGIC WEBHOOK ---
            // Lấy mã code từ PayOS. JSON thực tế dùng 'code' (trong 'data') thay vì 'status'.
            String payosCode = payload.getData().getCode();

            // "00" là mã chuẩn cho "Thành công"
            if ("00".equals(payosCode)) {

                // Kiểm tra xem đã xử lý chưa, tránh xử lý 2 lần
                if (payment.getStatus() == PaymentStatus.completed) {
                    logger.info("Webhook ignored: Payment for orderCode {} already completed.", orderCodeStr);
                    return ResponseEntity.ok("Webhook ignored: Already completed");
                }

                // Gọi service để xử lý (service này sẽ set 'completed' và tạo enrollment)
                paymentService.processPayment(payment.getId());
                logger.info("Webhook processed successfully for orderCode {}", orderCodeStr);
                return ResponseEntity.ok("Webhook processed successfully");

            } else {
                // Xử lý các trường hợp còn lại (FAILED, CANCELLED, hoặc mã lỗi khác)
                if (payment.getStatus() == PaymentStatus.pending) {
                    payment.setStatus(PaymentStatus.failed);
                    paymentRepository.save(payment);
                    logger.warn("Webhook: Payment failed or was not successful. Received code: {}", payosCode);
                    return ResponseEntity.ok("Webhook: Payment failed/cancelled");
                }
                logger.warn("Webhook: Received non-success code '{}' for already processed orderCode {}", payosCode, orderCodeStr);
                return ResponseEntity.ok("Webhook ignored: Already processed");
            }
            //--- END: SỬA LỖI LOGIC WEBHOOK ---

        } catch (Exception e) {
            logger.error("Error processing PayOS webhook", e);
            return ResponseEntity.internalServerError().body("Error processing webhook");
        }
    }

    @Getter @Setter private static class WebhookData { private WebhookPayload data; }

    //--- START: SỬA LỖI PAYLOAD ---
    // Thêm trường 'code' vào Payload để map JSON cho chính xác
    @Getter @Setter private static class WebhookPayload {
        private Long orderCode;
        private String status; // Vẫn giữ lại, phòng trường hợp PayOS gửi nó ở webhook khác
        private String code;   // Thêm trường này để nhận mã "00"
    }
    //--- END: SỬA LỖI PAYLOAD ---
}
