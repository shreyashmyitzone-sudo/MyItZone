//package com.myitzone.Service;
//
//import com.myitzone.dto.UserRequest;
//import com.myitzone.dto.UserResponse;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//
//import java.util.List;
//import java.util.Map;
//
//public interface SuperAdminTwoService {
//
////    void restrictCompanyAdminRights(Map<String, Map<String, Boolean>> rights);
//
//    UserResponse createUserAsSA2(UserRequest request);
//
//    UserResponse updateUserAsSA2(Long userId, UserRequest request);
//
//    void deleteUserAsSA2(Long userId);
//
//
//    Page<UserResponse> getAllUsers(Pageable pageable);
//    UserResponse getUserById(Long userId);
//
//    // ------------------ Restrict User Module/Submodule Rights ------------------
//    void restrictUserRights(Long userId, Map<String, Map<String, Map<String, Boolean>>> rights);
//}
