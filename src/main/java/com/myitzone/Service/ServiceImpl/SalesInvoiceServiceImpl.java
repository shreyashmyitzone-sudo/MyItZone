package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.config.GstUtil;
import com.myitzone.dto.*;
import com.myitzone.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SalesInvoiceServiceImpl {

    private final SalesInvoiceRepository invoiceRepo;
    private final BranchRepository branchRepo;
    private final ProductRepository productRepo;
    private final OtherAccountRepository otherAccountRepo;
    private final AccountMasterRepository accountMasterRepository;
    private final GstTaxMasterRepository gstTaxMasterRepository;

    @Transactional
    public SalesInvoiceSimpleResponseDto createInvoice(SalesInvoiceDto dto) {

        // 1️⃣ Fetch Branch
        Branch branch = branchRepo.findById(dto.getBranchId())
                .orElseThrow(() -> new RuntimeException("Branch not found"));

        // 2️⃣ Fetch Buyer & Consignee
        AccountMaster buyer = accountMasterRepository.findById(dto.getBuyerId())
                .orElseThrow(() -> new RuntimeException("Buyer not found"));
        AccountMaster consignee = accountMasterRepository.findById(dto.getConsigneeId())
                .orElseThrow(() -> new RuntimeException("Consignee not found"));

        // 3️⃣ Set GST details
        dto.setBuyerGstNumber(buyer.getGstNumber());
        dto.setBranchGstNumber(branch.getGstinNo());

        // 4️⃣ Calculate applied taxes for items
        dto = calculateInvoiceTaxes(dto);

        // 5️⃣ Build SalesInvoice entity
        SalesInvoice invoice = SalesInvoice.builder()
                .branch(branch)
                .invoiceNumber(generateInvoiceNumber(branch))
                .invoiceDate(dto.getInvoiceDate() != null ? dto.getInvoiceDate() : LocalDate.now())
                .buyer(buyer)
                .consignee(consignee)
                .referenceNumber(dto.getReferenceNumber())
                .paymentTerms(dto.getPaymentTerms())
                .challanNo(dto.getChallanNo())
                .challanDate(dto.getChallanDate() != null ? dto.getChallanDate() : LocalDate.now())
                .orderNo(dto.getOrderNo())
                .orderDate(dto.getOrderDate() != null ? dto.getOrderDate() : LocalDate.now())
                .vehicleNumber(dto.getVehicleNumber())
                .dispatchThrough(dto.getDispatchThrough())
                .kindAttention(dto.getKindAttention())
                .creditDays(dto.getCreditDays())
                .siteAddress(dto.getSiteAddress())
                .build();

        // 6️⃣ Map invoice items
        List<SalesInvoiceItem> items = (dto.getItems() != null ? dto.getItems() : List.<SalesInvoiceItemDto>of())
                .stream()
                .map(itemDto -> mapInvoiceItem(itemDto, invoice))
                .collect(Collectors.toList());

        // 7️⃣ Map other charges
        List<SalesInvoiceOtherCharge> otherCharges = (dto.getOtherCharges() != null ? dto.getOtherCharges() : List.<SalesInvoiceOtherChargeDto>of())
                .stream()
                .map(chDto -> mapOtherCharge(chDto, invoice))
                .collect(Collectors.toList());

        invoice.setItems(items);
        invoice.setOtherCharges(otherCharges);

        // 8️⃣ Calculate totals
        BigDecimal totalBeforeTax = items.stream()
                .map(i -> BigDecimal.valueOf(i.getAmountBeforeTax()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(otherCharges.stream()
                        .map(c -> BigDecimal.valueOf(c.getAmount()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add));

        BigDecimal totalTax = items.stream()
                .map(i -> BigDecimal.valueOf(i.getTaxAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(otherCharges.stream()
                        .map(c -> BigDecimal.valueOf(c.getTaxAmount()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add));

        invoice.setAmountBeforeTax(totalBeforeTax.doubleValue());
        invoice.setTaxAmount(totalTax.doubleValue());
        invoice.setTotalAmount(totalBeforeTax.add(totalTax).doubleValue());

        // 9️⃣ Save invoice
        SalesInvoice savedInvoice = invoiceRepo.save(invoice);

        // 🔟 Update last invoice number in branch
        String lastNum = savedInvoice.getInvoiceNumber().replaceAll("\\D+", "");
        branch.setLastSalesInvoiceNumber(lastNum.isEmpty() ? "0" : lastNum);
        branchRepo.save(branch);

        // 1️⃣1️⃣ Return simplified response
        return mapToSimpleDto(savedInvoice);
    }

    // ===== Helper Methods =====

    private SalesInvoiceItem mapInvoiceItem(SalesInvoiceItemDto itemDto, SalesInvoice invoice) {
        Product product = productRepo.findById(itemDto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        BigDecimal qty = BigDecimal.valueOf(itemDto.getQuantity());
        BigDecimal rate = BigDecimal.valueOf(itemDto.getRate());
        BigDecimal discount = BigDecimal.valueOf(itemDto.getDiscount() != null ? itemDto.getDiscount() : 0.0);
        BigDecimal cashDiscount = BigDecimal.valueOf(itemDto.getCashDiscountPercent() != null ? itemDto.getCashDiscountPercent() : 0.0);

        BigDecimal beforeTax = qty.multiply(rate);
        BigDecimal totalDiscountPercent = discount.add(cashDiscount);
        beforeTax = beforeTax.subtract(beforeTax.multiply(totalDiscountPercent).divide(BigDecimal.valueOf(100)));

        // Sum applied taxes
        double taxAmount = itemDto.getAppliedTaxes() != null ?
                itemDto.getAppliedTaxes().stream().mapToDouble(SalesInvoiceItemTaxDto::getTaxAmount).sum() : 0.0;

        double taxPercent = itemDto.getAppliedTaxes() != null ?
                itemDto.getAppliedTaxes().stream().mapToDouble(SalesInvoiceItemTaxDto::getTaxPercent).sum() : 0.0;

        BigDecimal totalAmount = beforeTax.add(BigDecimal.valueOf(taxAmount));

        return SalesInvoiceItem.builder()
                .salesInvoice(invoice)
                .product(product)
                .quantity(qty.doubleValue())
                .rate(rate.doubleValue())
                .discountPercent(discount.doubleValue())
                .cashDiscountPercent(cashDiscount.doubleValue())
                .amountBeforeTax(beforeTax.doubleValue())
                .taxPercent(taxPercent)
                .taxAmount(taxAmount)
                .totalAmount(totalAmount.doubleValue())
                .appliedTaxes(itemDto.getAppliedTaxes()) // transient storage
                .build();
    }

    private SalesInvoiceOtherCharge mapOtherCharge(SalesInvoiceOtherChargeDto chDto, SalesInvoice invoice) {
        OtherAccount otherAccount = otherAccountRepo.findById(chDto.getOtherAccountId())
                .orElseThrow(() -> new RuntimeException("Other Account not found"));

        BigDecimal amount = BigDecimal.valueOf(chDto.getAmount() != null ? chDto.getAmount() : 0.0);
        BigDecimal taxPercent = BigDecimal.valueOf(chDto.getTaxPercent() != null ? chDto.getTaxPercent() : 18.0);
        BigDecimal taxAmount = amount.multiply(taxPercent).divide(BigDecimal.valueOf(100));

        return SalesInvoiceOtherCharge.builder()
                .salesInvoice(invoice)
                .otherAccount(otherAccount)
                .amount(amount.doubleValue())
                .description(chDto.getDescription())
                .taxPercent(taxPercent.doubleValue())
                .taxAmount(taxAmount.doubleValue())
                .totalAmount(amount.add(taxAmount).doubleValue())
                .build();
    }

    private SalesInvoiceSimpleResponseDto mapToSimpleDto(SalesInvoice invoice) {
        List<SalesInvoiceItemDto> itemDTOs = invoice.getItems().stream()
                .map(item -> SalesInvoiceItemDto.builder()
                        .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                        .productName(item.getProduct() != null ? item.getProduct().getProductName() : null)
                        .quantity(item.getQuantity())
                        .rate(item.getRate())
                        .discount(item.getDiscountPercent())
                        .cashDiscountPercent(item.getCashDiscountPercent())
                        .amountBeforeTax(item.getAmountBeforeTax())
                        .taxPercentage(item.getTaxPercent())
                        .taxAmount(item.getTaxAmount())
                        .totalAmount(item.getTotalAmount())
                        .appliedTaxes(item.getAppliedTaxes())
                        .description(item.getProduct() != null ? item.getProduct().getPrintDescription() : null)
                        .build())
                .collect(Collectors.toList());

        List<SalesInvoiceOtherChargeDto> otherChargeDTOs = invoice.getOtherCharges().stream()
                .map(ch -> SalesInvoiceOtherChargeDto.builder()
                        .otherAccountId(ch.getOtherAccount() != null ? ch.getOtherAccount().getId() : null)
                        .amount(ch.getAmount())
                        .description(ch.getDescription())
                        .taxPercent(ch.getTaxPercent())
                        .taxAmount(ch.getTaxAmount())
                        .totalAmount(ch.getTotalAmount())
                        .build())
                .collect(Collectors.toList());

        return SalesInvoiceSimpleResponseDto.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .invoiceDate(invoice.getInvoiceDate())
                .branchName(invoice.getBranch() != null ? invoice.getBranch().getBranchName() : null)
                .buyerName(invoice.getBuyer() != null ? invoice.getBuyer().getAccountName() : null)
                .consigneeName(invoice.getConsignee() != null ? invoice.getConsignee().getAccountName() : null)
                .referenceNumber(invoice.getReferenceNumber())
                .paymentTerms(invoice.getPaymentTerms())
                .items(itemDTOs)
                .otherCharges(otherChargeDTOs)
                .totalAmount(invoice.getTotalAmount())
                .taxAmount(invoice.getTaxAmount())
                .build();
    }

    private String generateInvoiceNumber(Branch branch) {
        BranchPrintingDetails details = branch.getPrintingDetails();
        int nextNumber = 1;
        try {
            if (branch.getLastSalesInvoiceNumber() != null) {
                String lastNumStr = branch.getLastSalesInvoiceNumber().replaceAll("\\D+", "");
                nextNumber = lastNumStr.isEmpty() ? 1 : Integer.parseInt(lastNumStr) + 1;
            }
        } catch (NumberFormatException e) {
            nextNumber = 1;
        }
        return details.getPrefix() + nextNumber + details.getSuffix();
    }

    private List<GstTaxMaster> getApplicableTaxes(Long taxTypeId, boolean isInterState) {
        List<GstTaxMaster> taxes = gstTaxMasterRepository.findByTaxType_Id(taxTypeId);
        if (taxes.isEmpty()) return List.of();

        return taxes.stream()
                .filter(t -> isInterState
                        ? t.getStateCentralTax() == StateCentralTax.IGST
                        : t.getStateCentralTax() == StateCentralTax.CGST
                        || t.getStateCentralTax() == StateCentralTax.SGST)
                .toList();
    }

    public List<SalesInvoiceItemTaxDto> calculateItemTaxes(SalesInvoiceItemDto itemDto, boolean isInterState) {
        if (itemDto.getTaxTypeId() == null) return List.of();

        List<GstTaxMaster> taxes = getApplicableTaxes(itemDto.getTaxTypeId(), isInterState);
        if (taxes.isEmpty()) return List.of();

        double taxableAmount = (itemDto.getQuantity() * itemDto.getRate()) -
                (itemDto.getDiscount() != null ? itemDto.getDiscount() : 0.0);

        List<SalesInvoiceItemTaxDto> taxDtos = new ArrayList<>();
        for (GstTaxMaster tax : taxes) {
            double taxAmount = taxableAmount * tax.getTaxPercent() / 100;

            taxDtos.add(SalesInvoiceItemTaxDto.builder()
                    .taxId(tax.getId())
                    .taxName(tax.getTaxName())
                    .taxPercent(tax.getTaxPercent())
                    .taxAmount(taxAmount)
                    .stateCentralTax(tax.getStateCentralTax().name())
                    .build());
        }
        return taxDtos;
    }

    public SalesInvoiceDto calculateInvoiceTaxes(SalesInvoiceDto invoice) {
        if (invoice.getItems() == null) return invoice;

        String buyerState = GstUtil.getStateNameByGst(invoice.getBuyerGstNumber());
        String branchState = GstUtil.getStateNameByGst(invoice.getBranchGstNumber());
        boolean isInterState = !buyerState.equals(branchState);

        double totalTax = 0.0;

        for (SalesInvoiceItemDto item : invoice.getItems()) {
            List<SalesInvoiceItemTaxDto> itemTaxes = calculateItemTaxes(item, isInterState);
            item.setAppliedTaxes(itemTaxes);

            double itemTax = itemTaxes.stream().mapToDouble(SalesInvoiceItemTaxDto::getTaxAmount).sum();
            item.setTaxAmount(itemTax);

            double amountBeforeTax = (item.getQuantity() * item.getRate()) -
                    (item.getDiscount() != null ? item.getDiscount() : 0.0);
            item.setAmountBeforeTax(amountBeforeTax);

            item.setTotalAmount(amountBeforeTax + itemTax);

            double taxPercent = itemTaxes.stream().mapToDouble(SalesInvoiceItemTaxDto::getTaxPercent).sum();
            item.setTaxPercentage(taxPercent);

            totalTax += itemTax;
        }

        invoice.setTotalTax(totalTax);
        return invoice;
    }
}