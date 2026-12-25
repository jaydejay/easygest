package com.jay.easygest.outils;

public abstract class VariablesStatique {
    public static final String MESSAGE_DE_SECURITE = "votre compte à été reactivé" + "\n"
            + "cela est dû peut être à une tentative frauduleuse de connection" + "\n"
            + "continué de toujours bien garder vos identifiants secrets" + "\n"
            + "ne les communiqués en aucun cas à personne" + "\n"
            + "de préference il est conseillé de changer" + "\n"
            + "votre mot de passe toutes les semaines" + "\n"
            + "et surtout faite attention à qui vous remettez votre telephone" + "\n"
            + "il est recommandé de toujours configurer le verrouillage" + "\n"
            + "de votre téléphone avec un mot de passe ou un schema";


    public static final String DRIVE_FILE_ID = "drive_file_id";
    public static final String DRIVE_FILE_STATE = "drive_file_state";
    public static final String DEV_NOTIFY_STATE = "dev_notify_state";
    public static final String DRIVE_SHARED_PREF_NAME = "drive_uploaded_data";

    public static final String AUTH_SHARED_PREF_COMPTE_CREATED = "is_compte_utilisateur_created";
    public static final String AUTH_SHARED_PREF_KEY_ACTIVATED = "is_key_activated";

    public static final String AUTH_SHARED_PREF_LICENCE_STATUS = "is_licence_expired";
    public static final String APPNUMBER = "appnumber";

    public static final String name = "gestioncredit.db";
    public static final int databaseversion = 1;

    public static final String TABLE_UTILISATEUR = "utilisateur";
    public static final String TABLE_APPPKES = "APPPKES";
    public static final String TABLE_VERSEMENT = "versement";
    public static final String TABLE_CLIENT = "client";
    public static final String TABLE_CREDIT = "credit";
    public static final String TABLE_ACCOUNT = "account";
    public static final String TABLE_INFO = "infos";
    public static final String TABLE_SMSFAILLED = "smsfailled";
    public static final String TABLE_VERSEMENTACC = "versementacc";
    public static final String TABLE_ARTICLE = "articles";
    public static final String TABLE_IMAGE = "image";
    public static final String CLIENTID = "clientid";
    public static final String VERSEMENTS = "versements";
    public static final String ARTICLE_1 = "article1";
    public static final String ARTICLE_2 = "article2";

    public static final String SOMMECREDIT = "sommecredit";
    public static final String RESTE = "reste";
    public static final String DATECREDIT = "datecredit";

    public static final String ID = "id";
    public static final String NUMEROCREDIT = "numerocredit";
    public static final String NBRCREDIT = "nbrcredit";
    public static final String TOTALCREDIT = "totalcredit";
    public static final String SOLDEDAT = "soldedat";
    public static final String DESIGNATION = "designation";
    public static final String PRIX = "prix";
    public static final String QUANTITE = "quantite";
    public static final String DESCRIPTION = "description";
    public static final String SETTING_SHARED_PREF_NAME = "setting_shared";
    public static final String AUTH_SHARED_PREF_NAME = "auth_shared";
    public static final String AUTH_SHARED_PREF_IS_AUTHENTICATED = "is_authenticated";
    public static final String SETTING_SHARED_PREF_VARIABLE = "setting_password";
    public static final String CHOISIR_UN_ARTICLE = "Choisir un article";
    public static final int MY_PERMISSIONS_REQUEST_SEND_SMS = 1;
    public static final int MY_PERMISSIONS_REQUEST_SEND_SMS_2 = 2;
    public static final String MY_SALT = "h4tTC5iHP75EdcLf";
    public static final String EMULATEUR_2_TELEPHONE = "5556";
    public static final String EMULATEUR_1_TELEPHONE = "5554";
    public static final String DATABASE_NAME = "gestioncredit.db";
    public static final String BACKUP_DATABASE_NAME = "easygestdata.db";
    public static final String DEVELOPER_PHONE = "+2250556287703";
//    public static final String DEVELOPER_PHONE = "+2250707156601";
    public static final String AUTH_SHARED_PREF_AGENCE_CREATED = "is_agence_created";

    public static String  STR = "ABCD1EF3GH0IJKL2MNOP4QRST6UVWX5YZ789";
    public static String STR_MDP = "ABCD1EF3GH0IJKL2MNOP4QRST6UVWX5YZ789abcdefghijklmnopqrstuvwxyz";
    public static String OK_BUTTON = "✅";

    public static String ECHEC_BUTTON = "❌";
    public static String ATTENTION = "⚠️";

    public static String PARTI = "📩";
    public static String PENDING = "⏳";
}
