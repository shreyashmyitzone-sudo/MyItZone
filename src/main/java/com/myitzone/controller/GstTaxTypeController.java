package com.myitzone.controller;
import com.myitzone.Service.ServiceImpl.GstTaxTypeServiceImpl;
import com.myitzone.entity.GstTaxType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gst-types")
@RequiredArgsConstructor
public class GstTaxTypeController {

    private final GstTaxTypeServiceImpl gstTaxTypeService;

    @PostMapping
    public ResponseEntity<GstTaxType> createOrUpdate(@RequestBody GstTaxType gstTaxType) {
        return ResponseEntity.ok(gstTaxTypeService.createOrUpdate(gstTaxType));
    }

    @GetMapping
    public ResponseEntity<List<GstTaxType>> getAll() {
        return ResponseEntity.ok(gstTaxTypeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GstTaxType> getById(@PathVariable Long id) {
        return ResponseEntity.ok(gstTaxTypeService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        gstTaxTypeService.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }
}
