package com.example.newdemo.util;

import android.app.ProgressDialog;
import android.content.Context;
import android.view.Gravity;
import android.view.WindowManager;

import com.example.newdemo.R;
import com.example.newdemo.dialog_privacy.RxToast;


/**
 * 作者：xiongsince 时间：2020/5/25 10:01
 * 解释：圆形进度条Dialog
 */
public class ProgressDialogUtil {

    private static volatile ProgressDialogUtil instance;

    private ProgressDialogUtil() {
    }

    public static ProgressDialogUtil getInstance() {
        if (instance == null) {
            synchronized (ProgressDialogUtil.class) {
                if (instance == null) {
                    instance = new ProgressDialogUtil();
                }
            }
        }
        return instance;
    }

    private ProgressDialog pd;

    public void show(Context mContext) {
        try {
            if (pd != null && pd.isShowing()) {
                return;
            }
            pd = new ProgressDialog(mContext);
            pd.setMessage(RxToast.getContext().getString(R.string.dialog_loading));
            pd.setIndeterminate(true);
            pd.setCancelable(false);
            pd.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void show(Context mContext, String message) {
        try {
            pd = new ProgressDialog(mContext);
            pd.setMessage(message);
            pd.setIndeterminate(true);
            pd.setCancelable(false);
            pd.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void showEnd(Context mContext) {
        try {
            pd = new ProgressDialog(mContext);
            pd.setMessage(RxToast.getContext().getString(R.string.dialog_loading));
            WindowManager.LayoutParams params = pd.getWindow().getAttributes();
            pd.getWindow().setGravity(Gravity.BOTTOM);
            pd.setIndeterminate(true);
            pd.setCancelable(false);
            pd.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void dismiss() {
        try {
            if (pd == null) {
                return;
            }
            pd.dismiss();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
