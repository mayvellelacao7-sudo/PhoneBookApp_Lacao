package com.example.phonebookapp_lacao;

import android.Manifest;
import android.content.ContentProviderOperation;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.phonebookapp_lacao.databinding.ActivityMainBinding;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;

    private static final int WRITE_CONTACTS_PERMISSION_CODE = 100;
    private static final int IMAGE_PICK_GALLERY_CODE = 101;

    private final String[] contactPermissions = {
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    private Uri image_uri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.thumbnailIv.setOnClickListener(view -> openGalleryIntent());

        binding.buttonSave.setOnClickListener(view -> saveContact());

        checkPermissions();
    }

    private void checkPermissions() {
        if (!hasPermissions()) {
            ActivityCompat.requestPermissions(this, contactPermissions, WRITE_CONTACTS_PERMISSION_CODE);
        }
    }

    private boolean hasPermissions() {
        for (String permission : contactPermissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return true;
    }

    private void openGalleryIntent() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IMAGE_PICK_GALLERY_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICK_GALLERY_CODE && resultCode == RESULT_OK && data != null) {
            image_uri = data.getData();
            binding.thumbnailIv.setImageURI(image_uri);
        }
    }

    private void saveContact() {

        if (!hasPermissions()) {
            Toast.makeText(this, "Permissions required", Toast.LENGTH_SHORT).show();
            checkPermissions();
            return;
        }

        String firstName = binding.firstNameEt.getText().toString().trim();
        String lastName = binding.lastNameEt.getText().toString().trim();
        String phone = binding.phoneMobileEt.getText().toString().trim();
        String email = binding.emailEt.getText().toString().trim();

        String name = firstName + " " + lastName;

        if (firstName.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "First name and phone are required", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<ContentProviderOperation> ops = new ArrayList<>();

        ops.add(ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                .build());

        ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name)
                .build());

        ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE,
                        ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                .build());

        if (!email.isEmpty()) {
            ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                    .withValue(ContactsContract.Data.MIMETYPE,
                            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE)
                    .withValue(ContactsContract.CommonDataKinds.Email.DATA, email)
                    .withValue(ContactsContract.CommonDataKinds.Email.TYPE,
                            ContactsContract.CommonDataKinds.Email.TYPE_WORK)
                    .build());
        }

        try {

            getContentResolver().applyBatch(ContactsContract.AUTHORITY, ops);

            Toast.makeText(this, "Contact saved successfully!", Toast.LENGTH_SHORT).show();

            binding.firstNameEt.setText("");
            binding.lastNameEt.setText("");
            binding.phoneMobileEt.setText("");
            binding.phoneHomeEt.setText("");
            binding.emailEt.setText("");
            binding.addressEt.setText("");

            binding.thumbnailIv.setImageResource(android.R.drawable.ic_menu_camera);

            image_uri = null;

        } catch (Exception e) {

            Toast.makeText(this,
                    "Error saving contact: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();

            e.printStackTrace();
        }
    }
}