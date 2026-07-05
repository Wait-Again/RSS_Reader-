package net.wait_again.rssreader.service;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import net.wait_again.rssreader.model.Feed;
import net.wait_again.rssreader.model.FeedItem;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class RssParser {
    
    public Feed parseRss(String xmlContent) throws IOException, FeedException {
        Feed feed = new Feed();
        
        SyndFeedInput input = new SyndFeedInput();
        try (ByteArrayInputStream stream = new ByteArrayInputStream(xmlContent.getBytes("UTF-8"));
             XmlReader xmlReader = new XmlReader(stream)) {
            
            SyndFeed syndFeed = input.build(xmlReader);
            
            // 设置Feed信息
            feed.setTitle(syndFeed.getTitle());
            feed.setDescription(syndFeed.getDescription());
            feed.setLink(syndFeed.getLink());
            
            // 解析Feed项
            for (SyndEntry entry : syndFeed.getEntries()) {
                FeedItem item = new FeedItem();
                item.setTitle(entry.getTitle());

                // 优先使用 entry.getContents()（Atom 的完整 content 通常在这里）；若为空再使用 description
                String contentValue = "";
                if (entry.getContents() != null && !entry.getContents().isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    entry.getContents().forEach(c -> {
                        if (c != null && c.getValue() != null) {
                            sb.append(c.getValue());
                        }
                    });
                    contentValue = sb.toString();
                }

                if ((contentValue == null || contentValue.isEmpty()) && entry.getDescription() != null) {
                    contentValue = entry.getDescription().getValue();
                }

                item.setDescription(contentValue != null ? contentValue : "");
                item.setLink(entry.getLink());
                if (entry.getPublishedDate() != null) {
                    item.setPubDate(entry.getPublishedDate().toString());
                }
                feed.addItem(item);
            }
        } catch (UnsupportedEncodingException e) {
            throw new IOException("不支持的编码格式", e);
        }
        
        return feed;
    }
}