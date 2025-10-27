package com.myitzone.dto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnquiryProcessRequest {
    private Long enquiryId;
    private Long repId;        // optional for approval
    private String action;     // "APPROVE" or "REJECT"
}
