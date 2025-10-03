package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.Payments;
import io.bootify.ecommerce.model.PaymentsDTO;
import io.bootify.ecommerce.repos.PaymentsRepository;
import io.bootify.ecommerce.util.NotFoundException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class PaymentsService {

    private final PaymentsRepository paymentsRepository;

    public PaymentsService(final PaymentsRepository paymentsRepository) {
        this.paymentsRepository = paymentsRepository;
    }

    public List<PaymentsDTO> findAll() {
        final List<Payments> paymentses = paymentsRepository.findAll(Sort.by("paymentId"));
        return paymentses.stream()
                .map(payments -> mapToDTO(payments, new PaymentsDTO()))
                .toList();
    }

    public PaymentsDTO get(final Long paymentId) {
        return paymentsRepository.findById(paymentId)
                .map(payments -> mapToDTO(payments, new PaymentsDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final PaymentsDTO paymentsDTO) {
        final Payments payments = new Payments();
        mapToEntity(paymentsDTO, payments);
        return paymentsRepository.save(payments).getPaymentId();
    }

    public void update(final Long paymentId, final PaymentsDTO paymentsDTO) {
        final Payments payments = paymentsRepository.findById(paymentId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(paymentsDTO, payments);
        paymentsRepository.save(payments);
    }

    public void delete(final Long paymentId) {
        final Payments payments = paymentsRepository.findById(paymentId)
                .orElseThrow(NotFoundException::new);
        paymentsRepository.delete(payments);
    }

    private PaymentsDTO mapToDTO(final Payments payments, final PaymentsDTO paymentsDTO) {
        paymentsDTO.setPaymentId(payments.getPaymentId());
        paymentsDTO.setPaymentMethod(payments.getPaymentMethod());
        paymentsDTO.setPaymentStatus(payments.getPaymentStatus());
        paymentsDTO.setTransactionId(payments.getTransactionId());
        paymentsDTO.setPaidAt(payments.getPaidAt());
        return paymentsDTO;
    }

    private Payments mapToEntity(final PaymentsDTO paymentsDTO, final Payments payments) {
        payments.setPaymentMethod(paymentsDTO.getPaymentMethod());
        payments.setPaymentStatus(paymentsDTO.getPaymentStatus());
        payments.setTransactionId(paymentsDTO.getTransactionId());
        payments.setPaidAt(paymentsDTO.getPaidAt());
        return payments;
    }

}
