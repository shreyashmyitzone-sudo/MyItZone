package com.myitzone.config;
import java.util.Map;
import java.util.HashMap;

public class GstUtil {

    private static final Map<String, String> gstStateMap = new HashMap<>();

    static {
        gstStateMap.put("01", "Jammu & Kashmir");
        gstStateMap.put("02", "Himachal Pradesh");
        gstStateMap.put("03", "Punjab");
        gstStateMap.put("04", "Chandigarh");
        gstStateMap.put("05", "Uttarakhand");
        gstStateMap.put("06", "Haryana");
        gstStateMap.put("07", "Delhi");
        gstStateMap.put("08", "Rajasthan");
        gstStateMap.put("09", "Uttar Pradesh");
        gstStateMap.put("10", "Bihar");
        gstStateMap.put("11", "Sikkim");
        gstStateMap.put("12", "Arunachal Pradesh");
        gstStateMap.put("13", "Nagaland");
        gstStateMap.put("14", "Manipur");
        gstStateMap.put("15", "Mizoram");
        gstStateMap.put("16", "Tripura");
        gstStateMap.put("17", "Meghalaya");
        gstStateMap.put("18", "Assam");
        gstStateMap.put("19", "West Bengal");
        gstStateMap.put("20", "Jharkhand");
        gstStateMap.put("21", "Odisha");
        gstStateMap.put("22", "Chhattisgarh");
        gstStateMap.put("23", "Madhya Pradesh");
        gstStateMap.put("24", "Gujarat");
        gstStateMap.put("25", "Daman & Diu");
        gstStateMap.put("26", "Dadra & Nagar Haveli");
        gstStateMap.put("27", "Maharashtra");
        gstStateMap.put("28", "Andhra Pradesh");
        gstStateMap.put("29", "Karnataka");
        gstStateMap.put("30", "Goa");
        gstStateMap.put("31", "Lakshadweep");
        gstStateMap.put("32", "Kerala");
        gstStateMap.put("33", "Tamil Nadu");
        gstStateMap.put("34", "Puducherry");
        gstStateMap.put("35", "Andaman and Nicobar Islands");
        gstStateMap.put("36", "Telangana");
        gstStateMap.put("37", "Andhra Pradesh New");
        gstStateMap.put("38", "Ladakh");
        gstStateMap.put("96", "Foreign Country");
        gstStateMap.put("97", "OTHER TERRITORY");
        gstStateMap.put("99", "CENTRE JURISDICTION");
    }

    public static String getStateNameByGst(String gstNumber) {
        if (gstNumber != null && gstNumber.length() >= 2) {
            String code = gstNumber.substring(0, 2);
            return gstStateMap.getOrDefault(code, "Unknown");
        }
        return "Unknown";
    }
}
