package com.example.testapp; // 替换为你的项目实际包名

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etInput;
    private TextView tvNote;
    private Button btnSave;
    private Button btnLoad;
    private static final String FILE_NAME = "note.txt";
    private static final String TAG = "NoteApp";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 绑定控件
        etInput = findViewById(R.id.et_input);
        tvNote = findViewById(R.id.tv_note);
        btnSave = findViewById(R.id.btn_save);
        btnLoad = findViewById(R.id.btn_load);

        // 保存按钮：改为追加模式，不覆盖旧笔记
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputContent = etInput.getText().toString();
                if (inputContent.isEmpty()) {
                    Toast.makeText(MainActivity.this, "请输入笔记内容再保存", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 可选：添加时间戳，区分每条笔记的保存时间
                String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
                String noteWithTime = "【" + timeStamp + "】\n" + inputContent + "\n\n"; // 换行分隔，更清晰

                try {
                    // 关键修改：将 MODE_PRIVATE 改为 MODE_APPEND（追加模式）
                    FileOutputStream fos = openFileOutput(FILE_NAME, MODE_APPEND);
                    fos.write(noteWithTime.getBytes("UTF-8"));
                    fos.flush();
                    fos.close();
                    Toast.makeText(MainActivity.this, "保存成功（已追加到历史笔记）", Toast.LENGTH_SHORT).show();
                    etInput.setText("");
                } catch (IOException e) {
                    Log.e(TAG, "保存失败：" + e.getMessage());
                    Toast.makeText(MainActivity.this, "保存失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // 读取按钮：读取所有历史笔记（无变化，自动读取完整文件内容）
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    FileInputStream fis = openFileInput(FILE_NAME);
                    int fileLength = fis.available();
                    byte[] contentBytes = new byte[fileLength];
                    fis.read(contentBytes);
                    fis.close();

                    String noteContent = new String(contentBytes, "UTF-8");
                    Log.d(TAG, "读取到所有笔记内容：" + noteContent);
                    tvNote.setText("所有保存的笔记：\n\n" + noteContent);
                    Toast.makeText(MainActivity.this, "读取成功！", Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    Log.d(TAG, "暂无保存的笔记：" + e.getMessage());
                    tvNote.setText("所有保存的笔记：\n\n暂无任何保存的笔记");
                    Toast.makeText(MainActivity.this, "暂无保存的笔记", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}