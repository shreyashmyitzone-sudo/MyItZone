package com.myitzone.dto;

import lombok.Data;

import java.util.List;

@Data
public class PackageSelection {
    private Long packageId;
    private String packageName;
    private List<Long> featureIds;
}