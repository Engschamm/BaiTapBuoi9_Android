package org.coolstytes.contactdemo;

import android.Manifest;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_READ_CONTACTS_CODE = 100;
    private ListView listViewContacts;
    private ArrayList<String> contactsList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Ánh xạ View và khởi tạo ListView
        listViewContacts = findViewById(R.id.listViewContacts);
        contactsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, contactsList);
        listViewContacts.setAdapter(adapter);

        // 2. Kiểm tra và xin quyền đọc danh bạ (Runtime Permission)
        checkAndRequestPermission();
    }

    private void checkAndRequestPermission() {
        // Kiểm tra xem đã có quyền READ_CONTACTS chưa
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            // Nếu chưa có, tiến hành yêu cầu người dùng cấp quyền
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_READ_CONTACTS_CODE);
        } else {
            // Nếu đã có quyền, tiến hành đọc danh bạ ngay
            readContacts();
        }
    }

    // 3. Xử lý kết quả sau khi người dùng chọn Cho phép / Từ chối
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_READ_CONTACTS_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Người dùng đồng ý cấp quyền
                Toast.makeText(this, "Đã cấp quyền đọc danh bạ", Toast.LENGTH_SHORT).show();                readContacts();
            } else {
                // Người dùng từ chối
                Toast.makeText(this, "Bạn đã từ chối quyền truy cập danh bạ", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 4. Hàm đọc danh bạ bằng ContentResolver
    private void readContacts() {
        ContentResolver contentResolver = getContentResolver();

        // URI để lấy danh sách các Contact
        Uri uri = ContactsContract.Contacts.CONTENT_URI;

        // Thực hiện câu lệnh query
        Cursor cursor = contentResolver.query(uri, null, null, null, null);

        if (cursor != null && cursor.getCount() > 0) {
            // Duyệt qua từng dòng dữ liệu (từng người trong danh bạ)
            while (cursor.moveToNext()) {
                // Lấy ID và Tên của Contact
                int idIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);
                int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);
                int hasPhoneIndex = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER);

                String id = cursor.getString(idIndex);
                String name = cursor.getString(nameIndex);
                int hasPhoneNumber = Integer.parseInt(cursor.getString(hasPhoneIndex));

                // Nếu Contact này CÓ lưu số điện thoại (> 0)
                if (hasPhoneNumber > 0) {
                    // Query tiếp vào bảng Phone để lấy số điện thoại tương ứng với ID vừa lấy
                    Uri phoneUri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
                    String selection = ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?";
                    String[] selectionArgs = new String[]{id};

                    Cursor phoneCursor = contentResolver.query(phoneUri, null, selection, selectionArgs, null);

                    if (phoneCursor != null) {
                        while (phoneCursor.moveToNext()) {
                            int numberIndex = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                            String phoneNumber = phoneCursor.getString(numberIndex);

                            // Đưa dữ liệu vào danh sách
                            String contactInfo = "Tên: " + name + "\nSố ĐT: " + phoneNumber;
                            contactsList.add(contactInfo);

                            // Đồng thời in ra Logcat theo yêu cầu
                            Log.d("CONTACT_INFO", contactInfo);
                        }
                        phoneCursor.close();
                    }
                }
            }
            cursor.close();

            // Cập nhật lại ListView
            adapter.notifyDataSetChanged();
        } else {
            Toast.makeText(this, "Danh bạ trống!", Toast.LENGTH_SHORT).show();
        }
    }
}