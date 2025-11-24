package com.bis;

import com.bis.model.EquipmentItem;
import com.bis.model.ItemSource;
import com.bis.model.ItemSource.MonsterDrop;
import com.bis.model.ItemSource.ShopSource;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class WikiScraper {

    private static final String API_URL = "https://oldschool.runescape.wiki/api.php";
    private static final String WIKI_BASE_URL = "https://oldschool.runescape.wiki/w/";
    private final OkHttpClient client;
    private final Gson gson;

    public WikiScraper() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    public CompletableFuture<List<ItemSource>> scrapeSources(String itemName) {
        return CompletableFuture.supplyAsync(() -> {
            List<ItemSource> sources = new ArrayList<>();
            try {
                String url = API_URL + "?action=parse&page=" + itemName.replace(" ", "_") + "&prop=text&format=json";
                Request request = new Request.Builder().url(url).header("User-Agent", "BiS-Plugin/1.0").build();

                try (Response response = client.newCall(request).execute()) {
                    if (!response.isSuccessful())
                        return sources;

                    String jsonString = response.body().string();
                    JsonObject json = new JsonParser().parse(jsonString).getAsJsonObject();

                    if (!json.has("parse"))
                        return sources;

                    String html = json.getAsJsonObject("parse").getAsJsonObject("text").get("*").getAsString();
                    Document doc = Jsoup.parse(html);

                    // Parse Drops
                    // This is a simplified parser. Real wiki parsing is complex due to varied
                    // templates.
                    // We look for tables that likely contain drop info.

                    // Strategy: Look for "Drop sources" header or similar
                    // For now, let's try to find tables with "Monster" and "Rarity" headers

                    Elements tables = doc.select("table.wikitable");
                    for (Element table : tables) {
                        if (isDropTable(table)) {
                            sources.addAll(parseDropTable(table));
                        } else if (isShopTable(table)) {
                            sources.addAll(parseShopTable(table));
                        }
                    }

                }
            } catch (IOException e) {
                log.error("Error scraping wiki for " + itemName, e);
            }
            return sources;
        });
    }

    private boolean isDropTable(Element table) {
        String headerText = table.text().toLowerCase();
        return headerText.contains("monster") && (headerText.contains("rarity") || headerText.contains("quantity"));
    }

    private boolean isShopTable(Element table) {
        String headerText = table.text().toLowerCase();
        return headerText.contains("seller") && (headerText.contains("stock") || headerText.contains("price"));
    }

    private List<MonsterDrop> parseDropTable(Element table) {
        List<MonsterDrop> drops = new ArrayList<>();
        Elements rows = table.select("tr");

        // Skip header row
        for (int i = 1; i < rows.size(); i++) {
            Element row = rows.get(i);
            Elements cols = row.select("td");
            if (cols.size() < 3)
                continue;

            try {
                MonsterDrop drop = new MonsterDrop();

                // Monster Name (usually first col)
                Element monsterCol = cols.get(0);
                drop.setMonsterName(monsterCol.text());
                Element link = monsterCol.selectFirst("a");
                if (link != null) {
                    drop.setWikiUrl(WIKI_BASE_URL + link.attr("href").replace("/w/", ""));
                }

                // Level (sometimes in second col, or part of name)
                // Simplified: default to 0 if parsing fails
                if (cols.size() > 1) {
                    String levelText = cols.get(1).text().replaceAll("[^0-9]", "");
                    if (!levelText.isEmpty()) {
                        drop.setCombatLevel(Integer.parseInt(levelText));
                    }
                }

                // Quantity
                if (cols.size() > 2) {
                    drop.setQuantity(cols.get(2).text());
                }

                // Rarity
                if (cols.size() > 3) {
                    String rarity = cols.get(3).text();
                    drop.setRarity(rarity);
                    drop.setRarityValue(parseRarity(rarity));
                }

                drops.add(drop);
            } catch (Exception e) {
                // Continue to next row on error
            }
        }
        return drops;
    }

    private List<ShopSource> parseShopTable(Element table) {
        List<ShopSource> shops = new ArrayList<>();
        Elements rows = table.select("tr");

        for (int i = 1; i < rows.size(); i++) {
            Element row = rows.get(i);
            Elements cols = row.select("td");
            if (cols.size() < 4)
                continue;

            try {
                ShopSource shop = new ShopSource();

                // Seller
                Element sellerCol = cols.get(0);
                shop.setShopName(sellerCol.text());
                Element link = sellerCol.selectFirst("a");
                if (link != null) {
                    shop.setWikiUrl(WIKI_BASE_URL + link.attr("href").replace("/w/", ""));
                }

                // Location (Col 1)
                shop.setLocation(cols.get(1).text());

                // Stock (Col 2)
                String stockText = cols.get(2).text().replaceAll("[^0-9]", "");
                if (!stockText.isEmpty()) {
                    shop.setStock(Integer.parseInt(stockText));
                }

                // Price (Col 3)
                String priceText = cols.get(3).text().replaceAll("[^0-9]", "");
                if (!priceText.isEmpty()) {
                    shop.setPrice(Integer.parseInt(priceText));
                }

                shops.add(shop);
            } catch (Exception e) {
                // Ignore
            }
        }
        return shops;
    }

    private double parseRarity(String rarity) {
        try {
            if (rarity.contains("/")) {
                String[] parts = rarity.split("/");
                double num = Double.parseDouble(parts[0].trim());
                double den = Double.parseDouble(parts[1].trim());
                return num / den;
            } else if (rarity.equalsIgnoreCase("Always")) {
                return 1.0;
            }
        } catch (Exception e) {
            return 0.0;
        }
        return 0.0;
    }
}
