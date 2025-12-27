package kfu.itis.chuprakov.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kfu.itis.chuprakov.binchecker.BinData;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class BinService {
    private static final String API_URL = "https://lookup.binlist.net/";
    private static final String USER_AGENT = "Mozilla/5.0";
    private ObjectMapper objectMapper;

    private static final Map<String, BinData> cache = new HashMap<>();

    private static final Map<String, BinData> PRESET_DATA = new HashMap<>();

    static {
        PRESET_DATA.put("45717360", new BinData("45717360", "Jyske Bank", "Denmark", "dk",
                "debit", "VISA", "Classic", "+4589893300"));

        PRESET_DATA.put("516945", new BinData("516945", "Chase Bank", "United States", "us",
                "credit", "MASTERCARD", "Platinum", "+18009353777"));

        PRESET_DATA.put("424242", new BinData("424242", "Test Bank", "United States", "us",
                "credit", "VISA", "Gold", "+18005551212"));

        PRESET_DATA.put("220220", new BinData("220220", "Сбербанк", "Russia", "ru",
                "debit", "МИР", "Classic", "+88005555550"));

        PRESET_DATA.put("553420", new BinData("553420", "Kaspi Bank", "Kazakhstan", "kz",
                "debit", "MASTERCARD", "Gold", "+77272599400"));

        PRESET_DATA.put("677177", new BinData("677177", "Discover Bank", "United States", "us",
                "credit", "DISCOVER", "Platinum", "+18003472800"));
    }

    public BinService() {
        this.objectMapper = new ObjectMapper();
    }

    public BinData lookupBin(String bin) throws IOException {
        if (PRESET_DATA.containsKey(bin)) {
            System.out.println("Используем предустановленные данные для BIN: " + bin);
            return PRESET_DATA.get(bin);
        }

        if (cache.containsKey(bin)) {
            System.out.println("Используем кэшированный результат для BIN: " + bin);
            return cache.get(bin);
        }

        HttpURLConnection connection = null;

        try {
            URL url = new URL(API_URL + bin);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept-Version", "3");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 404) {
                throw new IOException("BIN номер не найден");
            } else if (responseCode == 429) {
                throw new IOException("Превышен лимит запросов (5 в час)");
            } else if (responseCode != 200) {
                throw new IOException("Ошибка API: " + responseCode);
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                JsonNode jsonResponse = objectMapper.readTree(response.toString());
                BinData binData = parseBinData(bin, jsonResponse);

                cache.put(bin, binData);

                return binData;
            }

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private BinData parseBinData(String bin, JsonNode json) {
        String bankName = "Неизвестно";
        String country = "Неизвестно";
        String countryCode = "";
        String cardType = "Неизвестно";
        String paymentSystem = "Неизвестно";
        String cardLevel = "Classic";
        String bankPhone = "";

        if (json.has("prepaid") && !json.get("prepaid").isNull()) {
            boolean prepaid = json.get("prepaid").asBoolean();
            if (prepaid) {
                cardType = "prepaid";
            }
        }

        if (cardType.equals("Неизвестно") && json.has("type") && !json.get("type").isNull()) {
            cardType = json.get("type").asText();
        }

        if (json.has("scheme") && !json.get("scheme").isNull()) {
            String scheme = json.get("scheme").asText().toUpperCase();

            if (scheme.equals("MASTERCARD") &&
                    json.has("brand") &&
                    json.get("brand").asText().toLowerCase().contains("maestro")) {
                paymentSystem = "MAESTRO";
            } else {
                paymentSystem = scheme;
            }
        }

        if (json.has("brand") && !json.get("brand").isNull()) {
            String brand = json.get("brand").asText().toLowerCase();
            if (brand.contains("gold")) {
                cardLevel = "Gold";
            } else if (brand.contains("platinum")) {
                cardLevel = "Platinum";
            } else if (brand.contains("infinite") || brand.contains("world") || brand.contains("signature")) {
                cardLevel = "Premium";
            }
        }

        if (json.has("country") && !json.get("country").isNull()) {
            JsonNode countryObj = json.get("country");
            if (countryObj.has("name") && !countryObj.get("name").isNull()) {
                country = countryObj.get("name").asText();
            }
            if (countryObj.has("alpha2") && !countryObj.get("alpha2").isNull()) {
                countryCode = countryObj.get("alpha2").asText().toLowerCase();
            }
        }

        if (json.has("bank") && !json.get("bank").isNull()) {
            JsonNode bankObj = json.get("bank");
            if (bankObj.has("name") && !bankObj.get("name").isNull()) {
                bankName = bankObj.get("name").asText();
            }
            if (bankObj.has("phone") && !bankObj.get("phone").isNull()) {
                bankPhone = bankObj.get("phone").asText();
            }
        }

        return new BinData(bin, bankName, country, countryCode, cardType,
                paymentSystem, cardLevel, bankPhone);
    }
}