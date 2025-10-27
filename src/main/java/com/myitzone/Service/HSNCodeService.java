//package com.myitzone.Service;
//import com.myitzone.dto.HSNCodeResponse;
//import com.myitzone.entity.HSNCode;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.web.multipart.MultipartFile;
//
//public interface HSNCodeService {
//
//    HSNCodeResponse createHSNCode(String username, HSNCode hsnCode, String gstTaxName);
//
//    HSNCodeResponse updateHSNCode(String username, Long id, HSNCode updatedHSN);
//
//    void deleteHSNCode(String username, Long id);
//
//    Page<HSNCodeResponse> getAllHSNCodes(String search, Pageable pageable);
//
//    HSNCodeResponse getHSNCodeById(Long id);
//
//    void uploadHSNCodePdf(String username, MultipartFile file);
//
//    void uploadHSNCodeExcel(String username, MultipartFile file);
//}
