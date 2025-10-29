package com.example.newdemo.util;

/**
 * Administrator
 * 2025/10/23
 */
public class CommandUtil {
    public static byte[] getSensorsNumberCmd(){
        byte[] cmd = ModbusUtil.buildReadCmd(0xFF, 295, 1);
        return cmd;
    }

}
