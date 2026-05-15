package com.fa.training.medreminder.dal.contract;

import com.fa.training.medreminder.entity.PrescriptionDetail;

import java.util.List;
import java.util.Optional;

public interface IPrescriptionDetailDal {

    PrescriptionDetail save(PrescriptionDetail prescriptionDetail);

    Optional<PrescriptionDetail> findById(Long id);

    List<PrescriptionDetail> findByPrescriptionId(Long prescriptionId);

    void deleteByPrescriptionId(Long prescriptionId);
}
