package net.wait_again.rssreader.model;

import java.util.ArrayList;
import java.util.List;

public class Feed {
    private String title;
    private String description;
    private String url;
    private String link;
    private List<FeedItem> items;
    
    public Feed() {
        this.items = new ArrayList<>();
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String getLink() {
        return link;
    }
    
    public void setLink(String link) {
        this.link = link;
    }
    
    public List<FeedItem> getItems() {
        return items;
    }
    
    public void setItems(List<FeedItem> items) {
        this.items = items;
    }
    
    public void addItem(FeedItem item) {
        this.items.add(item);
    }
}