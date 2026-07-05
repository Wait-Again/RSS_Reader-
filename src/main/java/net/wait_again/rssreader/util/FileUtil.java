package net.wait_again.rssreader.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.wait_again.rssreader.model.Feed;

import java.io.*;
import java.lang.reflect.Type;
import java.util.List;

public class FileUtil {
    private static final String FEEDS_FILE = "feeds.json";
    private static final Gson gson = new Gson();
    
    public static void saveFeeds(List<Feed> feeds) throws IOException {
        // 为避免在模块化环境下 Gson 通过反射访问私有字段产生的权限问题，
        // 我们将要保存的数据先转换为简单的字符串 map 列表（只包含元数据），再序列化。
        try (Writer writer = new FileWriter(FEEDS_FILE)) {
            java.util.List<java.util.Map<String, String>> out = new java.util.ArrayList<>();
            if (feeds != null) {
                for (Feed f : feeds) {
                    if (f == null) continue;
                    java.util.Map<String, String> m = new java.util.HashMap<>();
                    m.put("title", f.getTitle());
                    m.put("url", f.getUrl());
                    m.put("description", f.getDescription());
                    m.put("link", f.getLink());
                    out.add(m);
                }
            }
            gson.toJson(out, writer);
        }
    }
    
    public static List<Feed> loadFeeds() throws IOException {
        File file = new File(FEEDS_FILE);
        if (!file.exists()) {
            return List.of();
        }
        
        try (Reader reader = new FileReader(file)) {
            // 先解析为 List<Map<String,String>>，然后通过 Feed 的 setter 构造对象，避免 Gson 直接通过反射写入私有字段
            Type mapListType = new TypeToken<List<java.util.Map<String, String>>>(){}.getType();
            List<java.util.Map<String, String>> list = gson.fromJson(reader, mapListType);
            java.util.List<Feed> out = new java.util.ArrayList<>();
            if (list != null) {
                for (java.util.Map<String, String> m : list) {
                    Feed f = new Feed();
                    if (m == null) { out.add(f); continue; }
                    f.setTitle(m.getOrDefault("title", null));
                    f.setUrl(m.getOrDefault("url", null));
                    f.setDescription(m.getOrDefault("description", null));
                    f.setLink(m.getOrDefault("link", null));
                    out.add(f);
                }
            }
            return out;
        }
    }
}