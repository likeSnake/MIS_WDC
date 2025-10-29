package com.example.newdemo.util;

/**
 * jcl
 * 2025/10/24
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.OutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpUtil {

    /**
     * 发送 GET 请求
     * @param urlStr 请求地址
     * @return 响应内容
     */
    public static String doGet(String urlStr) {
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        StringBuilder result = new StringBuilder();

        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Charset", "UTF-8");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
            } else {
                result.append("HTTP ERROR: ").append(responseCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.append("ERROR: ").append(e.getMessage());
        } finally {
            try {
                if (reader != null) reader.close();
                if (conn != null) conn.disconnect();
            } catch (IOException ignored) {}
        }

        return result.toString();
    }

    /**
     * 发送 POST 请求（Content-Type: application/json）
     * @param urlStr 请求地址
     * @param jsonBody JSON 格式的字符串
     * @return 响应内容
     */
    public static String doPost(String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        BufferedWriter writer = null;
        BufferedReader reader = null;
        StringBuilder result = new StringBuilder();

        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setDoOutput(true);
            conn.setDoInput(true);

            // 设置请求头
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");

            // 写入请求体
            OutputStream os = conn.getOutputStream();
            writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
            writer.write(jsonBody);
            writer.flush();

            // 读取响应
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
            } else {
                result.append("HTTP ERROR: ").append(responseCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.append("ERROR: ").append(e.getMessage());
        } finally {
            try {
                if (writer != null) writer.close();
                if (reader != null) reader.close();
                if (conn != null) conn.disconnect();
            } catch (IOException ignored) {}
        }

        return result.toString();
    }
}

