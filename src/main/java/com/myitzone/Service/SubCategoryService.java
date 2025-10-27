//package com.myitzone.Service;
//import com.myitzone.entity.SubCategory;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//
//import java.util.List;
//
//public interface SubCategoryService {
//    SubCategory createSubCategory(String username, String mainModuleName, String subModuleName, Long categoryId, String subCategoryName);
//    SubCategory updateSubCategory(
//            String username,
//            String mainModuleName,
//            String subModuleName,
//            Long subCategoryId,
//            String newName,
//            Long newCategoryId
//    );
//    void deleteSubCategory(String username, String mainModuleName, String subModuleName, Long subCategoryId);
//    Page<SubCategory> getSubCategories(Long categoryId, Pageable pageable, String search);
//    SubCategory getSubCategoryById(Long subCategoryId);
//}
