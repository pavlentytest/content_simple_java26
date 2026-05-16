package com.example.myapplication;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class PeopleProvider extends ContentProvider{

    private static class DatabaseHelper extends SQLiteOpenHelper {

        public DatabaseHelper(Context context) {
            super(context, "people.db", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE " + Person.TABLE + " ("
                    + Person.Columns._ID + " INTEGER PRIMARY KEY,"
                    + Person.Columns.FIRST + " TEXT,"
                    + Person.Columns.LAST + " TEXT);");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // Upgrade logic goes here
        }
    }

    private static final String SCHEME = "content://";
    private static final String AUTHORITY = "com.example.myapplication.provider";

    public static final Uri PEOPLE_URI = Uri.parse(SCHEME + AUTHORITY + "/people");
    public static final Uri PEOPLE_ID_URI_BASE = Uri.parse(SCHEME + AUTHORITY + "/people/");

    private static final UriMatcher sUriMatcher;
    private static final int PEOPLE_OP = 1; // List, Insert
    private static final int PEOPLE_ID_OP = 2; // Get, Update, Delete

    static {
        sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        sUriMatcher.addURI(AUTHORITY, "people", PEOPLE_OP);
        sUriMatcher.addURI(AUTHORITY, "people/#", PEOPLE_ID_OP);
    }
    private DatabaseHelper mDbHelper;

    @Override
    public int delete(@NonNull Uri uri, @Nullable String s, @Nullable String[] strings) {
        if (sUriMatcher.match(uri) != PEOPLE_ID_OP) {
            throw new IllegalArgumentException("Invalid URI " + uri);
        }
        long rowId = ContentUris.parseId(uri);
        int count = mDbHelper.getWritableDatabase().delete(
                Person.TABLE,
                Person.Columns._ID + "=" + rowId,
                null);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues contentValues) {
        if (sUriMatcher.match(uri) != PEOPLE_OP) {
            throw new IllegalArgumentException("Invalid URI " + uri);
        }
        long rowId = mDbHelper.getWritableDatabase().insert(Person.TABLE, null, contentValues);
        if (rowId == -1) {
            return null;
        }
        Uri personUri = ContentUris.withAppendedId(PEOPLE_ID_URI_BASE, rowId);
        getContext().getContentResolver().notifyChange(personUri, null);
        return personUri;
    }

    @Override
    public boolean onCreate() {
        return false;
    }

    @Nullable
    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {

        if (mDbHelper == null) {
            mDbHelper = new DatabaseHelper(getContext());
        }

        //SQLiteDatabase db = mDbHelper.getReadableDatabase();

            SQLiteQueryBuilder qb = new SQLiteQueryBuilder();

            qb.setTables(Person.TABLE);
            switch (sUriMatcher.match(uri)) {
                case PEOPLE_OP:
                    break;
                case PEOPLE_ID_OP:
                    qb.appendWhere(Person.Columns._ID + "=" + ContentUris.parseId(uri));
                    break;
                default:
                    throw new IllegalArgumentException("Unknown URI " + uri);
            }


            Cursor c = qb.query(
                    mDbHelper.getReadableDatabase(),
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    sortOrder);

            c.setNotificationUri(getContext().getContentResolver(), uri);
            return c;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues contentValues, @Nullable String s, @Nullable String[] strings) {
        if (sUriMatcher.match(uri) != PEOPLE_ID_OP) {
            throw new IllegalArgumentException("Invalid URI " + uri);
        }
        long rowId = ContentUris.parseId(uri);
        int count = mDbHelper.getWritableDatabase().update(
                Person.TABLE,
                contentValues,
                Person.Columns._ID + "=" + rowId,
                null);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }
}
