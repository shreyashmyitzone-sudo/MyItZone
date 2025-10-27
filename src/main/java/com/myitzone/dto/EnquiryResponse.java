package com.myitzone.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnquiryResponse {

    private RepresentativeInfo representative;
    private List<String> packageNames;
    private List<String> moduleNames;
    private List<String> subModuleNames;
    private String companyName;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepresentativeInfo {
        private Long id;
        private String name;
    }
}
