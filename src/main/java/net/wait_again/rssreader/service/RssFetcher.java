package net.wait_again.rssreader.service;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.Timeout;

import java.nio.charset.StandardCharsets;
import java.io.IOException;

public class RssFetcher {
    private final CloseableHttpClient httpClient;

    public RssFetcher() {
        RequestConfig requestConfig = RequestConfig.custom()
            .setConnectionRequestTimeout(Timeout.ofSeconds(5))
            .setResponseTimeout(Timeout.ofSeconds(10))
            .build();

        this.httpClient = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .setUserAgent("rss-reader/1.0 (Java)")
                .build();
    }

    public String fetchRss(String url) throws IOException, ParseException {
        HttpGet request = new HttpGet(url);
        try (CloseableHttpResponse response = (CloseableHttpResponse) httpClient.executeOpen(null, request, null)) {
            int statusCode = response.getCode();
            if (statusCode < 200 || statusCode >= 300) {
                throw new IOException("HTTP请求失败，状态码: " + statusCode);
            }

            HttpEntity entity = response.getEntity();
            if (entity == null) {
                throw new IOException("没有获取到响应内容");
            }

            return EntityUtils.toString(entity, StandardCharsets.UTF_8);
        }
    }

    public void close() {
        try {
            httpClient.close();
        } catch (IOException e) {
            // 忽略关闭时的异常
        }
    }
}