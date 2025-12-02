package com.edube.backend.service;

import com.edube.backend.dto.PaymentDto;
import com.edube.backend.enums.PaymentStatus;
import com.edube.backend.enums.TransactionTypes;
import com.edube.backend.exception.InvalidPaymentException;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.model.Course;
import com.edube.backend.model.Enrollment;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Payment;
import com.edube.backend.repository.CourseRepository;
import com.edube.backend.repository.LearnerRepository;
import com.edube.backend.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentProcessingService {
    private final PaymentRepository paymentRepository;
    private final LearnerService learnerService;
    private final EnrollmentService enrollmentService;
    private final CourseRepository courseRepository;
    private final LearnerRepository learnerRepository;

    @Transactional
    public PaymentDto processCreditPayment(Integer paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        if (payment.getStatus() != PaymentStatus.pending) {
            throw new InvalidPaymentException("Cannot process payment that is not in pending state");
        }

        if (payment.getCourse() == null) {
            throw new InvalidPaymentException("Cannot process credit payment without a course");
        }

        Learner learner = payment.getLearner();
        Course course = payment.getCourse();

        learnerService.adjustCreditWithLog(
                learner.getId(),
                payment.getAmount(),
                TransactionTypes.spend,
                "Payment for course: " + course.getTitle()
        );

        payment.setStatus(PaymentStatus.completed);
        payment.setPaymentMethod("credit");

        Payment updatedPayment = paymentRepository.save(payment);

        Enrollment enrollment = enrollmentService.createIfNotExists(
                course.getId(),
                learner.getId(),
                payment.getAmount()
        );

        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setId(updatedPayment.getId());
        paymentDto.setLearnerId(updatedPayment.getLearner().getId());
        paymentDto.setCourseId(updatedPayment.getCourse().getId());
        paymentDto.setAmount(updatedPayment.getAmount());
        paymentDto.setStatus(updatedPayment.getStatus());
        paymentDto.setPaymentMethod(updatedPayment.getPaymentMethod());
        paymentDto.setCurrency(updatedPayment.getCurrency());
        paymentDto.setCreatedAt(updatedPayment.getCreatedAt());

        return paymentDto;
    }
}