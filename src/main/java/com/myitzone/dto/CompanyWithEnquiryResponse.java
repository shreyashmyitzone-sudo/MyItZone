package com.myitzone.dto;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyWithEnquiryResponse {

    private Long id;
    private String name;
    private String address;
    private String urlSlug;
    private String createdBy;
    private boolean active;
    private String contact;

    // Enquiry info
    private RepresentativeDto representative;
    private List<String> packageNames;
    private List<String> subModuleNames;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepresentativeDto {
        private Long id;
        private String name;
    }
}
