package ai.tech5.digitalid.dialog;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.window.layout.WindowMetrics;
import androidx.window.layout.WindowMetricsCalculator;

import com.tech5.safetynet.R;
import ai.tech5.digitalid.utils.ImageUtils;



public class FacePreviewDialog {

    public static int getScreenWidth(@NonNull Activity activity) {


        WindowMetrics windowMetrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity);

        return windowMetrics.getBounds().width();


    }


    public void showPreviewDialog(Activity activity, byte[] faceImageBytes, PreviewDialogListener listener) {
        try {
            Dialog previewDialog = new Dialog(activity, android.R.style.Theme_Light);
            previewDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            View view = LayoutInflater.from(activity).inflate(R.layout.preview_dialog_layout, null);

            previewDialog.setContentView(view);
            WindowManager.LayoutParams layoutParams = previewDialog.getWindow().getAttributes();
            previewDialog.getWindow().setLayout(MATCH_PARENT, MATCH_PARENT);

            previewDialog.getWindow().setAttributes(layoutParams);
            previewDialog.setCancelable(true);
            ImageView previewImage = view.findViewById(R.id.iv_preview_image);


            AppCompatButton btnRetake = view.findViewById(R.id.btn_retake);
            AppCompatButton btnDone = view.findViewById(R.id.btn_done);

            int mScreenWidth = getScreenWidth(activity);
            previewImage.getLayoutParams().width = (int) (mScreenWidth * 0.5);


            Bitmap faceImg = ImageUtils.convertByteArrayToBitmap(faceImageBytes);

            previewImage.setImageBitmap(faceImg);

            if (faceImg != null) {
                Log.d("TAG", "face image width and height " + faceImg.getWidth() + "X" + faceImg.getHeight());

            }


            btnRetake.setOnClickListener(view1 -> {
                previewDialog.dismiss();


                listener.onRetakeFaceImage();

            });
            btnDone.setOnClickListener(view1 -> {
                previewDialog.dismiss();

                listener.onAcceptFaceImage();
            });
            previewDialog.show();
        } catch (Exception e) {
            Log.e("TAG", "capturePhoto", e);
        }
    }
}
