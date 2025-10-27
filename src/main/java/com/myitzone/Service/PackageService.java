package com.myitzone.Service;
import com.myitzone.dto.PackageRequest;
import com.myitzone.entity.AppPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PackageService {
    String createPackage(PackageRequest req);
    Page<AppPackage> getAllPackages(Pageable pageable);
    String editPackage(Long packageId, PackageRequest req);
}
