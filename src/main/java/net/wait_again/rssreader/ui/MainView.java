package net.wait_again.rssreader.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import net.wait_again.rssreader.model.Feed;
import net.wait_again.rssreader.util.FileUtil;
import net.wait_again.rssreader.model.FeedItem;
import net.wait_again.rssreader.service.RssParser;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.StringWriter;
import java.io.PrintWriter;

import netscape.javascript.JSObject;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.application.Platform;

public class MainView {
    private Stage primaryStage;
    private BorderPane rootLayout;
    private ListView<FeedItem> feedItemsListView;
    private WebView contentWebView;
    private TextField urlTextField;
    private ListView<Feed> feedsListView;
    private Button refreshButton;
    private javafx.scene.control.ProgressIndicator refreshIndicator;
    private ExecutorService refreshExecutor = Executors.newFixedThreadPool(4);
    private AtomicInteger refreshRemaining = new AtomicInteger(0);
    private final net.wait_again.rssreader.service.RssFetcher rssFetcher = new net.wait_again.rssreader.service.RssFetcher();
    
    public MainView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        initialize();
    }

    // 将当前 feedsListView 中的元数据保存到 feeds.json（仅 title/url/description/link）
    private void saveFeedsMetadata() throws IOException {
        java.util.List<Feed> toSave = new java.util.ArrayList<>();
        for (Feed f : feedsListView.getItems()) {
            if (f == null) continue;
            Feed meta = new Feed();
            meta.setTitle(f.getTitle());
            meta.setUrl(f.getUrl());
            meta.setDescription(f.getDescription());
            meta.setLink(f.getLink());
            toSave.add(meta);
        }
        FileUtil.saveFeeds(toSave);
    }

    // 异步刷新当前所有订阅（在后台拉取最新 items 并更新 UI），使用线程池并显示进度
    private void refreshAllFeedsAsync() {
        var items = feedsListView.getItems();
        if (items == null || items.isEmpty()) return;

        // 构建需要刷新的索引列表
        java.util.List<Integer> indices = new java.util.ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Feed meta = items.get(i);
            if (meta != null && meta.getUrl() != null && !meta.getUrl().isEmpty()) {
                indices.add(i);
            }
        }
        if (indices.isEmpty()) return;

        refreshRemaining.set(indices.size());
        Platform.runLater(() -> {
            refreshIndicator.setVisible(true);
            refreshButton.setDisable(true);
        });

        for (Integer idx : indices) {
            refreshExecutor.submit(() -> {
                Feed meta = null;
                try {
                    meta = feedsListView.getItems().get(idx);
                    if (meta == null || meta.getUrl() == null) return;

                    String xml = rssFetcher.fetchRss(meta.getUrl());
                    if (xml == null || xml.isEmpty()) return;
                    RssParser parser = new RssParser();
                    Feed fresh = parser.parseRss(xml);
                    fresh.setUrl(meta.getUrl());

                    Platform.runLater(() -> {
                        try {
                            Feed target = feedsListView.getItems().get(idx);
                            if (target != null) {
                                target.setTitle(fresh.getTitle());
                                target.setDescription(fresh.getDescription());
                                target.setLink(fresh.getLink());
                                target.setItems(fresh.getItems());
                                Feed sel = feedsListView.getSelectionModel().getSelectedItem();
                                if (sel == target) {
                                    showFeedItems(target);
                                }
                            }
                        } catch (Exception ex) {
                            System.err.println("更新订阅显示失败: " + ex.getMessage());
                        }
                    });
                } catch (Exception e) {
                    System.err.println("刷新订阅失败(" + (meta != null ? meta.getUrl() : "null") + "): " + e.getMessage());
                } finally {
                    if (refreshRemaining.decrementAndGet() == 0) {
                        Platform.runLater(() -> {
                            refreshIndicator.setVisible(false);
                            refreshButton.setDisable(false);
                            // 刷新完成后保存当前元数据
                            try {
                                java.util.List<Feed> toSave = new java.util.ArrayList<>();
                                for (Feed f : feedsListView.getItems()) {
                                    if (f == null) continue;
                                    Feed metaCopy = new Feed();
                                    metaCopy.setTitle(f.getTitle());
                                    metaCopy.setUrl(f.getUrl());
                                    metaCopy.setDescription(f.getDescription());
                                    metaCopy.setLink(f.getLink());
                                    toSave.add(metaCopy);
                                }
                                FileUtil.saveFeeds(toSave);
                            } catch (IOException ioe) {
                                System.err.println("保存订阅元数据失败: " + ioe.getMessage());
                            }
                        });
                    }
                }
            });
        }
    }

    private void initialize() {
        primaryStage.setTitle("RSS 阅读器");
        
        rootLayout = new BorderPane();
        
        // 顶部：添加订阅的输入框和按钮
        HBox topBar = new HBox(8);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #f0f0f0;");
        
        Label urlLabel = new Label("订阅地址:");
        urlTextField = new TextField();
        urlTextField.setPromptText("输入 RSS/Atom URL...");
        urlTextField.setPrefWidth(400);
        
        Button addButton = new Button("添加订阅");
        addButton.setOnAction(this::handleAddFeed);
        
        refreshButton = new Button("刷新订阅");
        refreshButton.setOnAction(e -> refreshAllFeedsAsync());
        
        refreshIndicator = new ProgressIndicator();
        refreshIndicator.setPrefSize(20, 20);
        refreshIndicator.setVisible(false);
        
        topBar.getChildren().addAll(urlLabel, urlTextField, addButton, refreshButton, refreshIndicator);
        
        // 左侧：订阅列表
        VBox leftPanel = new VBox(5);
        leftPanel.setPadding(new Insets(10));
        leftPanel.setPrefWidth(250);
        
        Label feedsLabel = new Label("订阅列表");
        feedsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        feedsListView = new ListView<>();
        feedsListView.setPrefHeight(400);
        feedsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showFeedItems(newVal);
            }
        });
        
        // 设置 Feed 列表的显示格式
        feedsListView.setCellFactory(param -> new ListCell<Feed>() {
            @Override
            protected void updateItem(Feed feed, boolean empty) {
                super.updateItem(feed, empty);
                if (empty || feed == null) {
                    setText(null);
                } else {
                    setText(feed.getTitle() != null ? feed.getTitle() : (feed.getUrl() != null ? feed.getUrl() : "未命名订阅"));
                }
            }
        });
        
        Button deleteFeedButton = new Button("删除订阅");
        deleteFeedButton.setOnAction(e -> {
            Feed selected = feedsListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                feedsListView.getItems().remove(selected);
                try {
                    saveFeedsMetadata();
                } catch (IOException ex) {
                    showError("保存失败", "删除订阅后保存元数据失败: " + ex.getMessage());
                }
            }
        });
        
        leftPanel.getChildren().addAll(feedsLabel, feedsListView, deleteFeedButton);
        
        // 中间：文章列表
        VBox centerPanel = new VBox(5);
        centerPanel.setPadding(new Insets(10));
        
        Label itemsLabel = new Label("文章列表");
        itemsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        feedItemsListView = new ListView<>();
        feedItemsListView.setPrefHeight(200);
        feedItemsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showArticleContent(newVal);
            }
        });
        
        // 设置文章列表的显示格式
        feedItemsListView.setCellFactory(param -> new ListCell<FeedItem>() {
            @Override
            protected void updateItem(FeedItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getTitle() != null ? item.getTitle() : "无标题");
                }
            }
        });
        
        centerPanel.getChildren().addAll(itemsLabel, feedItemsListView);
        
        // 右侧：文章内容 WebView
        VBox rightPanel = new VBox(5);
        rightPanel.setPadding(new Insets(10));
        rightPanel.setPrefWidth(500);
        
        Label contentLabel = new Label("文章内容");
        contentLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        contentWebView = new WebView();
        contentWebView.setPrefHeight(500);
        
        // 添加"打开原文"按钮
        Button openOriginalButton = new Button("打开原文");
        openOriginalButton.setOnAction(e -> {
            FeedItem selected = feedItemsListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getLink() != null && !selected.getLink().isEmpty()) {
                openInBrowser(selected.getLink());
            }
        });
        
        rightPanel.getChildren().addAll(contentLabel, contentWebView, openOriginalButton);
        
        // 组装布局
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(leftPanel, centerPanel, rightPanel);
        splitPane.setDividerPositions(0.2, 0.4, 0.8);
        
        rootLayout.setTop(topBar);
        rootLayout.setCenter(splitPane);
        
        // 加载已保存的订阅
        loadSavedFeeds();
        
        Scene scene = new Scene(rootLayout, 1200, 700);
        primaryStage.setScene(scene);
    }
    
    private void loadSavedFeeds() {
        try {
            java.util.List<Feed> savedFeeds = FileUtil.loadFeeds();
            if (savedFeeds != null && !savedFeeds.isEmpty()) {
                feedsListView.getItems().addAll(savedFeeds);
            }
        } catch (IOException e) {
            System.err.println("加载已保存的订阅失败: " + e.getMessage());
        }
    }
    
    private void handleAddFeed(ActionEvent event) {
        String url = urlTextField.getText().trim();
        if (url.isEmpty()) {
            showError("输入错误", "请输入 RSS 订阅地址");
            return;
        }
        
        // 自动补全协议
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        
        final String finalUrl = url;
        
        // 在后台线程中获取并解析 RSS
        refreshExecutor.submit(() -> {
            try {
                String xml = rssFetcher.fetchRss(finalUrl);
                if (xml == null || xml.isEmpty()) {
                    Platform.runLater(() -> showError("获取失败", "无法获取 RSS 内容"));
                    return;
                }
                
                RssParser parser = new RssParser();
                Feed feed = parser.parseRss(xml);
                feed.setUrl(finalUrl);
                
                Platform.runLater(() -> {
                    // 检查是否已存在相同 URL 的订阅
                    for (Feed existing : feedsListView.getItems()) {
                        if (finalUrl.equals(existing.getUrl())) {
                            showError("重复订阅", "该订阅地址已存在");
                            return;
                        }
                    }
                    
                    feedsListView.getItems().add(feed);
                    urlTextField.clear();
                    
                    // 保存元数据
                    try {
                        saveFeedsMetadata();
                    } catch (IOException e) {
                        System.err.println("保存订阅元数据失败: " + e.getMessage());
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("添加订阅失败", "无法添加订阅: " + e.getMessage()));
            }
        });
    }
    
    private void showFeedItems(Feed feed) {
        feedItemsListView.getItems().clear();
        if (feed.getItems() != null) {
            feedItemsListView.getItems().addAll(feed.getItems());
        }
    }
    
    private void showArticleContent(FeedItem item) {
        WebEngine webEngine = contentWebView.getEngine();
        
        // 构建 HTML 内容
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; padding: 20px; line-height: 1.6; }");
        html.append("h1 { font-size: 22px; color: #333; }");
        html.append("p { margin: 10px 0; }");
        html.append("a { color: #0066cc; }");
        html.append("img { max-width: 100%; height: auto; }");
        html.append("</style></head><body>");
        
        html.append("<h1>").append(escapeHtml(item.getTitle() != null ? item.getTitle() : "无标题")).append("</h1>");
        
        if (item.getPubDate() != null && !item.getPubDate().isEmpty()) {
            html.append("<p style='color: #888; font-size: 14px;'>发布时间: ").append(escapeHtml(item.getPubDate())).append("</p>");
        }
        
        if (item.getLink() != null && !item.getLink().isEmpty()) {
            html.append("<p><a href='").append(escapeHtml(item.getLink())).append("' target='_blank'>原文链接</a></p>");
        }
        
        html.append("<hr>");
        
        // 文章内容（可能是 HTML）
        String description = item.getDescription();
        if (description != null && !description.isEmpty()) {
            // 如果内容包含 HTML 标签，直接嵌入；否则作为纯文本显示
            if (description.contains("<") && description.contains(">")) {
                html.append(description);
            } else {
                html.append("<p>").append(escapeHtml(description)).append("</p>");
            }
        } else {
            html.append("<p style='color: #999;'>暂无内容</p>");
        }
        
        html.append("</body></html>");
        
        webEngine.loadContent(html.toString());
        
        // 拦截链接点击，在系统浏览器中打开
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) webEngine.executeScript("window");
                window.setMember("javaBridge", new Object() {
                    public void openLink(String url) {
                        openInBrowser(url);
                    }
                });
                webEngine.executeScript(
                    "document.addEventListener('click', function(e) {" +
                    "  var target = e.target;" +
                    "  while (target && target.tagName !== 'A') target = target.parentElement;" +
                    "  if (target && target.href) {" +
                    "    e.preventDefault();" +
                    "    javaBridge.openLink(target.href);" +
                    "  }" +
                    "});"
                );
            }
        });
    }
    
    private void openInBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            System.err.println("打开浏览器失败: " + e.getMessage());
        }
    }
    
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    
    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    public void show() {
        primaryStage.show();
    }
}