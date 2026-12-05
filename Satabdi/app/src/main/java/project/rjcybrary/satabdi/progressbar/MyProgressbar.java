package project.rjcybrary.satabdi.progressbar;


import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;

import project.rjcybrary.satabdi.R;


public class MyProgressbar extends Dialog {
    private Dialog alertDialog;
    //    private AlertDialog alertDialog;

    public MyProgressbar(Context context) {
        super(context);
        alertDialog = new Dialog(context);
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        alertDialog.setContentView(R.layout.progress_dialog);

//        LayoutInflater li = LayoutInflater.from(context);
//        View updateDialog = li.inflate(R.layout.progress_dialog, null);
//        AlertDialog.Builder alert = new AlertDialog.Builder(context);
//        alert.setView(updateDialog);
//        alertDialog = alert.create();
//        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    public void setCancelable(boolean cancelable) {
        alertDialog.setCancelable(cancelable);
    }

    public void show() {
        alertDialog.show();
    }

    public void hide() {
        alertDialog.dismiss();
    }

    public void dismiss() {
        alertDialog.dismiss();
    }

    public void cancel() {
        alertDialog.cancel();
    }

}

