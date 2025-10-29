package com.example.newdemo.util;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;

/**
 * Created by：lxy  on 2020/8/6.
 * 注释：蓝牙服务
 */
public class BluetoothConnectService extends Service {

	/**
	 * 绑定服务时才会调用
	 * 必须要实现的方法
	 *
	 * @param intent
	 * @return
	 */
	@Nullable
	@Override
	public IBinder onBind(Intent intent) {
		return new LocalBinder();
	}

	public final class LocalBinder extends Binder {
		public BluetoothConnectService getService() {
			return BluetoothConnectService.this;
		}

	}



	/**
	 * 首次创建服务时，系统将调用此方法来执行一次性设置程序（在调用 onStartCommand() 或 onBind() 之前）。
	 * 如果服务已在运行，则不会调用此方法。该方法只被调用一次
	 */
	@Override
	public void onCreate() {
		super.onCreate();
		notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		//创建NotificationChannel//Android8.0要求设置通知渠道
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			/**
			 * * IMPORTANCE_NONE 关闭通知
			 *  * IMPORTANCE_MIN 开启通知，不会弹出，但没有提示音，状态栏中无显示
			 *  * IMPORTANCE_LOW 开启通知，不会弹出，不发出提示音，状态栏中显示
			 *  * IMPORTANCE_DEFAULT 开启通知，不会弹出，发出提示音，状态栏中显示
			 *  * IMPORTANCE_HIGH 开启通知，会弹出，发出提示音，状态栏中显示
			 *  直接修改设置后运行不会修改生效，方案：更改id
			 * ————————————————
			 */
			NotificationChannel channel = new NotificationChannel(notificationId, notificationName, NotificationManager.IMPORTANCE_LOW);
			notificationManager.createNotificationChannel(channel);
		}
		//startForeground(1, getNotification());
		init();
	}

	private NotificationManager notificationManager;
	private String notificationId = "channelId" + System.currentTimeMillis();
	private String notificationName = "channelName";



	/**
	 * 每次通过startService()方法启动Service时都会被回调。
	 *
	 * @param intent
	 * @param flags
	 * @param startId
	 * @return
	 */
	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		//Log.d("xwq=Service=", "onStartCommand");
		return super.onStartCommand(intent, flags, startId);
	}

	/**
	 * 服务销毁时的回调
	 */
	@Override
	public void onDestroy() {
		//Log.d("xwq=Service=", "结束啦！");
		super.onDestroy();
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		//Log.d("xwq=Service=", "onConfigurationChanged");
		super.onConfigurationChanged(newConfig);
	}

	@Override
	public void onTaskRemoved(Intent rootIntent) {
		super.onTaskRemoved(rootIntent);
		//Log.d("xwq=Service=", "onTaskRemoved");
	}

	private void init() {
		/*ZmosDao zmosDao = new ZmosDao();
		ZmosItem zmosItem = zmosDao.getZmosItem();
		if (zmosItem != null) {
			dSrchHz = zmosItem.getCurrentHAngle();
			dSrchV = zmosItem.getCurrentVAngle();
		}*/

	}

}
