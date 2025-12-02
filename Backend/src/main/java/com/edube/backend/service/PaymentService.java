package com.edube.backend.service;

import com.edube.backend.dto.PaymentDto;
import com.edube.backend.enums.PaymentStatus;
import com.edube.backend.exception.ResourceNotFoundException;
import com.edube.backend.model.Course;
import com.edube.backend.model.Learner;
import com.edube.backend.model.Membership;
import com.edube.backend.model.Payment;
import com.edube.backend.repository.CourseRepository;
import com.edube.backend.repository.LearnerRepository;
import com.edube.backend.repository.MembershipRepository;
import com.edube.backend.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final LearnerRepository learnerRepository;
    private final CourseRepository courseRepository;
    private final MembershipRepository membershipRepository;
    private final EnrollmentService enrollmentService;

    public PaymentDto createPayment(PaymentDto paymentDto) {
        Learner learner = learnerRepository.findById(paymentDto.getLearnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id: " + paymentDto.getLearnerId()));

        Payment payment = new Payment();
        payment.setLearner(learner);
        payment.setAmount(paymentDto.getAmount());
        payment.setCurrency(paymentDto.getCurrency() != null ? paymentDto.getCurrency() : "VND");
        payment.setPaymentMethod(paymentDto.getPaymentMethod());
        payment.setStatus(paymentDto.getStatus() != null ? paymentDto.getStatus() : PaymentStatus.pending);

        if (paymentDto.getCourseId() != null) {
            Course course = courseRepository.findById(paymentDto.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + paymentDto.getCourseId()));
            payment.setCourse(course);
        }

        if (paymentDto.getMembershipId() != null) {
            Membership membership = membershipRepository.findById(paymentDto.getMembershipId())
                    .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + paymentDto.getMembershipId()));
            payment.setMembership(membership);
        }

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDto(savedPayment);
    }

    @Transactional(readOnly = true)
    public PaymentDto getPayment(Integer id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return convertToDto(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentDto> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    public PaymentDto updatePaymentStatus(Integer id, PaymentStatus status) {
        Payment existingPayment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));

        existingPayment.setStatus(status);

        Payment updatedPayment = paymentRepository.save(existingPayment);
        return convertToDto(updatedPayment);
    }

    public void deletePayment(Integer id) {
        if (!paymentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Payment not found with id: " + id);
        }
        paymentRepository.deleteById(id);
    }

    private PaymentDto convertToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setLearnerId(payment.getLearner().getId());

        if (payment.getCourse() != null) {
            dto.setCourseId(payment.getCourse().getId());
        }

        if (payment.getMembership() != null) {
            dto.setMembershipId(payment.getMembership().getId());
        }

        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus());
        dto.setCreatedAt(payment.getCreatedAt());

        return dto;
    }

    public PaymentDto processPayment(Integer id) {

        //--- START: SỬA LỖI ---
        // Thay vì dùng findById(), dùng phương thức mới để lấy đủ 'learner' và 'course'
        Payment payment = paymentRepository.findWithLearnerAndCourseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        //--- END: SỬA LỖI ---

        // Logic xử lý (giữ nguyên logic bạn đã sửa trước đó)
        if (payment.getStatus() != PaymentStatus.completed) {
            payment.setStatus(PaymentStatus.completed);

            if (payment.getCourse() != null) {
                enrollmentService.createEnrollmentFromPayment(payment);
            }

            if (payment.getMembership() != null) {
                // Handle membership logic here if needed
            }

            Payment updatedPayment = paymentRepository.save(payment);
            return convertToDto(updatedPayment);
        }

        return convertToDto(payment);
    }

    public PaymentDto updatePayment(PaymentDto paymentDto) {
        Payment payment = paymentRepository.findById(paymentDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setPaymentMethod(paymentDto.getPaymentMethod());
        payment.setExternalReference(paymentDto.getExternalReference());

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDto(savedPayment);
    }
}