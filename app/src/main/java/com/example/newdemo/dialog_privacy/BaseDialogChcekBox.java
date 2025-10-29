package com.example.newdemo.dialog_privacy;

import android.app.Dialog;
import android.content.Context;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.Window;
import android.view.WindowManager;

public abstract class BaseDialogChcekBox extends Dialog {

	protected Context mContext;
	protected LayoutInflater mInflater ;

	public BaseDialogChcekBox(Context context) {
		super(context, 0);

		mContext	= context ;
		mInflater	= LayoutInflater.from(context);
	}

	public void setDialogTheme(){
		// 将对话框的大小按屏幕大小的百分比设置
		Window window = this.getWindow();
		Display display = window.getWindowManager().getDefaultDisplay();
		WindowManager.LayoutParams lp = window.getAttributes();
		lp.width = (int) (display.getWidth() * 0.9);//WindowManager.LayoutParams.MATCH_PARENT;//设置宽度
		lp.height = (int) (display.getHeight() * 0.6);//高度
		window.setAttributes(lp);
	}
	public void setDialogThemeWidth(){
		// 将对话框的大小按屏幕大小的百分比设置
		Window window = this.getWindow();
		Display display = window.getWindowManager().getDefaultDisplay();
		WindowManager.LayoutParams lp = window.getAttributes();
		lp.width = (int) (display.getWidth());//WindowManager.LayoutParams.MATCH_PARENT;//设置宽度
		window.setAttributes(lp);
	}
	public void setDialogThemeMatchWidth(){
		// 将对话框的大小按屏幕大小的百分比设置
		Window window = this.getWindow();
		Display display = window.getWindowManager().getDefaultDisplay();
		WindowManager.LayoutParams lp = window.getAttributes();
		lp.width = WindowManager.LayoutParams.MATCH_PARENT;//设置宽度
		window.setAttributes(lp);
	}
	public void setDialogThemeWidthAllH(){
		// 将对话框的大小按屏幕大小的百分比设置
		Window window = this.getWindow();
		Display display = window.getWindowManager().getDefaultDisplay();
		WindowManager.LayoutParams lp = window.getAttributes();
		lp.width = WindowManager.LayoutParams.MATCH_PARENT;//设置宽度
		lp.height = (int) (display.getHeight() * 0.9);
		window.setAttributes(lp);
	}
}
