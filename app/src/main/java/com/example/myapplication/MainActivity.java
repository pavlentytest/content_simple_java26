package com.example.myapplication;

import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.cursoradapter.widget.SimpleCursorAdapter;
import androidx.fragment.app.FragmentActivity;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;

public class MainActivity extends FragmentActivity implements
        LoaderManager.LoaderCallbacks<Cursor>, AdapterView.OnItemClickListener {

    private static final int PEOPLE_LOADER_ID = 0;

    private ListView mListView;
    private SimpleCursorAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mListView = findViewById(android.R.id.list);
        mListView.setOnItemClickListener(this);
        registerForContextMenu(mListView);
        String[] fromColumns = {
                Person.Columns.FIRST, Person.Columns.LAST
        };
        int[] toViews = {
                android.R.id.text1, android.R.id.text2
        };
        mAdapter = new SimpleCursorAdapter(this,
                android.R.layout.simple_list_item_2, null,
                fromColumns, toViews, 0);
        mListView.setAdapter(mAdapter);
        getSupportLoaderManager().initLoader(PEOPLE_LOADER_ID, null, this);
        findViewById(R.id.button).setOnClickListener(view -> newPerson());
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, @Nullable Bundle args) {
        switch (id) {
            case PEOPLE_LOADER_ID:
                return new CursorLoader(this, PeopleProvider.PEOPLE_URI, Person.Columns.ALL, null, null,
                        Person.Columns.FIRST);
            default:
                return null;
        }
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor data) {
        mAdapter.swapCursor(data);
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {
        mAdapter.swapCursor(null);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.people, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_new) {
            newPerson();
            return true;
        }
        return false;
    }

    private void newPerson() {
        Intent intent = new Intent(this, EditActivity.class);
        intent.setAction(Intent.ACTION_INSERT);
        intent.setData(PeopleProvider.PEOPLE_URI);
        startActivity(intent);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        editPerson(id);
    }

    private void editPerson(long id) {
        Intent intent = new Intent(this, EditActivity.class);
        intent.setAction(Intent.ACTION_EDIT);
        intent.setData(ContentUris.withAppendedId(PeopleProvider.PEOPLE_ID_URI_BASE, id));
        startActivity(intent);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        Person person = new Person((Cursor) mListView.getItemAtPosition(info.position));
        menu.setHeaderTitle(person.first + " " + person.last);
        getMenuInflater().inflate(R.menu.people_context, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (item.getItemId() == R.id.menu_delete) {
            deletePerson(info.id);
            return true;
        }
        return false;
    }
    private void deletePerson(long id) {
        Uri uri = ContentUris.withAppendedId(PeopleProvider.PEOPLE_ID_URI_BASE, id);
        getContentResolver().delete(uri, null, null);
    }
}