package com.example.newdemo.dialog_privacy;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.example.newdemo.R;
import com.example.newdemo.dialog_privacy.adapter.AdapterGeneritic;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Created by：lxy  on 2021/8/12.
 * 注释：蓝牙管理弹窗
 */
public class DialogBluetoothManage extends BaseDialogChcekBox {
    @BindView(R.id.dialog_bluetooth_BondLV)
    ListView dialog_bluetooth_BondLV;
    @BindView(R.id.dialog_bluetooth_NotBondLV)
    ListView dialog_bluetooth_NotBondLV;
    @BindView(R.id.dialog_bluetooth_search)
    LinearLayout dialog_bluetooth_search;
    @BindView(R.id.searchStateWorkText)
    TextView searchStateWorkText;

    private Context context;
    private BluetoothAdapter bluetoothAdapter;
    private MenuAdapter menuBondAdapter;
    private MenuAdapter menuNotBondAdapter;

    public DialogBluetoothManage(Context context) {
        super(context);
        this.context = context;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_bluetooth_manage);
        setDialogThemeWidth();

        ButterKnife.bind(this);
        menuBondAdapter = new MenuAdapter(context);
        menuNotBondAdapter = new MenuAdapter(context);
        dialog_bluetooth_BondLV.setAdapter(menuBondAdapter);
        dialog_bluetooth_NotBondLV.setAdapter(menuNotBondAdapter);
        setListViewHeightBasedOnChildren(dialog_bluetooth_BondLV);
        setListViewHeightBasedOnChildren(dialog_bluetooth_NotBondLV);
        initData();
        dialog_bluetooth_search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                searchBluetooth(true);
            }
        });
    }

    private boolean isReceiver = false;

    @SuppressLint("MissingPermission")
    private void initData() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter.getState() != BluetoothAdapter.STATE_ON) {
            RxToast.MyToastErrorInt(R.string.open_bluetooth);
            dismiss();
            return;
        }
        //需要过滤多个动作，则调用IntentFilter对象的addAction添加新动作
        IntentFilter discoveryFilter = new IntentFilter();
        //扫描到任一远程蓝牙设备时
        discoveryFilter.addAction(BluetoothDevice.ACTION_FOUND);
        // 增加配对状态的变更动作
        discoveryFilter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        // 扫描开始
        discoveryFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        // 扫描结束
        discoveryFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        //注册搜索结果的接收器
        context.registerReceiver(discoveryReceiver, discoveryFilter);
        isReceiver = true;
        notBondDevices = new ArrayList<>();
        setBondedDevicesData();
        searchBluetooth(false);
    }

    //刷新设置已配对蓝牙
    private void setBondedDevicesData() {
        @SuppressLint("MissingPermission") Set<BluetoothDevice> sets = bluetoothAdapter.getBondedDevices();
        if (sets != null && sets.size() > 0) {
            List<BluetoothDevice> bluetoothDevices = new ArrayList<>();
            for (BluetoothDevice d : sets) {
                bluetoothDevices.add(d);
            }
            menuBondAdapter.setOnReloadData(bluetoothDevices);
        }
    }

    //搜索蓝牙
    @SuppressLint("MissingPermission")
    private void searchBluetooth(boolean isSearch) {
        // 如果没有打开定位
        if (isSearch && !isLocationEnabled()) {
            RxToast.MyToastError(RxToast.getContext().getString(R.string.DialogBluetoothManage_20250109143111068699));
            return;
        }
        // 如果当前不是正在搜索，则开始新的搜索任务
        if (!bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.startDiscovery();
        } else {
            RxToast.MyToastError(RxToast.getContext().getString(R.string.DialogBluetoothManage_20250109143111068699_3));
        }
    }

    // 判断是否已经打开了定位
    public boolean isLocationEnabled() {
        int locationMode = 0;
        String locationProviders;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            try {
                locationMode = Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE);
            } catch (Settings.SettingNotFoundException e) {
                e.printStackTrace();
                return false;
            }
            return locationMode != Settings.Secure.LOCATION_MODE_OFF;
        } else {
            locationProviders = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);
            return !TextUtils.isEmpty(locationProviders);
        }
    }

    List<BluetoothDevice> notBondDevices;
    // 蓝牙设备的搜索结果/绑定结果通过广播返回
    private BroadcastReceiver discoveryReceiver = new BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            //LogUtil.d("xy==BluetoothConnectService", "onReceive action=" + action);
            if (action.equals(BluetoothDevice.ACTION_FOUND)) {//扫描到任一远程蓝牙设备时
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                //LogUtil.e(getString(R.string.DialogBluetoothManage_20250109143111068699_2) + device.getName() + "mac:" + device.getAddress());
                if (device.getBondState() != BluetoothDevice.BOND_BONDED && !TextUtils.isEmpty(device.getName()) && !TextUtils.isEmpty(device.getAddress())) {
                    for (BluetoothDevice device1 : notBondDevices) {
                        if (device.getAddress().equals(device1.getAddress())) {
                            return;
                        }
                    }
                    notBondDevices.add(device);
                    menuNotBondAdapter.setOnReloadData(notBondDevices);
                }
            } else if (action.equals(BluetoothAdapter.ACTION_DISCOVERY_STARTED)) {//扫描开始
                searchStateWorkText.setText(RxToast.getContext().getString(R.string.dg_bluetooth_search_info1));
                notBondDevices.clear();
                menuNotBondAdapter.setOnReloadData(notBondDevices);
            } else if (action.equals(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)) {//扫描结束
                searchStateWorkText.setText(R.string.dg_bluetooth_search_again);
            } else if (action.equals(BluetoothDevice.ACTION_BOND_STATE_CHANGED)) {//监听蓝牙设备配对状态的广播配对开始时，配对成功时
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                // 更新蓝牙设备的绑定状态
                if (device.getBondState() == BluetoothDevice.BOND_BONDING) {//正在配对
                    RxToast.MyToastSuccess(device.getName() + RxToast.getContext().getString(R.string.DialogBluetoothManage_20250109143111068699_4));
                } else if (device.getBondState() == BluetoothDevice.BOND_BONDED) {//完成配对
                    setBondedDevicesData();
                    notBondDevices.remove(device);
                    menuNotBondAdapter.setOnReloadData(notBondDevices);
                    RxToast.MyToastSuccess(device.getName() + RxToast.getContext().getString(R.string.DialogBluetoothManage_20250109143111068699_5));
                } else if (device.getBondState() == BluetoothDevice.BOND_NONE) {//取消配对
                    RxToast.MyToastError(device.getName() + RxToast.getContext().getString(R.string.DialogBluetoothManage_20250109143111068699_6));
                }
            }
        }
    };

    // 适配器
    class MenuAdapter extends AdapterGeneritic<BluetoothDevice> {

        public MenuAdapter(Context context) {
            super(context);
        }

        @SuppressLint({"SetTextI18n", "MissingPermission"})
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder = null;
            BluetoothDevice device = values.get(position);
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.menu_item, parent, false);
                holder = new ViewHolder();
                holder.tv = convertView.findViewById(R.id.menu_name);
                holder.iv = convertView.findViewById(R.id.menu_image);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            holder.tv.setText(device.getName());
            holder.iv.setVisibility(View.INVISIBLE);
            convertView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (device.getBondState() == BluetoothDevice.BOND_BONDED) {//完成配对
                        mListener.onItemClick(device, 0);
                        dismiss();
                    } else if (device.getBondState() == BluetoothDevice.BOND_NONE) {//取消/未配对
                        if (bluetoothAdapter.isDiscovering()) {//正在搜索
                            bluetoothAdapter.cancelDiscovery();//结束搜索
                        }
                        mListener.onItemClick(device, 1);
                        dismiss();
                    }
                }
            });

            return convertView;
        }

        @SuppressLint("NewApi")
        @Override
        public void onReload() {
            List<BluetoothDevice> wdcDevices = notBondDevices.stream()
                    .filter(d -> d.getName() != null && d.getName().startsWith("WDC"))
                    .collect(Collectors.toList());

            onLoadValues(wdcDevices);
        }

        private List<BluetoothDevice> notBondDevices;

        public void setOnReloadData(List<BluetoothDevice> notBondDevice) {
            notBondDevices = notBondDevice;
            onReload();
        }

        class ViewHolder {
            TextView tv;
            TextView iv;
        }
    }

    private OnChooseClickClick mListener;

    public void setChooseClick(OnChooseClickClick listener) {
        mListener = listener;
    }

    public static interface OnChooseClickClick {

        public void onItemClick(BluetoothDevice device, int isNoBond);
    }

    @SuppressLint("MissingPermission")
    @Override
    public void dismiss() {
        super.dismiss();
        if (bluetoothAdapter.isDiscovering()) {//正在搜索
            bluetoothAdapter.cancelDiscovery();//结束搜索
        }
        // 注销广播接收器
        if (isReceiver) {
            context.unregisterReceiver(discoveryReceiver);
        }
    }

    public static void setListViewHeightBasedOnChildren(ListView listView) {
        ListAdapter adapter = listView.getAdapter();
        if (adapter == null) return;

        int totalHeight = 0;
        for (int i = 0; i < adapter.getCount(); i++) {
            View listItem = adapter.getView(i, null, listView);
            listItem.measure(
                    View.MeasureSpec.makeMeasureSpec(listView.getWidth(), View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            );
            totalHeight += listItem.getMeasuredHeight();
        }

        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = totalHeight + (listView.getDividerHeight() * (adapter.getCount() - 1));
        listView.setLayoutParams(params);
        listView.requestLayout();
    }

}
