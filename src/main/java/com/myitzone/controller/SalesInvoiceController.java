package com.myitzone.controller;

import com.myitzone.Service.ServiceImpl.SalesInvoiceServiceImpl;
import com.myitzone.dto.SalesInvoiceDto;
import com.myitzone.dto.SalesInvoiceSimpleResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/sales-invoice")
@RequiredArgsConstructor
public class SalesInvoiceController {

    private final SalesInvoiceServiceImpl invoiceService;

    // ✅ Create a new invoice
    @PostMapping
    public ResponseEntity<SalesInvoiceSimpleResponseDto> createInvoice(
            @Valid @RequestBody SalesInvoiceDto invoiceDto) {

        SalesInvoiceSimpleResponseDto savedInvoice = invoiceService.createInvoice(invoiceDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedInvoice);
    }

//    // ✅ Get all invoices (optional if needed)
//    @GetMapping
//    public ResponseEntity<List<SalesInvoiceSimpleResponseDto>> getAllInvoices() {
//        List<SalesInvoiceSimpleResponseDto> invoices = invoiceService.getAllInvoices()
//                .stream()
//                .map(invoiceService::mapToSimpleDto) // Map each entity to simple DTO
//                .toList();
//
//        return ResponseEntity.ok(invoices);
//    }
//
//    // ✅ Get a single invoice by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<SalesInvoiceSimpleResponseDto> getInvoiceById(@PathVariable Long id) {
//        SalesInvoiceSimpleResponseDto invoice = invoiceService.getInvoiceById(id);
//        return ResponseEntity.ok(invoice);
//    }
//
//    // ✅ Optional: Delete invoice
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
//        invoiceService.deleteInvoice(id);
//        return ResponseEntity.noContent().build();
//    }
}
