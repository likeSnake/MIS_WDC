package com.example.newdemo.util;

/**
 * 蒋春龙
 * 2025/10/24
 */
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;

public class OkHttpUtil {

    private static final OkHttpClient client = new OkHttpClient();

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /**
     * 异步 GET 请求
     * @param url 请求地址
     * @param callback 回调接口
     */
    public static void asyncGet(String url, final OkHttpCallback callback) {
        System.out.println("请求地址:"+url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (callback != null) callback.onFailure(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (callback != null) {
                    if (response.isSuccessful()) {
                        callback.onSuccess(response.body().string());
                    } else {
                        callback.onFailure(new IOException("HTTP ERROR: " + response.code()));
                    }
                }
            }
        });
    }

    /**
     * 异步 POST 请求（发送 JSON）
     * @param url 请求地址
     * @param jsonBody JSON 字符串
     * @param callback 回调接口
     */
    public static void asyncPost(String url, String jsonBody, final OkHttpCallback callback) {
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (callback != null) callback.onFailure(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (callback != null) {
                    if (response.isSuccessful()) {
                        callback.onSuccess(response.body().string());
                    } else {
                        callback.onFailure(new IOException("HTTP ERROR: " + response.code()));
                    }
                }
            }
        });
    }

    // 回调接口定义
    public interface OkHttpCallback {
        void onSuccess(String response);
        void onFailure(Exception e);
    }
}
