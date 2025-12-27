package kfu.itis.chuprakov.binchecker;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class BinData {
    private String bin;
    private String bankName;
    private String country;
    private String countryCode;
    private String cardType;
    private String paymentSystem;
    private String cardLevel;
    private String bankPhone;
    private LocalDateTime timestamp;

    public BinData() {}

    public BinData(String bin, String bankName, String country, String countryCode,
                   String cardType, String paymentSystem, String cardLevel, String bankPhone) {
        this.bin = bin;
        this.bankName = bankName;
        this.country = country;
        this.countryCode = countryCode;
        this.cardType = cardType;
        this.paymentSystem = paymentSystem;
        this.cardLevel = cardLevel;
        this.bankPhone = bankPhone;
        this.timestamp = LocalDateTime.now();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("bin", bin);
        map.put("bankName", bankName);
        map.put("country", country);
        map.put("countryCode", countryCode);
        map.put("cardType", cardType);
        map.put("paymentSystem", paymentSystem);
        map.put("cardLevel", cardLevel);
        map.put("bankPhone", bankPhone);
        map.put("timestamp", timestamp.toString());
        map.put("flag", getFlagEmoji());
        return map;
    }

    public String getFlagEmoji() {
        if (countryCode == null || countryCode.length() != 2) {
            return "";
        }
        String code = countryCode.toUpperCase();
        int firstLetter = Character.codePointAt(code, 0) - 0x41 + 0x1F1E6;
        int secondLetter = Character.codePointAt(code, 1) - 0x41 + 0x1F1E6;
        return new String(Character.toChars(firstLetter)) +
                new String(Character.toChars(secondLetter));
    }

    public String getBin() { return bin; }
    public void setBin(String bin) { this.bin = bin; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }
    public String getPaymentSystem() { return paymentSystem; }
    public void setPaymentSystem(String paymentSystem) { this.paymentSystem = paymentSystem; }
    public String getCardLevel() { return cardLevel; }
    public void setCardLevel(String cardLevel) { this.cardLevel = cardLevel; }
    public String getBankPhone() { return bankPhone; }
    public void setBankPhone(String bankPhone) { this.bankPhone = bankPhone; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}