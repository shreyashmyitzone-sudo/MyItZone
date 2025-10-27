package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.AccountMasterRepository;
import com.myitzone.Repository.SubGroupRepository;
import com.myitzone.config.GstUtil;
import com.myitzone.dto.AccountGstDetailsDTO;
import com.myitzone.dto.AccountMasterDto;
import com.myitzone.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountMasterServiceImpl {

    private final AccountMasterRepository accountMasterRepository;
    private final SubGroupRepository subgroupRepository;

    @Transactional
    public AccountMaster createAccount(AccountMaster account) {

        // 1️⃣ Full address concatenation (null-safe)
        String fullAddress = String.join(", ",
                safe(account.getAddressLine1()),
                safe(account.getAddressLine2()),
                safe(account.getAddressLine3())
        );
        account.setFullAddress(fullAddress);

        // 2️⃣ GST stateName auto-fill
        if (account.getGstNumber() != null && account.getGstNumber().length() >= 2) {
            account.setStateName(GstUtil.getStateNameByGst(account.getGstNumber()));
        }

        // 3️⃣ Populate subgroup from DB if id is provided
        if (account.getSubgroup() != null && account.getSubgroup().getId() != null) {
            SubGroup subgroup = subgroupRepository.findById(account.getSubgroup().getId())
                    .orElseThrow(() -> new RuntimeException("Subgroup not found"));
            account.setSubgroup(subgroup);
        }

        // 4️⃣ Set account reference in contacts
        if (account.getContacts() != null) {
            for (AccountContact contact : account.getContacts()) {
                contact.setAccount(account);
            }
        }

        // 5️⃣ Set account reference in GST details
        if (account.getGstDetails() != null) {
            account.getGstDetails().setAccount(account);
        }

        // 6️⃣ Set account reference in settings
        if (account.getSettings() != null) {
            account.getSettings().setAccount(account);
        }

        // 7️⃣ Set new fields explicitly
        account.setConsigneeAddresses(account.getConsigneeAddresses());
        account.setSiteAddress(account.getSiteAddress());

        // 8️⃣ Save account
        return accountMasterRepository.save(account);
    }

    @Transactional
    public AccountMaster updateAccount(Long id, AccountMaster account) {
        // 1️⃣ Fetch existing account
        AccountMaster existing = accountMasterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // 2️⃣ Update simple fields
        existing.setAccountName(account.getAccountName());
        existing.setMsmeNumber(account.getMsmeNumber());
        existing.setGstNumber(account.getGstNumber());
        existing.setRegistered(account.isRegistered());
        existing.setAddressLine1(account.getAddressLine1());
        existing.setAddressLine2(account.getAddressLine2());
        existing.setAddressLine3(account.getAddressLine3());
        existing.setArea(account.getArea());
        existing.setCity(account.getCity());
        existing.setPincode(account.getPincode());
        existing.setCountry(account.getCountry());
        existing.setDistanceKm(account.getDistanceKm());
        existing.setOpeningBalance(account.getOpeningBalance());
        existing.setOpeningBalanceType(account.getOpeningBalanceType());
        existing.setCrDays(account.getCrDays());
        existing.setVendorCode(account.getVendorCode());
        existing.setAccountCode(account.getAccountCode());
        existing.setBankDetails(account.getBankDetails());
        existing.setAddType(account.getAddType());
        existing.setWebsite(account.getWebsite());
        existing.setDescription(account.getDescription());
        existing.setReferredBy(account.getReferredBy());
        existing.setMarketingExecutive(account.getMarketingExecutive());
        existing.setQrCodeExport(account.getQrCodeExport());
        existing.setFax(account.getFax());
        existing.setRemarks(account.getRemarks());
        existing.setEmail(account.getEmail());
        existing.setPhone1(account.getPhone1());
        existing.setPhone2(account.getPhone2());
        existing.setPhone3(account.getPhone3());
        existing.setPhone4(account.getPhone4());

        // 🔹 New fields
        existing.setConsigneeAddresses(account.getConsigneeAddresses());
        existing.setSiteAddress(account.getSiteAddress());

        // 3️⃣ Update full address
        existing.setFullAddress(
                safe(account.getAddressLine1()) + ", " +
                        safe(account.getAddressLine2()) + ", " +
                        safe(account.getAddressLine3())
        );

        // 4️⃣ GST state name auto-fill
        if (account.getGstNumber() != null && account.getGstNumber().length() >= 2) {
            existing.setStateName(GstUtil.getStateNameByGst(account.getGstNumber()));
        }

        // 5️⃣ Subgroup update
        if (account.getSubgroup() != null && account.getSubgroup().getId() != null) {
            SubGroup subgroup = subgroupRepository.findById(account.getSubgroup().getId())
                    .orElseThrow(() -> new RuntimeException("Subgroup not found"));
            existing.setSubgroup(subgroup);
        }

        // 6️⃣ Contacts
        if (account.getContacts() != null) {
            existing.getContacts().clear();
            for (AccountContact contact : account.getContacts()) {
                contact.setAccount(existing);
                existing.getContacts().add(contact);
            }
        }

        // 7️⃣ Settings
        if (account.getSettings() != null) {
            if (existing.getSettings() == null) {
                existing.setSettings(account.getSettings());
                existing.getSettings().setAccount(existing);
            } else {
                AccountSettings settings = existing.getSettings();
                AccountSettings newSettings = account.getSettings();

                settings.setCreditLimit(newSettings.getCreditLimit());
                settings.setHideInList(newSettings.isHideInList());
                settings.setLockInvoice(newSettings.isLockInvoice());
                settings.setLockChallan(newSettings.isLockChallan());
                settings.setLockQuotation(newSettings.isLockQuotation());
                settings.setCrDaysLocking(newSettings.getCrDaysLocking());
                settings.setManagedBy(newSettings.getManagedBy());
                settings.setCommissionPercent(newSettings.getCommissionPercent());
                settings.setPrintingFileName(newSettings.getPrintingFileName());
                settings.setWhatsappReminder(newSettings.isWhatsappReminder());
                settings.setScheduleReminderDaysBefore(newSettings.getScheduleReminderDaysBefore());
            }
        }

        // 8️⃣ GST Details
        if (account.getGstDetails() != null) {
            if (existing.getGstDetails() == null) {
                existing.setGstDetails(account.getGstDetails());
                existing.getGstDetails().setAccount(existing);
            } else {
                AccountGstDetails gst = existing.getGstDetails();
                AccountGstDetails newGst = account.getGstDetails();

                gst.setArnNumber(newGst.getArnNumber());
                gst.setEffectiveFrom(newGst.getEffectiveFrom());
                gst.setItPanNo(newGst.getItPanNo());
                gst.setGstType(newGst.getGstType());
            }
        }

        // 9️⃣ Save updated account
        return accountMasterRepository.save(existing);
    }

    public AccountMaster getAccountById(Long id) {
        return accountMasterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public List<AccountMaster> getAllAccounts() {
        return accountMasterRepository.findAll();
    }

    @Transactional
    public String deleteAccount(Long id) {
        return accountMasterRepository.findById(id)
                .map(account -> {
                    accountMasterRepository.delete(account);
                    return "Account deleted successfully";
                })
                .orElse("Account with ID " + id + " does not exist");
    }

    public AccountMasterDto convertToDTO(AccountMaster account) {
        AccountGstDetailsDTO gstDto = null;
        if (account.getGstDetails() != null) {
            AccountGstDetails gst = account.getGstDetails();
            gstDto = new AccountGstDetailsDTO(
                    gst.getId(),
                    gst.getGstType() != null ? gst.getGstType().getId() : null,
                    gst.getGstType() != null ? gst.getGstType().getName() : null, // ← name will now appear
                    gst.getArnNumber(),
                    gst.getEffectiveFrom(),
                    gst.getItPanNo()
            );
        }

        return new AccountMasterDto(
                account.getId(),
                account.getAccountName(),
                account.getSubgroup() != null ? account.getSubgroup().getId() : null,
                account.getSubgroup() != null ? account.getSubgroup().getName() : null,
                account.getMsmeNumber(),
                account.getGstNumber(),
                account.isRegistered(),
                account.getAddressLine1(),
                account.getAddressLine2(),
                account.getAddressLine3(),
                account.getFullAddress(),
                account.getArea(),
                account.getCity(),
                account.getStateName(),
                account.getPincode(),
                account.getCountry(),
                account.getDistanceKm(),
                account.getOpeningBalance(),
                account.getOpeningBalanceType(),
                account.getCrDays(),
                account.getVendorCode(),
                account.getAccountCode(),
                account.getBankDetails(),
                account.getAddType(),
                account.getWebsite(),
                account.getDescription(),
                account.getReferredBy(),
                account.getMarketingExecutive(),
                account.getQrCodeExport(),
                account.getFax(),
                account.getRemarks(),
                account.getEmail(),
                account.getPhone1(),
                account.getPhone2(),
                account.getPhone3(),
                account.getPhone4(),
                account.getContacts(),
                account.getSettings(),
                gstDto,
                account.getConsigneeAddresses(),
                account.getSiteAddress()
        );
    }
    // Helper method to safely handle null strings
    private String safe(String value) {
        return value != null ? value : "";
    }
}