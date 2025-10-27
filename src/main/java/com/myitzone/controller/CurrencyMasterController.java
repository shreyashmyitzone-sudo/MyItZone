package com.myitzone.controller;
import com.myitzone.Service.ServiceImpl.CurrencyMasterServiceImpl;
import com.myitzone.entity.CurrencyMaster;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currency")
@RequiredArgsConstructor
public class CurrencyMasterController {

    private final CurrencyMasterServiceImpl currencyService;

    @PostMapping("/create")
    public CurrencyMaster createCurrency(@RequestBody CurrencyMaster currency) {
        return currencyService.saveCurrency(currency);
    }

    @GetMapping("/all")
    public List<CurrencyMaster> getAllCurrencies() {
        return currencyService.getAllCurrencies();
    }

    // ✅ UPDATE
    @PutMapping("/update/{id}")
    public CurrencyMaster updateCurrency(@PathVariable Long id, @RequestBody CurrencyMaster updatedCurrency) {
        return currencyService.updateCurrency(id, updatedCurrency);
    }

    // ✅ DELETE
    @DeleteMapping("/delete/{id}")
    public String deleteCurrency(@PathVariable Long id) {
        currencyService.deleteCurrency(id);
        return "Currency deleted successfully with ID: " + id;
    }
}