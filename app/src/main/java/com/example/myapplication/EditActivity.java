package com.example.myapplication;

import android.app.Activity;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditActivity extends AppCompatActivity {

    private Person mPerson;

    private EditText mFirstEditText;
    private EditText mLastEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mPerson = initializePerson();
        if (mPerson == null) {
            Toast.makeText(this, "Could not load person", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setContentView(R.layout.activity_edit);
        mFirstEditText = findViewById(R.id.first);
        mLastEditText = findViewById(R.id.last);
        mFirstEditText.setText(mPerson.first);
        mLastEditText.setText(mPerson.last);
        findViewById(R.id.save).setOnClickListener(view -> save());
        findViewById(R.id.discard).setOnClickListener(view -> discard());
    }

    private Person initializePerson() {
        Intent intent = getIntent();
        if (Intent.ACTION_INSERT.equals(intent.getAction())) {
            return new Person();
        } else {
            // Load existing person from content provider
            long id;
            try {
                id = ContentUris.parseId(intent.getData());
            } catch (NumberFormatException e) {
                return null;
            }
            Uri uri = ContentUris.withAppendedId(PeopleProvider.PEOPLE_ID_URI_BASE, id);
            Cursor cursor = getContentResolver().query(uri, Person.Columns.ALL, null, null, null);
            if (cursor == null || !cursor.moveToFirst()) {
                return null;
            }
            return new Person(cursor);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.edit_person, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if(id == R.id.menu_save) {
            save();
        } else {
            discard();
        }
        return super.onOptionsItemSelected(item);
    }

    private void save() {
        mPerson.first = mFirstEditText.getText().toString();
        mPerson.last = mLastEditText.getText().toString();

        ContentValues values = new ContentValues();
        mPerson.populateValues(values);

        if (mPerson.id == -1) {
            getContentResolver().insert(PeopleProvider.PEOPLE_URI, values);
        } else {
            Uri uri = ContentUris.withAppendedId(PeopleProvider.PEOPLE_ID_URI_BASE, mPerson.id);
            getContentResolver().update(uri, values, null, null);
        }

        setResult(Activity.RESULT_OK);
        finish();
    }

    private void discard() {
        setResult(Activity.RESULT_CANCELED);
        finish();
    }
}