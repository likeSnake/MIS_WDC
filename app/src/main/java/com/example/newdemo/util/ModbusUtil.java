package com.example.newdemo.util;

import java.util.Arrays;

/**
 * Administrator
 * 2025/10/23
 */
public class ModbusUtil {

    // CRC16 校验（Modbus）
    public static byte[] crc16(byte[] data) {
        int crc = 0xFFFF;
        for (byte b : data) {
            crc ^= (b & 0xFF);
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x0001) != 0)
                    crc = (crc >> 1) ^ 0xA001;
                else
                    crc >>= 1;
            }
        }
        byte[] res = new byte[2];
        res[0] = (byte) (crc & 0xFF);       // CRC低字节
        res[1] = (byte) ((crc >> 8) & 0xFF); // CRC高字节
        return res;
    }


    // 构造 0x06 写单寄存器命令
    public static byte[] buildWriteSingleCmd(int deviceAddr, int regAddr, int value) {
        byte[] buf = new byte[] {
                (byte) deviceAddr,
                0x06,
                (byte) (regAddr >> 8),
                (byte) (regAddr & 0xFF),
                (byte) (value >> 8),
                (byte) (value & 0xFF)
        };
        byte[] crc = crc16(buf);
        return concat(buf, crc);
    }

    // 构造 0x10 写多个寄存器命令
    public static byte[] buildWriteMultiCmd(int deviceAddr, int startAddr, int[] values) {
        int regCount = values.length;
        byte[] buf = new byte[7 + regCount * 2];
        buf[0] = (byte) deviceAddr;
        buf[1] = 0x10;
        buf[2] = (byte) (startAddr >> 8);
        buf[3] = (byte) (startAddr & 0xFF);
        buf[4] = (byte) (regCount >> 8);
        buf[5] = (byte) (regCount & 0xFF);
        buf[6] = (byte) (regCount * 2); // 字节数
        for (int i = 0; i < regCount; i++) {
            buf[7 + i * 2] = (byte) (values[i] >> 8);
            buf[8 + i * 2] = (byte) (values[i] & 0xFF);
        }
        byte[] crc = crc16(Arrays.copyOf(buf, buf.length - 0));
        return concat(buf, crc);
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] c = new byte[a.length + b.length];
        System.arraycopy(a, 0, c, 0, a.length);
        System.arraycopy(b, 0, c, a.length, b.length);
        return c;
    }


    public static int calcCRC16(byte[] buf, int len) {
        int crc = 0xFFFF;
        for (int pos = 0; pos < len; pos++) {
            crc ^= (buf[pos] & 0xFF);
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x0001) != 0) {
                    crc >>= 1;
                    crc ^= 0xA001;
                } else {
                    crc >>= 1;
                }
            }
        }
        return crc & 0xFFFF;
    }

    /**
     * 构建读寄存器命令（标准：CRC 低字节先，随后高字节）
     */
    public static byte[] buildReadCmd(int deviceAddr, int startAddr, int quantity) {
        byte[] data = new byte[8];
        data[0] = (byte) deviceAddr;          // 设备地址
        data[1] = 0x03;                       // 功能码
        data[2] = (byte) ((startAddr >> 8) & 0xFF); // 起始地址高字节
        data[3] = (byte) (startAddr & 0xFF);        // 起始地址低字节
        data[4] = (byte) ((quantity >> 8) & 0xFF);  // 数据个数高字节
        data[5] = (byte) (quantity & 0xFF);         // 数据个数低字节

        int crc = calcCRC16(data, 6);
        byte crcLow = (byte) (crc & 0xFF);   // 低字节
        byte crcHigh = (byte) ((crc >> 8) & 0xFF); // 高字节

        // 按 Modbus 要求：低字节先，接着高字节
        data[6] = crcLow;
        data[7] = crcHigh;

        return data;
    }

    /**
     * 构建写多个寄存器命令（功能码 0x10，多字节数据高位在前）
     *
     * @param deviceAddr  设备地址（1~247）
     * @param startAddr   起始寄存器地址
     * @param value       32位数据（U32）
     * @param registerCount 寄存器数量（U16个数，通常写U32为2）
     * @return 完整Modbus RTU命令帧
     */
    public static byte[] buildWriteMultiCmd2(int deviceAddr, int startAddr, long value, int registerCount) {
        if (registerCount <= 0) throw new IllegalArgumentException("寄存器数量必须大于0");
        if (registerCount * 2 > 255) throw new IllegalArgumentException("数据字节过长");

        // 功能码0x10固定格式：地址(1) 功能码(1) 起始地址高(1)低(1) 数量高(1)低(1) 字节数(1) 数据... CRC低 CRC高
        int dataBytes = registerCount * 2;
        byte[] data = new byte[7 + dataBytes + 2];

        data[0] = (byte) deviceAddr;
        data[1] = 0x10; // 功能码
        data[2] = (byte) ((startAddr >> 8) & 0xFF);
        data[3] = (byte) (startAddr & 0xFF);
        data[4] = (byte) ((registerCount >> 8) & 0xFF);
        data[5] = (byte) (registerCount & 0xFF);
        data[6] = (byte) dataBytes; // 后续数据长度（字节数）

        // 写入数据（高字节在前）
        for (int i = 0; i < registerCount; i++) {
            // 从高位到低位取出每个16位
            int shift = (registerCount - 1 - i) * 16;
            int regValue = (int) ((value >> shift) & 0xFFFF);
            data[7 + i * 2] = (byte) ((regValue >> 8) & 0xFF);
            data[7 + i * 2 + 1] = (byte) (regValue & 0xFF);
        }

        // CRC 校验
        int crc = calcCRC16(data, 7 + dataBytes);
        data[7 + dataBytes] = (byte) (crc & 0xFF);        // CRC 低字节
        data[7 + dataBytes + 1] = (byte) ((crc >> 8) & 0xFF); // CRC 高字节

        return data;
    }

    /**
     * 构建写单个寄存器命令（功能码06）
     */
    public static byte[] buildWriteCmd(int deviceAddr, int startAddr, int value) {
        byte[] data = new byte[8];
        data[0] = (byte) deviceAddr;            // 设备地址
        data[1] = 0x06;                         // 功能码06
        data[2] = (byte) ((startAddr >> 8) & 0xFF); // 寄存器地址高字节
        data[3] = (byte) (startAddr & 0xFF);        // 寄存器地址低字节
        data[4] = (byte) ((value >> 8) & 0xFF);     // 写入数据高字节
        data[5] = (byte) (value & 0xFF);            // 写入数据低字节

        // 计算 CRC16
        int crc = calcCRC16(data, 6);
        byte crcLow = (byte) (crc & 0xFF);
        byte crcHigh = (byte) ((crc >> 8) & 0xFF);

        // 按 Modbus 标准：低字节先，高字节后
        data[6] = crcLow;
        data[7] = crcHigh;

        return data;
    }

    /**
     * 从完整响应帧解析单个寄存器的值（高字节在前）。
     * 支持 0x03（读响应）和 0x06（单写响应）。
     *
     * @param resp 完整响应帧字节数组，可能包含 CRC（低字节在前，高字节在后）
     * @param checkCrc 是否校验 CRC（true 则期望帧尾有两个 CRC 字节）
     * @return 解析出的 U16 值（0..65535）
     * @throws IllegalArgumentException 帧格式不合法或 CRC 校验失败
     */
    public static int parseRegisterValue(byte[] resp, boolean checkCrc) {
        if (resp == null) throw new IllegalArgumentException("resp is null");

        int minLenNoCrc = 5; // 最小： addr(1)+func(1)+...至少有两个数据字节的位置索引要求到4
        int minLenWithCrc = 7; // 常见最小完整帧： addr(1)+func(1)+byteCount/addr(1)+dataHi(1)+dataLo(1)+crcL(1)+crcH(1) =7

        if (checkCrc) {
            if (resp.length < minLenWithCrc) throw new IllegalArgumentException("Frame too short (expect >=7 when CRC enabled)");
            // 校验 CRC（最后两个字节：低字节先，高字节后）
            int frameCrcLow = resp[resp.length - 2] & 0xFF;
            int frameCrcHigh = resp[resp.length - 1] & 0xFF;
            int frameCrc = (frameCrcHigh << 8) | frameCrcLow;
            int calc = calcCRC16(resp, resp.length - 2);
            if (calc != frameCrc) {
                throw new IllegalArgumentException(String.format("CRC mismatch: calc=0x%04X frame=0x%04X", calc, frameCrc));
            }
        } else {
            if (resp.length < minLenNoCrc) throw new IllegalArgumentException("Frame too short (expect >=5 when no CRC)");
        }

        int func = resp[1] & 0xFF;
        int high, low;

        if (func == 0x03) {
            // 读响应： addr(0), func(1), byteCount(2), data...
            int byteCount = resp[2] & 0xFF;
            if (byteCount < 2) throw new IllegalArgumentException("byteCount < 2 in 0x03 response");
            // 确保数据区存在至少两个字节（高、低）
            if (resp.length < 3 + 2 + (checkCrc ? 2 : 0)) throw new IllegalArgumentException("Frame length too short for declared byteCount");
            high = resp[3] & 0xFF;
            low  = resp[4] & 0xFF;
        } else if (func == 0x06) {
            return -99;
            /*// 单写响应： addr(0), func(1), regAddrHi(2), regAddrLo(3), dataHi(4), dataLo(5), [crcL, crcH]
            if (resp.length < 6 + (checkCrc ? 2 : 0)) throw new IllegalArgumentException("Frame too short for 0x06 response");
            high = resp[4] & 0xFF;
            low  = resp[5] & 0xFF;*/
        } else {
            return -88;
        }

        return ((high << 8) | low) & 0xFFFF;
    }


    /**
     * 解析单个寄存器值（高字节在前）——输入为十进制 int[]
     */
    public static int parseRegisterValue(int[] data) {
        if (data == null || data.length < 5) {
            throw new IllegalArgumentException("数据帧长度不合法");
        }

        // 功能码检查
        if (data[1] != 0x03 && data[1] != 0x06) {
            throw new IllegalArgumentException("功能码不是03 或者 06");
        }

        // 高低字节组合
        int high = data[3];
        int low = data[4];
        return (high << 8) | low;
    }

// 说明：假设 resp 是收到的完整字节数组，例如 new byte[]{(byte)255,3,4,14, -12, -76, 113, 17, (byte)194}
// 注意 Java byte 是有符号的，解析时要 & 0xFF 处理为无符号值。

    public static long parseDeviceIdFromReadResponse(byte[] resp) {
        if (resp == null || resp.length < 9) {

            return parseRegisterValue(resp,true);
        }
        int addr = resp[0] & 0xFF;
        int func = resp[1] & 0xFF;
        if (func != 0x03) throw new IllegalArgumentException("不是读寄存器响应");

        int byteCount = resp[2] & 0xFF;
        if (byteCount != 4) throw new IllegalArgumentException("期待4字节数据，但收到: " + byteCount);

        // CRC 校验（假设你已有 calcCRC16 方法）
        int respCrcLow = resp[resp.length - 2] & 0xFF;
        int respCrcHigh = resp[resp.length - 1] & 0xFF;
        int respCrc = (respCrcHigh << 8) | respCrcLow;

        // 计算前面所有字节的 CRC（不含最后两个 CRC 字节）
        int calc = calcCRC16(resp, resp.length - 2); // 你的 calcCRC16(data, len) 的签名可能不同
        if (calc != respCrc) throw new IllegalArgumentException(String.format("CRC 不匹配 calc=0x%04X resp=0x%04X", calc, respCrc));

        // 取四个数据字节（高位在前）
        int b0 = resp[3] & 0xFF;
        int b1 = resp[4] & 0xFF;
        int b2 = resp[5] & 0xFF;
        int b3 = resp[6] & 0xFF;

        long u32 = ((long)b0 << 24) | ((long)b1 << 16) | ((long)b2 << 8) | (long)b3;
        return u32; // unsigned 的 U32 值（用 long 返回以防溢出）
    }


}

