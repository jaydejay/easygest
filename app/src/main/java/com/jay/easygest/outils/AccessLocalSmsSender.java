package com.jay.easygest.outils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.jay.easygest.model.ClientModel;
import com.jay.easygest.model.SmsnoSentModel;

import java.util.ArrayList;


public class AccessLocalSmsSender {

    public static final String SMSFAILLED = "smsfailled";
    public static final String CLIENTID = "clientid";
public static final String MESSAGE = "message";
    public static final String SMSID = "smsid";
    private final MySqliteOpenHelper accessBD;
    private SQLiteDatabase db;
//    private final Context context;
    private final AccessLocalClient accessLocalClient;

    public AccessLocalSmsSender(Context context) {
//        this.context = context;
     accessBD =  MySqliteOpenHelper.getInstance(context,null);
     accessLocalClient = new AccessLocalClient(context);
    }

    public boolean insert(SmsnoSentModel smsnoSentModel){
        boolean success;
        Log.d("TAG", "insert: SmsnoSentModel7 " + smsnoSentModel.getClientid());
        Log.d("TAG", "insert: SmsnoSentModel8 " + smsnoSentModel.getMessage());
        Log.d("TAG", "insert: SmsnoSentModel9 " + smsnoSentModel.getSmsid());
        try{
            db = accessBD.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(CLIENTID,smsnoSentModel.getClientid());
            cv.put(MESSAGE,smsnoSentModel.getMessage());
            cv.put(SMSID,smsnoSentModel.getSmsid());
       long rslt = db.insert(SMSFAILLED, null, cv);
        Log.d("TAG", "insert: SmsnoSentModel " + rslt);
        success = rslt != -1;

        }catch (Exception e){
            success=false;
            Log.d("TAG", "insert: SmsnoSentModel ");

        }
        return success;
    }


    public boolean delete(SmsnoSentModel smsnoSentModel){
        boolean success = false;
        try {
            db = accessBD.getWritableDatabase();
            int rslt = db.delete(SMSFAILLED, "id = ?", new String[]{String.valueOf(smsnoSentModel.getId())});
            if (rslt != -1) {
                success = true;
            }
        }catch (Exception e){
            //do nthing
        }
        return success;
    }

    public ArrayList<SmsnoSentModel> listSmsnoSent(){

        db = accessBD.getReadableDatabase();
        ArrayList<SmsnoSentModel> smsnoSentModels = new ArrayList<>();
        try {
            Cursor cursor = db.query(SMSFAILLED,null,"id > 0",null,null,null,null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    int clientId = cursor.getInt(cursor.getColumnIndexOrThrow(CLIENTID));
                    String message = cursor.getString(cursor.getColumnIndexOrThrow(MESSAGE));
                    int smsId = cursor.getInt(cursor.getColumnIndexOrThrow(SMSID));
                    ClientModel client = accessLocalClient.recupUnClient(clientId);
                    SmsnoSentModel sms = new SmsnoSentModel(id, client, message, smsId);
                    smsnoSentModels.add(sms);
                } while(cursor.moveToNext());
                cursor.close();
            }
        }catch (Exception e){
            Log.e("TAG", "listSmsnoSent error: ", e);
        }

      return smsnoSentModels;
    }


}
