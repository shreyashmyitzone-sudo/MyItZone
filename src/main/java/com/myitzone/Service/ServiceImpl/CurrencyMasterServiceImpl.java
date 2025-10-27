package com.myitzone.Service.ServiceImpl;
import com.myitzone.Repository.CurrencyMasterRepository;
import com.myitzone.entity.CurrencyMaster;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CurrencyMasterServiceImpl {

    private final CurrencyMasterRepository currencyRepo;

    public CurrencyMaster saveCurrency(CurrencyMaster currency) {
        return currencyRepo.save(currency);
    }

    public List<CurrencyMaster> getAllCurrencies() {
        return currencyRepo.findAll();
    }

    public CurrencyMaster updateCurrency(Long id, CurrencyMaster updatedCurrency) {
        CurrencyMaster existing = currencyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Currency not found with id: " + id));

        existing.setName(updatedCurrency.getName());
        existing.setSymbol(updatedCurrency.getSymbol());
        existing.setDescription(updatedCurrency.getDescription());

        return currencyRepo.save(existing);
    }

    public void deleteCurrency(Long id) {
        if (!currencyRepo.existsById(id)) {
            throw new RuntimeException("Currency not found with id: " + id);
        }
        currencyRepo.deleteById(id);
    }
}
