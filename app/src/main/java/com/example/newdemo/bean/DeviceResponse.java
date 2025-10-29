package com.example.newdemo.bean;

/**
 * jcl
 * 2025/10/24
 */
// 外层响应
public class DeviceResponse {
    private int code;
    private String message;
    private MyDeviceData data;

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public MyDeviceData getData() { return data; }

    public void setCode(int code) { this.code = code; }
    public void setMessage(String message) { this.message = message; }
    public void setData(MyDeviceData data) { this.data = data; }
}
