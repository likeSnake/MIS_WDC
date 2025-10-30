package com.example.newdemo;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.example.newdemo.bean.DeviceInfo;
import com.example.newdemo.bean.DeviceResponse;
import com.example.newdemo.bean.MyDeviceData;
import com.example.newdemo.dialog_privacy.DialogBluetoothManage;
import com.example.newdemo.dialog_privacy.DialogUtil;
import com.example.newdemo.dialog_privacy.RxToast;
import com.example.newdemo.util.CommandUtil;
import com.example.newdemo.util.ModbusUtil;
import com.example.newdemo.util.OkHttpUtil;
import com.example.newdemo.util.ProgressDialogUtil;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    LinearLayout machineBluetooth0;
    TextView bluetoothHint;
    LinearLayout open;
    LinearLayout close;
    LinearLayout connect0;
    LinearLayout close0;
    Button send0;
    RecyclerView lineListLV;
    TextView connectState;
    TextView laserOpenText;
    TextView closeStateText;
    TextView laserCloseText;
    ImageView icConnectState;
    ImageView icCloseState;
    ImageView icLaserOpen;
    ImageView icLaserClose;
    private List<DeviceInfo> deviceInfoList = new ArrayList<>();
    private BluetoothDevice instrumentDevice;
    private BluetoothGatt bluetoothGatt;
    private BluetoothGattCharacteristic writeCharacteristic;
    private BluetoothGattCharacteristic notifyCharacteristic;
    private SharedPreferences prefs;
    private String WDC_URL = "http://angang.zhizhuwang.online/api/buss/dtu/getByDtuSeq/";
    private String FILE_NAME = "bluetoothZZW";
    private boolean isBluetoothConnected = false;   // 蓝牙是否连接

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Window window = getWindow();
        // 状态栏区域
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.setStatusBarColor(Color.TRANSPARENT);
        }

        // 设置状态栏文字为黑色（亮色模式）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+
            final WindowInsetsController insetsController = window.getInsetsController();
            if (insetsController != null) {
                insetsController.setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        } else {
            // Android 6.0 ~ 10
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }


        ActivityCompat.requestPermissions(this,
                new String[]{
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                }, 1);

        initUI();
        setListener();
    }

    public void initUI(){
        prefs = getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
        machineBluetooth0 = findViewById(R.id.machineBluetooth0);
        connect0 = findViewById(R.id.connect0);
        close0 = findViewById(R.id.close0);
        send0 = findViewById(R.id.send0);
        open = findViewById(R.id.open);
        close = findViewById(R.id.close);
        lineListLV = findViewById(R.id.lineListLV);
        bluetoothHint = findViewById(R.id.bluetoothHint);
        connectState = findViewById(R.id.connectState);
        icConnectState = findViewById(R.id.icConnectState);
        icCloseState = findViewById(R.id.icCloseState);
        closeStateText = findViewById(R.id.closeStateText);
        icLaserOpen = findViewById(R.id.icLaserOpen);
        laserOpenText = findViewById(R.id.laserOpenText);
        icLaserClose = findViewById(R.id.icLaserClose);
        laserCloseText = findViewById(R.id.laserCloseText);

        /*bluetoothHint.setText("WDC:1");
        isBluetoothConnected = true;
        connectionStatusChange();
        setAdapter();*/
    }

    public void connectionStatusChange(){
        if (isBluetoothConnected){
            icConnectState.setImageResource(R.mipmap.ic_connecting);
            icCloseState.setImageResource(R.mipmap.ic_break_no);

            connectState.setText("已连接");
            closeStateText.setText("断开");
        }else{
            icConnectState.setImageResource(R.mipmap.ic_connect_cancel);
            icCloseState.setImageResource(R.mipmap.ic_break_yes);

            connectState.setText("连接");
            closeStateText.setText("已断开");
        }
    }
    public void initData(){
        deviceInfoList.clear();
        // 获取设备类型
        byte[] cmd = ModbusUtil.buildReadCmd(0xFF, 0, 1);
        writeData(cmd, 0,1000);

    }

    public void setAdapter(){
        runOnUiThread(()->{
            /*deviceInfoList.add(new DeviceInfo("设备编号","33-250918001"));
            DeviceInfo deviceInfo = new DeviceInfo("存储间隔", "1s");
            deviceInfo.setClickable(true);
            deviceInfoList.add(deviceInfo);*/
            lineListLV.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                           @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    int space = 25; // 间距，单位：px
                    outRect.left = space;
                    outRect.right = space;
                    outRect.bottom = space;

                    // 如果需要给第一个item也加顶部间距
                    /*if (parent.getChildAdapterPosition(view) == 0) {
                        outRect.top = space;
                    }*/
                }
            });

            // 设置布局管理器
            lineListLV.setLayoutManager(new LinearLayoutManager(this));
            // 设置适配器
            lineListLV.setAdapter(new MyAdapter(deviceInfoList));
        });

    }
    public void setListener(){
        machineBluetooth0.setOnClickListener(v->{
            chooseBluetooth(MainActivity.this,0);
        });

        connect0.setOnClickListener(v->{
            if (instrumentDevice == null){
                RxToast.MyToastError("请先选择蓝牙");
                return;
            }
            showLoading();
            connectToDevice(instrumentDevice);
        });

        close0.setOnClickListener(v->{
            /*isBluetoothConnected = false;
            connectionStatusChange();*/
            disconnect();
        });

        send0.setOnClickListener(v->{
            // 读取设备类型（0x03 功能码）
            byte[] readCmd = new byte[]{
                    0x01, // 从站地址
                    0x03, // 功能码
                    0x00, 0x00, // 寄存器地址
                    0x00, 0x01, // 寄存器数量
                    (byte) 0x84, (byte)0x0A  // CRC16 校验（低位在前）
            };

            byte[] cmd2 = ModbusUtil.buildReadCmd(0xFF, 1, 2);
            // byte[] cmd3 = ModbusUtil.buildWriteCmd(0xFF, 312, 2);
            System.out.println(bytesToHex(cmd2));
            writeData(cmd2, 1,0);

        });

        open.setOnClickListener(v -> {
            if (instrumentDevice == null){
                RxToast.MyToastError("请先连接蓝牙");
                return;
            }
            if(TargetSensor != 0){
                isRestart = true;
                isClose = false;
                byte[] cmd = ModbusUtil.buildWriteCmd(0xFF, TargetSensor, 0);
                writeData(cmd,TargetSensor,0);
            }
        });

        close.setOnClickListener(v -> {
            if (instrumentDevice == null){
                RxToast.MyToastError("请先连接蓝牙");
                return;
            }
            // TargetSensor是目标设备的读取地址
            if(TargetSensor != 0){
                isRestart = false;
                isClose = true;
                // 关闭激光常量 恢复值从网络请求
                showLoading();
                OkHttpUtil.asyncGet(WDC_URL + deviceIDS, new OkHttpUtil.OkHttpCallback() {
                    @Override
                    public void onSuccess(String response) {
                        runOnUiThread(()->{
                            hideLoading();
                            Gson gson = new Gson();
                            DeviceResponse res = gson.fromJson(response, DeviceResponse.class);
                            if (res.getCode() == 0 && res.getData() != null) {
                                MyDeviceData device = res.getData();
                                Log.i("Device", "设备名：" + device.getContent() +
                                        "，激光地址编号：" + device.getLaserId());
                                String laserId = device.getLaserId();
                                byte[] cmd = ModbusUtil.buildWriteCmd(0xFF, TargetSensor, Integer.parseInt(laserId));
                                writeData(cmd,TargetSensor,0);
                            }else{
                                RxToast.success("请求出错，请检查重试！" + res.getMessage());
                            }
                        /**/
                        });

                    }

                    @Override
                    public void onFailure(Exception e) {

                    }
                });

            }
        });
    }

    private int updateDataInterval = 0;
    private DeviceInfo updataDeviceInfo;

    class MyAdapter extends RecyclerView.Adapter<MyAdapter.ViewHolder> {

        private final List<DeviceInfo> data;

        public MyAdapter(List<DeviceInfo> data) {
            this.data = data;
        }

        // 创建 ViewHolder
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_instrument, parent, false);
            return new ViewHolder(view);
        }

        // 绑定数据
        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DeviceInfo deviceInfo = data.get(position);
            holder.menu_title.setText(deviceInfo.getTitle());
            holder.menu_name.setText(deviceInfo.getInfo());
            if (deviceInfo.isClickable()){
                holder.ic_edit.setVisibility(View.VISIBLE);
            }else{
                holder.ic_edit.setVisibility(View.GONE);
            }
            holder.itemView.setOnClickListener((v -> {
                if (deviceInfo.isClickable()){
                    DialogUtil.showInputDialog(MainActivity.this, "修改存储间隔", null, new DialogUtil.InputDialogCallback() {
                        @Override
                        public void onConfirm(String input) {
                            if (input.equals("0") || input.isEmpty()){
                                RxToast.MyToastError("存储间隔不能为零或空");
                                return;
                            }
                            storageTemp = 1;
                            int parsedInt = Integer.parseInt(input);
                            updateDataInterval = parsedInt;
                            upDataUploadOk = false;
                            updataDeviceInfo = deviceInfo;
                            byte[] configNum = ModbusUtil.buildWriteMultiCmd2(0xFF, deviceInfo.getAddress(), parsedInt,2);
                            writeData(configNum, deviceInfo.getAddress(),1000);
                        }

                        @Override
                        public void onCancel() {

                        }
                    });
                }
            }));
        }

        // 数据数量
        @Override
        public int getItemCount() {
            return data.size();
        }

        // ViewHolder 内部类
         class ViewHolder extends RecyclerView.ViewHolder {
            TextView menu_title;
            TextView menu_name;
            ImageView ic_edit;

            ViewHolder(View itemView) {
                super(itemView);
                menu_title = itemView.findViewById(R.id.menu_title);
                menu_name = itemView.findViewById(R.id.menu_name);
                ic_edit = itemView.findViewById(R.id.ic_edit);
            }
        }
    }


    // 选择蓝牙
    private void chooseBluetooth(Context context, int op) {
        DialogBluetoothManage dialogBluetoothManage = new DialogBluetoothManage(context);
        dialogBluetoothManage.setChooseClick(new DialogBluetoothManage.OnChooseClickClick() {
            @SuppressLint("MissingPermission")
            @Override
            public void onItemClick(BluetoothDevice device, int isNoBond) {

                if (op == 0) {
                    instrumentDevice = device;
                    bluetoothHint.setText(device.getName());

                    isBluetoothConnected = false;
                    connectionStatusChange();
                }
            }
        });
        dialogBluetoothManage.show();

    }

    boolean onConnecting = false;
    /**
     * 连接到设备
     */
    @SuppressLint({"MissingPermission", "NewApi"})
    private void connectToDevice(BluetoothDevice device) {
        Log.i("BLE", "开始连接 " + device.getName() + " ...");
        // 确保上次连接已释放
        if (bluetoothGatt != null) {
            Log.i("BLE", "释放旧的 GATT 连接");
            bluetoothGatt.disconnect();
            bluetoothGatt.close();
            bluetoothGatt = null;

            // 可适当延迟 500ms 再连接，防止蓝牙堆栈还没完全清理
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        bluetoothGatt = device.connectGatt(MainActivity.this, false, gattCallback, BluetoothDevice.TRANSPORT_LE);
    }

    /**
     * GATT 回调（连接状态、服务发现、读写、通知等）
     */
    @SuppressLint("NewApi")
    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {

        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            Log.i("BLE", "连接状态变化: " + status + " -> " + newState);
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                isBluetoothConnected = true;
                Log.i("BLE", "✅ 已连接，开始发现服务");
                bluetoothGatt.discoverServices();
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                isBluetoothConnected = false;
                Log.w("BLE", "❌ 已断开连接");
                runOnUiThread(()->{
                    bluetoothHint.setText("已断开连接,点击重连");
                    deviceInfoList.clear();
                    setAdapter();
                    if (instrumentDevice != null ) {
                        hideLoading();
                        showLoading("重连中，请稍后");
                        connectToDevice(instrumentDevice);
                    }
                });
            }
            runOnUiThread(()->{connectionStatusChange();});
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.i("BLE", "发现服务成功");
                if (!onConnecting){
                    runOnUiThread(()->{
                        bluetoothHint.setText(instrumentDevice.getName());
                        onConnecting = true;
                        findAndSaveUUIDs(gatt);
                        initData();
                    });
                }

            } else {
                Log.e("BLE", "发现服务失败，status=" + status);
            }
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                byte[] data = characteristic.getValue();
                Log.i("BLE", "读取特征成功: " + characteristic.getUuid() + " -> " + bytesToHex(data));
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            byte[] data = characteristic.getValue();
            Log.i("BLE", "接收到通知数据: " + characteristic.getUuid() + " -> " + bytesToDec(data));
            //Log.i("BLE", "返回值: " + ModbusUtil.parseRegisterValue(bytesToDecArray(data)));
            Log.i("BLE", "返回值: " + ModbusUtil.parseDeviceIdFromReadResponse(data));
            runOnUiThread(()->{
                checkRegisterValue(data);
            });
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            Log.e("onCharacteristicWrite中", "数据发送");
            Log.e("onCharacteristicWrite中", bytesToHex((characteristic.getValue())));
            if(status == BluetoothGatt.GATT_SUCCESS){//写入成功
                Log.e("onCharacteristicWrite中", "写入成功");

            }else if (status == BluetoothGatt.GATT_FAILURE){
                Log.e("onCharacteristicWrite中", "写入失败");
            }else if (status == BluetoothGatt.GATT_WRITE_NOT_PERMITTED){
                Log.e("onCharacteristicWrite中", "没权限");
            }

        }
    };

    /** 自动识别并保存UUID **/
    private void findAndSaveUUIDs(BluetoothGatt gatt) {
        for (BluetoothGattService service : gatt.getServices()) {
            for (BluetoothGattCharacteristic ch : service.getCharacteristics()) {
                int prop = ch.getProperties();

                if ((prop & BluetoothGattCharacteristic.PROPERTY_WRITE) > 0 ||
                        (prop & BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) > 0) {
                    writeCharacteristic = ch;
                    prefs.edit().putString("write_uuid", ch.getUuid().toString()).apply();
                    prefs.edit().putString("service_uuid", service.getUuid().toString()).apply();
                    Log.i("BLE", "找到可写特征: " + ch.getUuid());
                }

                if ((prop & BluetoothGattCharacteristic.PROPERTY_NOTIFY) > 0) {
                    notifyCharacteristic = ch;
                    prefs.edit().putString("notify_uuid", ch.getUuid().toString()).apply();
                    Log.i("BLE", "找到可通知特征: " + ch.getUuid());

                    // 打开通知
                    gatt.setCharacteristicNotification(ch, true);
                    BluetoothGattDescriptor descriptor = ch.getDescriptor(
                            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"));
                    if (descriptor != null) {
                        descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                        gatt.writeDescriptor(descriptor);
                    }
                }
            }
        }

    }
    /**
     * 断开连接
     */
    @SuppressLint({"MissingPermission", "NewApi"})
    public void disconnect() {
        if (bluetoothGatt != null) {
            bluetoothGatt.disconnect();
            bluetoothGatt.close();
            bluetoothGatt = null;
            instrumentDevice = null;
            bluetoothHint.setText("点击选择蓝牙");
            isBluetoothConnected = false;
            connectionStatusChange();
            deviceInfoList.clear();
            setAdapter();
            Log.i("BLE", "蓝牙已断开");
        }
    }

    /**
     * 将 byte[] 转换为十进制 int[]（每个元素 0~255）
     */
    private static int[] bytesToDecArray(byte[] bytes) {
        if (bytes == null) return new int[0];
        int[] result = new int[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            result[i] = bytes[i] & 0xFF;  // 转成无符号 0~255
        }
        return result;
    }

    private static String bytesToDec(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(b & 0xFF).append(" ");
        }
        return sb.toString().trim();
    }


    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString();
    }

    /** 写入数据 **/
    @SuppressLint("MissingPermission")
    public void writeData(byte[] data,int type,long delayMillis) {
        if (bluetoothGatt == null) return;

        if (writeCharacteristic == null) {
            // 从上次保存加载
            String writeUUID = prefs.getString("write_uuid", null);
            String serviceUUID = prefs.getString("service_uuid", null);
            if (writeUUID != null && serviceUUID != null) {
                BluetoothGattService service = bluetoothGatt.getService(UUID.fromString(serviceUUID));
                if (service != null) {
                    writeCharacteristic = service.getCharacteristic(UUID.fromString(writeUUID));
                }
            }
        }

        if (writeCharacteristic != null) {
            writeCharacteristic.setValue(data);
            this.operationType = type;
            showLoading();
            new Thread(() -> {
                try {
                    Thread.sleep(delayMillis);
                    bluetoothGatt.writeCharacteristic(writeCharacteristic);;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

            Log.i("BLE", "写入数据: " + bytesToHex(data));
        } else {
            Log.e("BLE", "未找到写入特征");
        }
    }
    private int operationType = 0;
    private int allSensorsNumber = 2;
    private int configNumber = 0;
    private int operationTemp = 0;
    private int storageTemp = 1;
    private int TargetSensor = 0;
    private boolean isClose = false;
    private long deviceID = 0;
    private long deviceType = 0;
    private String deviceIDS;
    private boolean upDataUploadOk = false;
    private boolean isRestart = false; // 是否重启 用于保存后重启
    private final int orderSystem = 536;
    public void checkRegisterValue(byte[] data){
        int temp;
        byte[] cmd;
        int value = (int)ModbusUtil.parseDeviceIdFromReadResponse(data);
        if (value == -99 && !isRestart && !isClose){
            hideLoading();
            if (operationType == 537){
                showLoading("等待蓝牙重连中...");
            }
            return;

        }else if (value == -88){
            System.out.println("临时日志");
            // 临时
            if (upDataUploadOk){
                initData();
            }else{
                // 修改上传间隔
                upDataUploadOk = true;
                System.out.println("修改上传间隔");
                byte[] configNum = ModbusUtil.buildWriteMultiCmd2(0xFF, updataDeviceInfo.getAddress() + 2, updateDataInterval,2);
                writeData(configNum, updataDeviceInfo.getAddress()  + 2,1000);
            }

            return;
        }
        switch (operationType){
            case 0:
                // 设备类型
                deviceType = value;
                System.out.println("设备类型:" + deviceType);
                // 开始获取设备id
                byte[] getID = ModbusUtil.buildReadCmd(0xFF, 1, 2);
                //byte[] sensorsNumberCmd = CommandUtil.getSensorsNumberCmd();
                writeData(getID, 1,1000);
                break;
            case 1:
                // 设备id
                deviceID = value;
                System.out.println("设备编号:" + deviceID);
                deviceIDS = String.valueOf(deviceType)+"-"+String.valueOf(deviceID);
                System.out.println("设备组合ID:" + deviceIDS );
                deviceInfoList.add(new DeviceInfo("设备编号",deviceIDS));
                // 获取系统配置个数
                byte[] configNum = ModbusUtil.buildReadCmd(0xFF, 35, 1);
                writeData(configNum, 35,1000);

                // 开始自动获取传感器数据
                /*byte[] sensorsNumberCmd = CommandUtil.getSensorsNumberCmd();
                writeData(sensorsNumberCmd, 295,1000);*/
                break;
            case 35:
                // 系统配置个数
                configNumber = value;
                System.out.println("系统配置个数:" + configNumber);
                byte[] getOneCmd = ModbusUtil.buildReadCmd(0xFF, 38, 2);
                writeData(getOneCmd,38,1000);
                break;
            case 40:
                break;
            case 38:
            case 44:
            case 50:
            case 56:
            case 62:
                findStorageInterval(value);
                break;

            case 295:
                // 模拟传感器个数
                allSensorsNumber = value;
                System.out.println("传感器数量:"+value);
                temp = 296 + (operationTemp*15);
                cmd = ModbusUtil.buildReadCmd(0xFF, temp, 1);
                writeData(cmd,temp,1000);
                break;
            case 296:
            case 311:
            case 326:
            case 341:
            case 356:
            case 371:
            case 386:
            case 401:
            case 416:
            case 431:
            case 446:
            case 461:
            case 476:
                findSensor(value);
                break;
            case 297:
            case 312:
            case 327:
            case 342:
            case 357:
            case 372:
            case 387:
            case 402:
            case 417:
            case 432:
            case 447:
            case 462:
            case 477:
                // 更改设备地址后 保存并重启设备
                saveAndRestart();
                break;
            case 536+1:
                // 1:系统重启
                //2:远程升级
                //3:启动采样
                //4:启动上传
                //5:恢复出厂设置
                //6:保存参数到FLASH
                //7:清空开关量计数

                //重启后
                System.out.println("系统重启指令发送成功");
                break;
            case 536+6:
                // 保存参数后
                System.out.println("参数已保存");
                if (isRestart){
                    isRestart = false;
                    // 重启
                    byte[] cmd1 = ModbusUtil.buildWriteCmd(0xFF, orderSystem, 1);
                    writeData(cmd1,orderSystem+1,1000);
                }else{
                    hideLoading();
                }

                break;
            case orderSystem:
                System.out.println("系统指令");
                if (isRestart){
                    isRestart = false;
                    // 重启
                    byte[] cmd1 = ModbusUtil.buildWriteCmd(0xFF, orderSystem, 1);
                    writeData(cmd1,orderSystem,1000);
                }else{
                    hideLoading();
                    //showLoading("等待蓝牙重连中...");
                }
                break;
            default:
                hideLoading();
                break;

        }
    }

    public void saveAndRestart(){
        byte[] cmd = ModbusUtil.buildWriteCmd(0xFF, orderSystem, 6);
        writeData(cmd,orderSystem+6,1000);
    }

    public void findStorageInterval(int value){
        DeviceInfo deviceInfo = new DeviceInfo("存储间隔", String.valueOf(value)+ "s");
        deviceInfo.setClickable(true);
        deviceInfo.setAddress(38 + (((storageTemp-1)*6)));
        deviceInfoList.add(deviceInfo);
        storageTemp++;
        if (storageTemp>configNumber){
            System.out.println("储存间隔获取完毕");
            // 开始自动获取传感器数据
            byte[] sensorsNumberCmd = CommandUtil.getSensorsNumberCmd();
            writeData(sensorsNumberCmd, 295,1000);
            return;
        }
        int temp = 38 + (storageTemp*6);
        byte[] cmd = ModbusUtil.buildReadCmd(0xFF, temp, 2);
        writeData(cmd,temp,1000);
    }
    public void findSensor(int value){
        if (value == 17){
            TargetSensor = 296 + (operationTemp*15) +1;
            System.out.println("匹配到目标传感器地址:"+ TargetSensor);

            // 读取目标传感器地址值
            //byte[] cmd = ModbusUtil.buildReadCmd(0xFF, TargetSensor, 1);
            //writeData(cmd,TargetSensor,1000);

            hideLoading();
            operationTemp = 0;
            onConnecting = false;
            setAdapter();
            return;
        }

        operationTemp++;
        if (operationTemp>allSensorsNumber)return;
        int temp = 296 + (operationTemp*15);
        byte[] cmd = ModbusUtil.buildReadCmd(0xFF, temp, 1);
        writeData(cmd,temp,1000);

    }

    public void showLoading() {
        if (this != null && !this.isFinishing())
                ProgressDialogUtil.getInstance().show(this);
    }

    public void showLoading(String message) {
        if (this != null && !this.isFinishing())
                ProgressDialogUtil.getInstance().show(this, message);
    }


    public void hideLoading() {
        if (this != null && !this.isFinishing())
                ProgressDialogUtil.getInstance().dismiss();
    }


}