package ai.tech5.digitalid.dialog;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.tech5.safetynet.R;


/**
 * Диалог открытия файла. Позволяет задавать стартовую директорию,
 * фильтр расширений и лисенер для получения возвращаемого файла.
 *
 * @author
 */
public class OpenFileDialog extends Dialog implements OnClickListener {
    private static final String FILE_KEY = "filename";
    private static final String IMAGE_KEY = "fileimage";
    private static final String TAG = "OpenFileDialog";
    private File currentDir = new File("/");
    private ListView view = null;
    private FilenameFilter filter = null;

    /**
     * Конструктор.
     *
     * @param context  контекст, в котором запускается диалог.
     * @param dir      стартовая директория.
     * @param fileExt  фильтр расширений, которые должны быть отображены. Если пуст - отображается все.
     * @param listener лисенер для возвращаемого файла.
     */
    public OpenFileDialog(Context context, String dir, String[] fileExt, OnFileSelectedListener listener) {
        super(context);
        init(dir, fileExt, listener);
    }

    /**
     * Инициализирует компоненты диалога.
     */
    private void init(String dir, String[] fileExt, OnFileSelectedListener listener) {
        OnFileSelectedListener  onFileSelectedListener = listener;

        if (dir != null && new File(dir).exists())
            currentDir = new File(dir);

        prepareFileFilter(fileExt);

        setContentView(R.layout.ofd_layout);


        setTitle(R.string.ofd_title);

        view = findViewById(R.id.ofd_list);
        browseTo(currentDir);

        view.setOnItemClickListener(
				(a, v, position, id) -> {
					Map<String, String> listitem = (Map<String, String>) a.getItemAtPosition(position);
					String text = listitem.get(FILE_KEY);
					File file = new File(currentDir.getAbsolutePath() + File.separator + text);
					if (!browseTo(file) && onFileSelectedListener != null) {

						onFileSelectedListener.onFileSelected(file);
						dismiss();
					}
				});

        Button upButton = (Button) findViewById(R.id.ofd_go_up);
        upButton.setOnClickListener(this);
    }

    public void onClick(View v) {
        browseUp();
    }

    /**
     * Настраивает фильтр расширений отображаемых файлов.
     */
    private void prepareFileFilter(final String[] ext) {
        if (ext == null)
            return;

        filter =
				(dir, filename) -> {
					if (new File(dir + File.separator + filename).isDirectory())
						return true;
					for (String e : ext) {
						if (filename.endsWith(e))
							return true;
					}
					return false;
				};
    }

    /**
     * Переход к указанной директории.
     *
     * @param dir директория для отображения.
     * @return true - если перешли к директории, false - если попали на файл.
     */
    private boolean browseTo(File dir) {
        if (!dir.isDirectory()) {
            return false;
        } else {
            if (!fillListView(dir))
                return true; // Р’С‹С…РѕРґРёРј РёР· С„СѓРЅРєС†РёРё РЅРёС‡РµРіРѕ РЅРµ РјРµРЅСЏСЏ, РѕСЃС‚Р°РІР»СЏСЏ currentDir РєР°Рє РµСЃС‚СЊ.
            currentDir = dir;
            TextView pathView = findViewById(R.id.ofd_current_path);
            pathView.setText(currentDir.getAbsolutePath());
            return true;
        }
    }

    /**
     * Возврат в директорию на уровень выше.
     */
    private void browseUp() {
        if (currentDir.getParentFile() != null)
            browseTo(currentDir.getParentFile());
    }

    /**
     * Заполняет список отображения элементами (файлами и директориями) из переданной директории.
     */
    private boolean fillListView(File dir) {
        ArrayList<Map<String, ?>> list = new ArrayList<>();
        ArrayList<Map<String, ?>> listDirs = new ArrayList<>();
        ArrayList<Map<String, ?>> listFiles = new ArrayList<>();
        String[] files = null;
        try {
            files = filter != null ? dir.list(filter) : dir.list();
        } catch (SecurityException e) {
            handleException(e);
        }

        if (files == null)
            return false;

        ArrayList<String> fileList = new ArrayList<>(files.length);
		fileList.addAll(Arrays.asList(files));

        Collections.sort(fileList);
        for (int i = 0; i < fileList.size(); i++) {
            files[i] = fileList.get(i);
        }


        for (String file : files) {
            Map<String, Object> itemDirs = new HashMap<>();
            Map<String, Object> itemFiles = new HashMap<>();
            boolean isDir = new File(dir.getAbsolutePath() + File.separator + file).isDirectory();
            if (isDir) {
                itemDirs.put(FILE_KEY, file);
                int imageid = R.drawable.ic_osdialogs_dir;
                itemDirs.put(IMAGE_KEY, imageid);
                listDirs.add(itemDirs);
            } else {
                itemFiles.put(FILE_KEY, file);
                int imageid = R.drawable.ic_osdialogs_file;
                itemFiles.put(IMAGE_KEY, imageid);
                listFiles.add(itemFiles);
            }
        }
        list.addAll(listDirs);
        list.addAll(listFiles);

        SimpleAdapter adapter = new SimpleAdapter(getContext(),
                list,
                R.layout.ofd_list_item,
                new String[]{FILE_KEY, IMAGE_KEY},
                new int[]{R.id.ofd_item_text, R.id.ofd_item_image});
        view.setAdapter(adapter);
        return true;
    }

    /**
     * Обрабатывает исключение: логирует, выводит уведомление пользователю.
     */
    private void handleException(Exception ex) {
        Log.e(TAG, ex.getMessage());
    }

    /**
     * Интерфейс лисенера для получения файла.
     */
    public interface OnFileSelectedListener {
        void onFileSelected(File f);
    }
}
