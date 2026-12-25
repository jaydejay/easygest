package com.jay.easygest.outils;

import static com.jay.easygest.outils.VariablesStatique.MY_PERMISSIONS_REQUEST_SEND_SMS;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;

import com.jay.easygest.R;
import com.jay.easygest.controleur.SmsSendercontrolleur;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.model.ArticlesModel;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.model.SmsnoSentModel;
import com.jay.easygest.vue.SmsSenderActivity;

import java.io.ByteArrayOutputStream;
import java.sql.Timestamp;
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
            e.printStackTrace();

        }
        // En cas d'erreur de format, on remplace au moins les tirets par des points
        return dateStr.replace("-", ".");
    }

    @Nullable
    private static Date getDate(String dateStr) throws ParseException {
        String separator1 = "-";
        String separator2 = "/";
        String separator3 = ".";
        String la_date = "";
        if (dateStr.contains(separator2)){
            la_date = dateStr.replace(separator2,separator1);
        }
        if (dateStr.contains(separator3)){
            la_date = dateStr.replace(separator3,separator1);

        }
        if (dateStr.contains(separator1)){
            la_date = dateStr;
        }
        SimpleDateFormat formatEntree = new SimpleDateFormat("dd-MM-yyyy", Locale.FRANCE);
        return formatEntree.parse(la_date.trim());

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

    public static Bitmap getBitmapFromDrawable(Context context, int drawableId) {
        if (context == null) {
            return null;
        }
        Drawable drawable = ContextCompat.getDrawable(context, drawableId);
        if (drawable == null) {
            return null;
        }
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        Bitmap bitmap = Bitmap.createBitmap(
                drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : 1,
                drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : 1,
                Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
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

    public static String apppkeygenerator(String appnumber){
        int c1 =Integer.parseInt(String.valueOf(appnumber.charAt(0)));
        int c2 =Integer.parseInt(String.valueOf(appnumber.charAt(1)));
        int c3 =Integer.parseInt(String.valueOf(appnumber.charAt(2)));
        int c4 =Integer.parseInt(String.valueOf(appnumber.charAt(3)));

        int n =5;
        //initialisation des trois zones du code a 5 lettres
        StringBuilder stringBuilder1 = new StringBuilder(n);
        StringBuilder stringBuilder2 = new StringBuilder(n);
        StringBuilder stringBuilder3 = new StringBuilder(n);

        // generation de la premiere zone
        // la premiere lettre est determiner par l'index du premeier number appnuber le redte aleatoire

        stringBuilder1.append(VariablesStatique.STR.charAt(c1));
        stringBuilder1.append(VariablesStatique.STR.charAt(c1+10));
        stringBuilder1.append(VariablesStatique.STR.charAt(c1+20));
        stringBuilder1.append(VariablesStatique.STR.charAt(c1+13));
        stringBuilder1.append(VariablesStatique.STR.charAt(c1+17));

        // generation de la deuxieme zone
        // la deuxieme lettre est determiner par l'index du premeier number appnuber plus deuxieme number appnuber  le redte aleatoire

        stringBuilder2.append(VariablesStatique.STR.charAt(c2+8));
        stringBuilder2.append(VariablesStatique.STR.charAt(c1+c2));
        stringBuilder2.append(VariablesStatique.STR.charAt(c2+15));
        stringBuilder2.append(VariablesStatique.STR.charAt(c2+22));
        stringBuilder2.append("3");

        // generation de la troisieme zone
        // la quatrieme lettre est determiner par l'index du 2  plus  3 number appnuber

        stringBuilder3.append(VariablesStatique.STR.charAt(c3+26));
        stringBuilder3.append(VariablesStatique.STR.charAt(c3+5));
        stringBuilder3.append(VariablesStatique.STR.charAt(c3+14));
        stringBuilder3.append(VariablesStatique.STR.charAt(c3+c4));//
        stringBuilder3.append(VariablesStatique.STR.charAt(c3+23));

        return stringBuilder1+"-"+stringBuilder2+"-"+stringBuilder3;
    }

    public static boolean retrieveAppNumber(String appKey, String appnumber){

        boolean is_app_number_same = false;

        try{

            int app_number1 = Integer.parseInt(String.valueOf(appnumber.charAt(0)));
            int app_number2 = Integer.parseInt(String.valueOf(appnumber.charAt(1)));
            int app_number3 = Integer.parseInt(String.valueOf(appnumber.charAt(2)));
            int app_number4 = Integer.parseInt(String.valueOf(appnumber.charAt(3)));

            String[] zone_array = appKey.split("-");
            String zone1 = zone_array[0];
            int c1 = VariablesStatique.STR.indexOf(zone1.charAt(0)) ;

            String zone2 = zone_array[1];
            int c2 = VariablesStatique.STR.indexOf(zone2.charAt(1))-c1 ;

            String zone3 = zone_array[2];
            int c3 = VariablesStatique.STR.indexOf(zone3.charAt(3));

            if (c1 == app_number1 ){
                if (c2 == app_number2 ){
                    if (c3  == app_number3 + app_number4){
                        is_app_number_same = true;
                    }
                }
            }

        }catch (Exception e){
            // do nothing
        }

        return is_app_number_same;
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



    public static long getDureeLicence(String key ){
        Level level = getLicenceLevel(key);
        Date ladate = new Date();
        Timestamp timestamp = new Timestamp(ladate.getTime());
        long millisecondsToAdd ;
        long duree_licence;
        switch(level) {
            case LOW:
                // code block  licence 2 mois
                 millisecondsToAdd = 3600L * 1000 * 24 * 30 * 2;
                 duree_licence = timestamp.getTime() + millisecondsToAdd;
                break;
            case MEDIUM:
                // code block 6 mois
                millisecondsToAdd = 3600L * 1000 * 24 * 30*6;
                duree_licence = timestamp.getTime() + millisecondsToAdd;
                break;
            case HIGH:
                // code block 12 mois
                millisecondsToAdd = 3600L * 1000 * 24 * 30*12;
                duree_licence = timestamp.getTime() + millisecondsToAdd;
                break;
            case PERMANENT:
                // code block 49 ans
                millisecondsToAdd = 3600L * 1000 * 24 * 30 * 12 * 49;
                duree_licence = timestamp.getTime() + millisecondsToAdd;
                break;
            case FREE:
                // code block 10 jours
                millisecondsToAdd = 3600 * 1000 * 24 * 10;
                duree_licence = timestamp.getTime() + millisecondsToAdd;
                break;
            default:
                // code block

                duree_licence =0;
        }
        return duree_licence;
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


    public static boolean isLicenceExpired(String[] appcredentials){
        Timestamp maintenant  = new Timestamp(new Date().getTime());
        Timestamp duree_licence  = new Timestamp(Long.parseLong(appcredentials[6]));
        return maintenant.after(duree_licence);
    }


    public static boolean verifyApppkeyFree(String appkey, String appnumber){
        boolean is_appkey_free = false;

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

            if (z11 == c1 && z12 == c1+10 && z13 == c1+20 && z14 == c1+13 && z15 == c1+17  ){

                int z21 = VariablesStatique.STR.indexOf(zone2.charAt(0)) ;
                int z22 = VariablesStatique.STR.indexOf(zone2.charAt(1)) ;
                int z23 = VariablesStatique.STR.indexOf(zone2.charAt(2)) ;
                int z24 = VariablesStatique.STR.indexOf(zone2.charAt(3)) ;
                int z25 = 3 ;

                if (z21 == c2+8 && z22 == c1+c2 && z23 == c2+15 && z24 == c2+22 && z25 == 3 ){

                    int z31 = VariablesStatique.STR.indexOf(zone3.charAt(0)) ;
                    int z32 = VariablesStatique.STR.indexOf(zone3.charAt(1)) ;
                    int z33 = VariablesStatique.STR.indexOf(zone3.charAt(2)) ;
                    int z34 = VariablesStatique.STR.indexOf(zone3.charAt(3)) ;
                    int z35 = VariablesStatique.STR.indexOf(zone3.charAt(4)) ;

                    if (z31 == c3+26 && z32 == c3+5 && z33 == c3+14 && z34 == c3+c4 && z35 == c3+23){
                        is_appkey_free = true;
                    }

                }

            }
        }
        }catch (Exception e){
            // do nohing
        }
        return is_appkey_free;
    }


    public static boolean verifyApppkeyLow(String appkey, String appnumber){
        boolean is_appkey_low = false;

       try {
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
            int z13 = 1 ;
            int z14 = VariablesStatique.STR.indexOf(zone1.charAt(3)) ;
            int z15 = VariablesStatique.STR.indexOf(zone1.charAt(4)) ;

            if (z11 == c1 && z13 == 1 && z15 == c1+7  ){
                if (z14 == z12+3 || z14 == z12 - 10  ){

                    int z21 = VariablesStatique.STR.indexOf(zone2.charAt(0)) ;
                    int z22 = VariablesStatique.STR.indexOf(zone2.charAt(1)) ;
                    int z23 = VariablesStatique.STR.indexOf(zone2.charAt(2)) ;
                    int z24 = VariablesStatique.STR.indexOf(zone2.charAt(3)) ;
                    int z25 = VariablesStatique.STR.indexOf(zone2.charAt(4)) ;

                    if (z21 == c2+4 && z22 == c1+c2 && z25 ==c2+16 ){

                        if (z24 == z23+10 || z24 == z23-10){

                            int z31 = VariablesStatique.STR.indexOf(zone3.charAt(0)) ;
                            int z32 = VariablesStatique.STR.indexOf(zone3.charAt(1)) ;
                            int z33 = VariablesStatique.STR.indexOf(zone3.charAt(2)) ;
                            int z34 = VariablesStatique.STR.indexOf(zone3.charAt(3)) ;
                            int z35 = VariablesStatique.STR.indexOf(zone3.charAt(4)) ;

                            if ( z33 == c3+19 && z34 == c3+c4 && z35 == c3+21){

                                if (  z32 == z31 + 14 || z32 == z31-10){

                                    is_appkey_low = true;
                                }

                            }
                        }


                    }
                }


            }
        }

   }catch (Exception e){
           // do nohing
           return false;
   }


        return is_appkey_low;
    }


    public static boolean verifyApppkeyMedium(String appkey, String appnumber){
        boolean is_appkey_medium = false;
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

                if (z11 == c1 && z12 == c1+25 && z14 == c1+1 ){

                    if (z15 == z13-11 || z15 == z13 + 9  ){

                        int z21 = 7 ;
                        int z22 = VariablesStatique.STR.indexOf(zone2.charAt(1)) ;
                        int z23 = VariablesStatique.STR.indexOf(zone2.charAt(2)) ;
                        int z24 = VariablesStatique.STR.indexOf(zone2.charAt(3)) ;
                        int z25 = VariablesStatique.STR.indexOf(zone2.charAt(4)) ;

                        if (z21 == 7 && z22 == c1+c2 && z23 == c3+20 ){
                            if (z25 == z24-9 || z25 == z24 + 7  ){

                                int z31 = VariablesStatique.STR.indexOf(zone3.charAt(0)) ;
                                int z32 = VariablesStatique.STR.indexOf(zone3.charAt(1)) ;
                                int z33 = VariablesStatique.STR.indexOf(zone3.charAt(2)) ;
                                int z34 = VariablesStatique.STR.indexOf(zone3.charAt(3)) ;
                                int z35 = VariablesStatique.STR.indexOf(zone3.charAt(4)) ;

                                if ( z33 == c4+24 && z34 == c3+c4 && z35 == c2+20){
                                    if (z32 == z31-15 || z32 == z31+12 ){
                                        is_appkey_medium = true;
                                    }

                                }
                            }

                        }
                    }

                }
            }
        } catch (NumberFormatException e) {
            // do nothing
        }

        return is_appkey_medium;
    }

    public static boolean verifyApppkeyHigh(String appkey, String appnumber){
        boolean is_appkey_high = false;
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

                if (z11 == c1 && z13 == c2+17 && z14 == c1+19 ){

                    if (z15 == z12-7 || z15 == z12 + 13  ){


                        int z21 = VariablesStatique.STR.indexOf(zone2.charAt(0)) ;
                        int z22 = VariablesStatique.STR.indexOf(zone2.charAt(1)) ;
                        int z23 = VariablesStatique.STR.indexOf(zone2.charAt(2)) ;
                        int z24 = VariablesStatique.STR.indexOf(zone2.charAt(3)) ;
                        int z25 = VariablesStatique.STR.indexOf(zone2.charAt(4)) ;

                        if ( z22 == c1+c2 && z24 == c1+11 && z25 == c4+c2){
                            if (z23 == z21-16 || z23 == z21 + 5  ){

                                int z31 = VariablesStatique.STR.indexOf(zone3.charAt(0)) ;
                                int z32 = 5;
                                int z33 = VariablesStatique.STR.indexOf(zone3.charAt(2)) ;
                                int z34 = VariablesStatique.STR.indexOf(zone3.charAt(3)) ;
                                int z35 = VariablesStatique.STR.indexOf(zone3.charAt(4)) ;

                                if (z32 == 5 && z34 == c3+c4 && z35 == c3+13){

                                    if (z31 == z33-6 || z31 == z33+6  ){
                                        is_appkey_high = true;
                                    }

                                }
                            }

                        }

                    }

                }
            }
        } catch (NumberFormatException e) {
            //do nothing
        }

        return is_appkey_high;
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

    public static void checkProductKey(NavController navController, AppKessModel appKessModel ) {
        if (appKessModel != null) {
            String appKey = appKessModel.getApppkey();
            String appNumber = String.valueOf(appKessModel.getAppnumber());
            if (!MesOutils.isKeyvalide(appKey, appNumber)) {
                navController.navigate(R.id.nav_upgrade_app);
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

    public static void grantStorageAndAccountPermission(Context context,int requestcode) {
        if (ActivityCompat.checkSelfPermission(context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        Manifest.permission.GET_ACCOUNTS) !=
                        PackageManager.PERMISSION_GRANTED

        ) {
            ActivityCompat.requestPermissions((Activity)context,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.GET_ACCOUNTS},
                    requestcode);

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

    public static String formaterNumeroTelephone(String telephone) {
        if (telephone.isEmpty()) return "";
        // Garde uniquement les chiffres (supprime espaces, tirets, parenthèses, +)
        var chiffres = telephone.replace("[^0-9]", "");

        // Si le numéro commence par 00225, on retire 00
        if (chiffres.startsWith("00225")) {
            chiffres = chiffres.substring(2);
        }

        // Si le numéro fait 10 chiffres (ex: 0708091011), on ajoute +225
       if (chiffres.length() == 10) {
            return   "+225$chiffres";
        } else if (chiffres.startsWith("225") && chiffres.length() == 13) {
           return "+$chiffres";
        } else {
           return "+225$chiffres";
        }
    }





}
