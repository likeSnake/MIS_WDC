package com.example.newdemo.dialog_privacy;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

/**
 * jcl
 * 2025/10/24
 */
public class DialogUtil {
    // 定义回调接口
    public interface InputDialogCallback {
        void onConfirm(String input);
        void onCancel();
    }

    // 在 Activity 或工具类中添加这个方法
    public static void showInputDialog(Context context,
                                 String title,
                                 String initialText,
                                 final InputDialogCallback callback) {
        // 创建一个 EditText
        final EditText input = new EditText(context);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER); // 可根据需要改为 TYPE_CLASS_NUMBER 等
        input.setText(initialText == null ? "" : initialText);
        input.setSelection(input.getText().length());

        // 可选：设置 padding
        int pad = (int) (context.getResources().getDisplayMetrics().density * 12);
        input.setPadding(pad, pad, pad, pad);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setView(input);

        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String text = input.getText() == null ? "" : input.getText().toString();
                if (callback != null) callback.onConfirm(text);
                dialog.dismiss();
            }
        });

        builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (callback != null) callback.onCancel();
                dialog.dismiss();
            }
        });

        final AlertDialog dialog = builder.create();

        // 可选：打开键盘（在 show 之后）
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                input.requestFocus();
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        });

        dialog.show();
    }

}
