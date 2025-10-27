package com.myitzone.dto;
import lombok.Data;

@Data
public class SubmodulePrintingDTO {
    private Long submoduleId;
    private String submoduleName; // optional but helpful
    private String prefix;
    private String digits;
    private String suffix;

    private String adminEmail;
    private String userEmail;
    private String adminContactNumber;
    private String userContactNumber;
}
