//package com.myitzone.Service;
//
//import com.myitzone.dto.GroupResponseDto;
//import com.myitzone.entity.AppGroup;
//import com.myitzone.entity.SubGroup;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//
//import java.util.List;
//
//public interface GroupService {
//
//    // ---------------- GROUP CRUD ----------------
//    AppGroup createGroup(String username, String mainModuleName, String subModuleName, String groupName);
//    AppGroup updateGroup(String username, String mainModuleName, String subModuleName, Long groupId, String newName);
//    void deleteGroup(String username, Long groupId);
//    Page<GroupResponseDto> getAllGroups(String username, Pageable pageable, String search);
//    AppGroup getGroupById(Long groupId);
//
//
//    List<String> getUserAllowedModules(String username, String action);
//}
