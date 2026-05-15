package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IPrescriptionDetailDal;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import com.fa.training.medreminder.repository.contract.IPrescriptionDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PrescriptionDetailDalImpl implements IPrescriptionDetailDal {

    private final IPrescriptionDetailRepository prescriptionDetailRepository;

    @Override
    public PrescriptionDetail save(PrescriptionDetail prescriptionDetail) {
        return prescriptionDetailRepository.save(prescriptionDetail);
    }

    @Override
    public Optional<PrescriptionDetail> findById(Long id) {
        return prescriptionDetailRepository.findById(id);
    }

    @Override
    public List<PrescriptionDetail> findByPrescriptionId(Long prescriptionId) {
        return prescriptionDetailRepository.findByPrescriptionId(prescriptionId);
    }

    @Override
    public void deleteByPrescriptionId(Long prescriptionId) {
        prescriptionDetailRepository.deleteByPrescriptionId(prescriptionId);
    }
}
