package com.myitzone.Service.ServiceImpl;
import com.myitzone.Repository.GstTaxTypeRepository;
import com.myitzone.entity.GstTaxType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GstTaxTypeServiceImpl {

    private final GstTaxTypeRepository gstTaxTypeRepository;

    public GstTaxType createOrUpdate(GstTaxType gstTaxType) {
        return gstTaxTypeRepository.save(gstTaxType);
    }

    public List<GstTaxType> getAll() {
        return gstTaxTypeRepository.findAll();
    }

    public void delete(Long id) {
        gstTaxTypeRepository.deleteById(id);
    }

    public GstTaxType getById(Long id) {
        return gstTaxTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("GST Tax Type not found"));
    }
}
