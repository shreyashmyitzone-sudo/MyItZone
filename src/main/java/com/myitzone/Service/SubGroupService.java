//package com.myitzone.Service;
//
//import com.myitzone.dto.ApiResponse;
//import com.myitzone.entity.AppGroup;
//import com.myitzone.entity.SubGroup;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//
//public interface SubGroupService {
//
//    // ---------------- GET ALL SUBGROUPS ----------------
////    Page<SubGroup> getSubGroups(String username, Long groupId, Pageable pageable);
//
//    // ---------------- CREATE SUBGROUP ----------------
//    ApiResponse<SubGroup> createSubGroup(String username, Long groupId, String moduleName, String subGroupName);
//
//    // ---------------- UPDATE SUBGROUP ----------------
//    SubGroup updateSubGroup(String username, Long subGroupId, String newName);
//
//    // ---------------- DELETE SUBGROUP ----------------
//    void deleteSubGroup(String username, Long subGroupId);
//
//
//    Page<SubGroup> getSubGroups(Long groupId, Pageable pageable, String search);
//}
