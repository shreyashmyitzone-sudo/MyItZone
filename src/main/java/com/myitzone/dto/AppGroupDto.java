package com.myitzone.dto;

public class AppGroupDto {
    private Long id;
    private String name;
    private String subModuleName;

    public AppGroupDto(Long id, String name, String subModuleName) {
        this.id = id;
        this.name = name;
        this.subModuleName = subModuleName;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSubModuleName() { return subModuleName; }
}
