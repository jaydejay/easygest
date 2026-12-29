package com.jay.easygest.outils;

import static com.jay.easygest.outils.VariablesStatique.MY_PERMISSIONS_REQUEST_SEND_SMS;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.navigation.NavController;

import com.jay.easygest.controleur.SmsSendercontrolleur;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.model.ArticlesModel;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.model.SmsnoSentModel;
import com.jay.easygest.vue.MainActivity;
import com.jay.easygest.vue.SmsSenderActivity;

import java.io.ByteArrayOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Pattern;


public abstract  class MesOutils {

    public enum Level {
        LOW,
        MEDIUM,
        HIGH,
        FREE,
        PERMANENT,
        INCONNU
    }

    private static final String[] MOIS_SANS_ACCENT = {
            "janv", "fev", "mars", "avr", "mai", "juin",
            "juil", "aout", "sept", "oct", "nov", "dec"
    };

    public static Date convertStringToDate(String ladate){
        String separator1 = "-";
        String separator2 = "/";
        String separator3 = ".";
        String la_date = "";
        if (ladate.contains(separator2)){
            la_date = ladate.replace(separator2,separator1);
        }
        if (ladate.contains(separator3)){
            la_date = ladate.replace(separator3,separator1);

        }
        if (ladate.contains(separator1)){
            la_date = ladate;
        }
        String dateFormat = "dd-MM-yyyy";
        SimpleDateFormat dateFormater = new SimpleDateFormat(dateFormat, Locale.FRANCE);
        Date date ;
        try {
            date = dateFormater.parse(la_date.trim());
        } catch (ParseException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            date = null ;
        }
        return date;
    }


    public static String convertDateToString(Date ladate){
        SimpleDateFormat date = new SimpleDateFormat("dd-MM-yyyy",Locale.FRANCE);
        return date.format(ladate);
    }

    /**
     * Convertit une date "13-12-2026" en "13 dec 2026" (sans accent pour l'encodage GSM-7)
     */
    public static String formaterDatePourSms(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return "";
        }
        try {

            Date date = convertStringToDate(dateStr);
            if (date != null) {
                SimpleDateFormat formatJour = new SimpleDateFormat("dd", Locale.FRANCE);
                SimpleDateFormat formatMois = new SimpleDateFormat("MM", Locale.FRANCE);
                SimpleDateFormat formatAnnee = new SimpleDateFormat("yyyy", Locale.FRANCE);

                String jour = formatJour.format(date);
                int indexMois = Integer.parseInt(formatMois.format(date)) - 1;
                String annee = formatAnnee.format(date);

                return jour + " " + MOIS_SANS_ACCENT[indexMois] + " " + annee;
            }
        } catch ( NumberFormatException | ArrayIndexOutOfBoundsException e) {
            Log.e("formaterDatePourSms", "Erreur lors de la conversion de la date : " + e.getMessage());

        }
        // En cas d'erreur de format, on remplace au moins les tirets par des points
        return dateStr.replace("-", ".");
    }

    public static synchronized byte[] convertBitmapToByterry(Bitmap bitmap){
        if (bitmap == null) {
            return null;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG,40,byteArrayOutputStream);

        return byteArrayOutputStream.toByteArray();
    }

    public static synchronized Bitmap convertByterryToBitmap(byte[] bytearr){
        if (bytearr == null || bytearr.length == 0) {
            return null;
        }
        return BitmapFactory.decodeByteArray(bytearr,0,bytearr.length);
    }


    public static String generateurcodeclt(String base){
        Random random = new Random();
        int chif1 = random.nextInt(10);
        int chif2 = random.nextInt(10);
        int chif3 = random.nextInt(10);
        int chif4 = random.nextInt(10);

        String random_int = chif1+""+chif2+chif3+chif4;

        return base+random_int;
    }


    public static int smsidnumbergenerator(){
        Random random = new Random();
        int chif1 = random.nextInt(10);
        int chif2 = random.nextInt(10);
        int chif3 = random.nextInt(10);
        int chif4 = random.nextInt(10);
        String numletter = chif1+""+chif2+chif3+chif4;
        return Integer.parseInt(numletter);
    }

    public static String apppnumbergenerator(){
        String intergers = "123456789";
        StringBuilder appnumber = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            int index = (int)(intergers.length() * Math.random());
            appnumber.append(intergers.charAt(index));
        }
        return appnumber.toString();

    }

    public static String mdpgenerator(){
        int n=8;
        StringBuilder stringBuilder = new StringBuilder(n);

        for (int i = 0; i < n; i++) {
            int index = (int)(VariablesStatique.STR_MDP.length() * Math.random());
            stringBuilder.append(VariablesStatique.STR_MDP.charAt(index));
        }
        return stringBuilder.toString();
    }

    public  static long getSuppressionDate(long value){
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(value);
        calendar.add(Calendar.MONTH,12);
        return calendar.getTimeInMillis();
    }
    public  static long getSppressionDate2(long value){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            java.time.Instant instant = java.time.Instant.ofEpochMilli(value);
            java.time.LocalDate ladate = instant.atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            java.time.LocalDate date = ladate.plusMonths(12);
            return date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        }else {
         return getSuppressionDate(value);
        }
    }


    public static Level getLicenceLevel(String key){
        Level level = null ;
        try{
            String[] zone_array = key.split("-");
            if (zone_array.length == 3 ){
                String zone1 = zone_array[0];
                String zone2 = zone_array[1];
                String zone3 = zone_array[2];
                if (zone1.length() == 5 && zone2.length() == 5 && zone3.length() == 5  ){

                    String low = String.valueOf(zone1.charAt(2));
                    String medium = String.valueOf(zone2.charAt(0));
                    String free = String.valueOf(zone2.charAt(4));
                    String hight = String.valueOf(zone3.charAt(1));
                    String permanent = String.valueOf(zone3.charAt(4));

                    if (low.equals("1") ){
                        level = Level.LOW;
                    }else {
                        if (medium.equals("7") ){
                            level = Level.MEDIUM;
                        } else {
                            if (free.equals("3") ){
                                level = Level.FREE;
                            }else {
                                if (hight.equals("5") ){
                                    level = Level.HIGH;
                                }else {
                                    if (permanent.equals("9")){
                                        level = Level.PERMANENT;
                                    }else {
                                        level = Level.INCONNU;
                                    }

                                }
                            }
                        }
                    }
                }

            }
        }catch (Exception e){
            //do nothing
            level = Level.INCONNU;
        }
        return level;
    }


    public static boolean verifyApppkeyPermanent(String appkey, String appnumber){
        boolean is_appkey_permanent = false;
        try{

            String[] zone_array = appkey.split("-");
            String zone1 = zone_array[0];
            String zone2 = zone_array[1];
            String zone3 = zone_array[2];
            if (zone1.length() == 5 && zone2.length() == 5 && zone3.length() == 5  ){
                int c1 =Integer.parseInt(String.valueOf(appnumber.charAt(0)));
                int c2 =Integer.parseInt(String.valueOf(appnumber.charAt(1)));
                int c3 =Integer.parseInt(String.valueOf(appnumber.charAt(2)));
                int c4 =Integer.parseInt(String.valueOf(appnumber.charAt(3)));

                int z11 = VariablesStatique.STR.indexOf(zone1.charAt(0)) ;
                int z12 = VariablesStatique.STR.indexOf(zone1.charAt(1)) ;
                int z13 = VariablesStatique.STR.indexOf(zone1.charAt(2)) ;
                int z14 = VariablesStatique.STR.indexOf(zone1.charAt(3)) ;
                int z15 = VariablesStatique.STR.indexOf(zone1.charAt(4)) ;

                if (z11 == c1 && z12 == c1+14 && z13 == c1+20 && z14 == c4+7 && z15 == c3+15 ){

                    int z21 = VariablesStatique.STR.indexOf(zone2.charAt(0)) ;
                    int z22 = VariablesStatique.STR.indexOf(zone2.charAt(1)) ;
                    int z23 = VariablesStatique.STR.indexOf(zone2.charAt(2)) ;
                    int z24 = VariablesStatique.STR.indexOf(zone2.charAt(3)) ;
                    int z25 = VariablesStatique.STR.indexOf(zone2.charAt(4)) ;

                    if ( z21 == c1+c4 && z22 == c1+c2 && z23 == c3+c3 && z24 == c4+c4 && z25 == c2+c2 ){

                        int z31 = VariablesStatique.STR.indexOf(zone3.charAt(0)) ;
                        int z32 = VariablesStatique.STR.indexOf(zone3.charAt(1)) ;
                        int z33 = VariablesStatique.STR.indexOf(zone3.charAt(2)) ;
                        int z34 = VariablesStatique.STR.indexOf(zone3.charAt(3)) ;
                        int z35 = 9 ;

                        if (z31 == c1+c4 && z32 == c3+c4+10 && z33 == c1+c2+15 && z34 == c3+c4 && z35 == 9 ){
                            is_appkey_permanent = true;
                        }

                    }

                }
            }
        } catch (NumberFormatException e) {
            // do nothing
            return false;
        }
        return is_appkey_permanent;
    }


    public static boolean isKeyvalide(String appkey, String appnumber){

        Level level =  MesOutils.getLicenceLevel(appkey);
        boolean success = false;
        try{
            if (level == Level.PERMANENT){
                success = verifyApppkeyPermanent(appkey,appnumber);
            }

        } catch (Exception e) {
           return false;
        }

        return success;
    }

    public static void checkProductKey(NavController navController, AppKessModel appKessModel, Context context) {
        if (appKessModel != null) {
            String appKey = appKessModel.getApppkey();
            String appNumber = String.valueOf(appKessModel.getAppnumber());
            if (!MesOutils.isKeyvalide(appKey, appNumber)) {
                SessionManagement sessionManagement = new SessionManagement(context);
                sessionManagement.saveSession(false);
                Intent intent = new Intent(context, MainActivity.class);
                context.startActivity(intent);
            }
        }
    }



    public static boolean isDataPresent(ArrayList<ClientModel> clients, ArrayList<ArticlesModel> articles){
        boolean is_data_present = false;
        try{
            if (!clients.isEmpty() || (articles.size()-1) > 0 ){
                is_data_present = true;
            }

        } catch (Exception e) {
           return false ;
        }

        return is_data_present;
    }

    public static boolean asDigit(String chaine) {
        return Pattern.compile("\\d").matcher(chaine).find();
    }

    public static void grantSmsPermission(Context context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions((Activity) context,
                    new String[]{Manifest.permission.SEND_SMS},
                    MY_PERMISSIONS_REQUEST_SEND_SMS);
        }
    }


    public static boolean isValidEmail(String email) {
        // Regex RFC 5322
        String regex =
                "^(?:[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+" +
                        "(?:\\.[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+)*" +
                        "|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]" +
                        "|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")" +
                "@" +
                "(?:(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+" +
                "[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?" +
                "|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}" +
        "(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|" +
                "[a-zA-Z0-9-]*[a-zA-Z0-9]:" +
                "(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]" +
                "|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])$";

        return Pattern.matches(regex, email);
    }

    public static void refreshPage(Context context, Activity activityTo) {
        Intent intent = new Intent(context, activityTo.getClass());
        context.startActivity(intent);
    }


    public static void redirectToSmsSender(Context context, SmsnoSentModel sms , int requestCodeResentSms ) {

        Intent intent = new Intent(context, SmsSenderActivity.class);
        intent.putExtra("requestCodeResentSms",requestCodeResentSms);
        intent.putExtra("smsid",sms.getId());
        context.startActivity(intent);
    }

    public static SmsnoSentModel getSmsnoSentModel(Context context,ClientModel client, String messageBody,String objet) {
        SmsSendercontrolleur smsSendercontrolleur =  SmsSendercontrolleur.getSmsSendercotrolleurInstance(context);
        SmsnoSentModel sms = new SmsnoSentModel(client.getId(), messageBody,objet);
        return smsSendercontrolleur.insertSms(sms);
    }

    public static void saveDriveFileSyncedState(Context context, boolean state){
        PreferedServiceHelper preferedServiceHelper = new PreferedServiceHelper(context);
        preferedServiceHelper.saveDriveFileSyncedState(state);
    }


}
