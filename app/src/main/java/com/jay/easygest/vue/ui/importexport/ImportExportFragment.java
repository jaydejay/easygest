package com.jay.easygest.vue.ui.importexport;

import static android.app.Activity.RESULT_OK;

import static com.jay.easygest.outils.VariablesStatique.MY_PERMISSIONS_REQUEST_SEND_SMS;

import android.Manifest;
import android.app.PendingIntent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
//import androidx.annotation.NonNull;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.gms.auth.api.identity.AuthorizationRequest;
import com.google.android.gms.auth.api.identity.AuthorizationResult;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Scope;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.FragmentImportExportBinding;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.model.ArticlesModel;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.outils.AccessLocalAppKes;
import com.jay.easygest.outils.AccessLocalArticles;
import com.jay.easygest.outils.AccessLocalClient;
import com.jay.easygest.outils.CheckProductKey;
import com.jay.easygest.outils.DriveServiceHelper;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.PreferedServiceHelper;
import com.jay.easygest.outils.VariablesStatique;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class ImportExportFragment extends Fragment implements CheckProductKey {

    public static final String IMPORT_CONSIGNE = "suite a un problème une " +"\n"
            +"restoration permet d'avoir" +"\n"
            +"la dernière sauvegarde des donnees." +"\n"
            +"cliquer sur restorer pour amorcer une restoration";

    public static final String EXPORT_CONSIGNE = "il est important de faire" + "\n"
            +"une sauvegarde régulière"+"\n"
            +"pour pouvoir restorer vos" + "\n"
            +"données en cas de problemes. " + "\n"
            +"La restoration ne conserne que" + "\n"
            +"la dernière version sauvegardée." +"\n"
            +"cliquer sur sauvegarder pour amorcer une sauvegarde";
    private static final int MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE = 10;

    private String drive_db_key = "" ;
    private NetHttpTransport transport ;
    private static final GsonFactory JSON_FACTORY = new GsonFactory();
    private DriveServiceHelper driveServiceHelper;
    private PreferedServiceHelper preferedServiceHelper;

    private FragmentImportExportBinding binding;
    private int main_restore_btn_clicked;
    private ActivityResultLauncher<IntentSenderRequest> activityResultLaunchersave;
    private ActivityResultLauncher<IntentSenderRequest> activityResultLauncherrestore;
    private ActivityResultLauncher<IntentSenderRequest> activityResultLauncherreinstall;
    private AppKessModel appKessModel;

    public ImportExportFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentImportExportBinding.inflate(inflater,container,false);
        AccessLocalAppKes accessLocalAppKes = new AccessLocalAppKes(getContext());
         appKessModel = accessLocalAppKes.getAppkes();
        preferedServiceHelper = new PreferedServiceHelper(requireContext());
        transport = new NetHttpTransport();
        binding.exportConsigne.setText(EXPORT_CONSIGNE);
        binding.importConsigne.setText(IMPORT_CONSIGNE);

        NavController navController = NavHostFragment.findNavController(this) ;
        checkProductKey(navController);
        init();
        mainUploadMethod();
        mainRestoreMethod();
        mainRestoreReinstallMethod();
        activityLauncherlistenersave();
        activityLauncherlistenerrestore();
        activityLauncherlistenerreintall();
        return binding.getRoot();
    }

    private void init(){
        AccessLocalClient accessLocalClient = new AccessLocalClient(getContext());
        AccessLocalArticles accessLocalArticles = new AccessLocalArticles(getContext());
        ArrayList<ClientModel> clients = accessLocalClient.listeClients();
        ArrayList<ArticlesModel> articles = accessLocalArticles.listeArticles();

        if (!MesOutils.isDataPresent(clients,articles)){
            binding.btnexport.setVisibility(View.GONE);
            binding.btnimport.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void checkProductKey(@Nullable NavController navController) {
        Usercontrolleur usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(getContext()) ;
        AppKessModel appKessModel = usercontrolleur.getAppCredentials();
        MesOutils.checkProductKey(navController,appKessModel);
    }


    /**
     *
     * @return rétourne le chemin d'accès à la base de données
     */
    public String getDatabasePath(){
        return  this.requireContext().getDatabasePath(VariablesStatique.DATABASE_NAME).getPath();
    }

    public void launchsignInIntent(){
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                    PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.GET_ACCOUNTS) !=
                            PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.GET_ACCOUNTS},
                        MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE);
                binding.btnexport.setEnabled(true);
            }else {
                requestGoogleDriveSaveAuthorization();
            }
        }else {

            if (
                ActivityCompat.checkSelfPermission(requireContext(),
                        Manifest.permission.GET_ACCOUNTS) !=
                        PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{ Manifest.permission.GET_ACCOUNTS},
                        MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE);
                binding.btnexport.setEnabled(true);
            }
            requestGoogleDriveSaveAuthorization();
        }

    }

    public void requestGoogleDriveSaveAuthorization(){

        List<Scope> requestedScopes = Collections.singletonList(new Scope(DriveScopes.DRIVE_FILE));
        AuthorizationRequest authorizationRequest = AuthorizationRequest.builder()
                .setRequestedScopes(requestedScopes)
                .build();
        Identity.getAuthorizationClient(requireActivity())
                .authorize(authorizationRequest)
                .addOnSuccessListener(
                    authorizationResult -> {
                        if (authorizationResult.hasResolution()) {
                            // Access needs to be granted by the user
                            PendingIntent pendingIntent = authorizationResult.getPendingIntent();
                            try {
                                if (pendingIntent != null) {
                                    IntentSenderRequest intentSenderRequest = new IntentSenderRequest.Builder(pendingIntent).build();
                                    activityResultLaunchersave.launch(intentSenderRequest);
                                }
                            } catch (Exception e) {
                                Toast.makeText(requireContext(), "Couldn't start Authorization UI: ", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // Access already granted, continue with user action
                            try {
                                saveToDriveAppFolder(authorizationResult);
                            } catch (IOException e) {
                                Toast.makeText(requireContext(), "une erreur est survenue des serveurs", Toast.LENGTH_SHORT).show();
                            }
                        }
                })
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "echec de l'autorisation", Toast.LENGTH_SHORT).show());
    }

    public void launchRestoresignInIntent(){
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                    PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.GET_ACCOUNTS) !=
                            PackageManager.PERMISSION_GRANTED

            ) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.GET_ACCOUNTS},
                        MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE);
                    binding.btnimport.setEnabled(true);
            }else {
                requestGoogleDriveRestoreAuthorization();

            }
        }else {

            if (
                    ActivityCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.GET_ACCOUNTS) !=
                            PackageManager.PERMISSION_GRANTED

            ) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{ Manifest.permission.GET_ACCOUNTS},
                        MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE);
                binding.btnimport.setEnabled(true);
            }
            requestGoogleDriveRestoreAuthorization();
        }
    }

    public void requestGoogleDriveRestoreAuthorization(){

        List<Scope> requestedScopes = Collections.singletonList(new Scope(DriveScopes.DRIVE_FILE));
        AuthorizationRequest authorizationRequest = AuthorizationRequest.builder()
                .setRequestedScopes(requestedScopes)
                .build();
        Identity.getAuthorizationClient(requireActivity())
                .authorize(authorizationRequest)
                .addOnSuccessListener(
                        authorizationResult -> {
                            if (authorizationResult.hasResolution()) {
                                // Access needs to be granted by the user
                                PendingIntent pendingIntent = authorizationResult.getPendingIntent();
                                try {
                                    if (pendingIntent != null) {
                                        IntentSenderRequest intentSenderRequest = new IntentSenderRequest.Builder(pendingIntent).build();
                                        activityResultLauncherrestore.launch(intentSenderRequest);
                                    }
                                } catch (Exception e) {
                                    Toast.makeText(requireContext(), "echec de l'operation", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                // Access already granted, continue with user action
                                try {
                                    retriveToDriveAppFolder(authorizationResult);
                                } catch (IOException e) {
                                    Toast.makeText(requireContext(), "echec de l'operation probleme interne ", Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "echec de l'autorisation", Toast.LENGTH_SHORT).show());
    }

    public void launchRestoreReinstasignInIntent(){
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                    PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.GET_ACCOUNTS) !=
                            PackageManager.PERMISSION_GRANTED

            ) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.GET_ACCOUNTS},
                        MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE);

            }else {
                requestGoogleDriveRestoreReinstaAuthorization();
            }
        }else {

            if (
                    ActivityCompat.checkSelfPermission(requireContext(),
                            Manifest.permission.GET_ACCOUNTS) !=
                            PackageManager.PERMISSION_GRANTED

            ) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{ Manifest.permission.GET_ACCOUNTS},
                        MY_PERMISSIONS_REQUEST_UPLOAD_DRIVE_FILE);

            }
            requestGoogleDriveRestoreReinstaAuthorization();
        }

    }

    public void requestGoogleDriveRestoreReinstaAuthorization(){

        List<Scope> requestedScopes = Collections.singletonList(new Scope(DriveScopes.DRIVE_FILE));
        AuthorizationRequest authorizationRequest = AuthorizationRequest.builder()
                .setRequestedScopes(requestedScopes)
                .build();
        Identity.getAuthorizationClient(requireActivity())
                .authorize(authorizationRequest)
                .addOnSuccessListener(
                        authorizationResult -> {
                            if (authorizationResult.hasResolution()) {
                                // Access needs to be granted by the user
                                PendingIntent pendingIntent = authorizationResult.getPendingIntent();
                                try {
                                    if (pendingIntent != null) {
                                        IntentSenderRequest intentSenderRequest = new IntentSenderRequest.Builder(pendingIntent).build();
                                        activityResultLauncherreinstall.launch(intentSenderRequest);
                                    }
                                } catch (Exception e) {
                                    Toast.makeText(requireContext(), "Couldn't start Authorization UI:", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                // Access already granted, continue with user action
                                try {
                                    retriveReinstaToDriveAppFolder(authorizationResult);
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        })
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to authorize", Toast.LENGTH_SHORT).show());
    }

//### 4. Handle the Sign-In Result
//** Override onActivityResult:**



    private void saveToDriveAppFolder(AuthorizationResult authorizationResult) throws IOException  {
        if (authorizationResult.toGoogleSignInAccount() != null){

            GoogleCredential credentials  =  new GoogleCredential.Builder()
                    .setJsonFactory(JSON_FACTORY)
                    .setTransport(transport)
                    .build()
                    .setAccessToken(authorizationResult.getAccessToken()) ;

            Drive driveService = new Drive.Builder(transport, JSON_FACTORY, credentials)
                    .setApplicationName("easygest")
                    .build();
            driveServiceHelper = new DriveServiceHelper(driveService, preferedServiceHelper);

            try {
                String drive_file_id = preferedServiceHelper.getDriveSession();
                if (drive_file_id.isEmpty()){
                    uploadFileToDrive();

                }else {
                    updateDriveFile();
                }
            }catch (Exception e){Toast.makeText(requireContext(), "echec de la sauvegarde : "+e.getMessage(), Toast.LENGTH_LONG).show() ;}
        }

    }

    private void retriveToDriveAppFolder(AuthorizationResult authorizationResult) throws IOException {

        if (authorizationResult.toGoogleSignInAccount() != null){
            GoogleCredential credentials  =  new GoogleCredential.Builder()
                    .setJsonFactory(JSON_FACTORY)
                    .setTransport(transport)
                    .build()
                    .setAccessToken(authorizationResult.getAccessToken());

            Drive driveService = new Drive.Builder(transport, JSON_FACTORY, credentials)
                    .setApplicationName("easygest")
                    .build();

            driveServiceHelper = new DriveServiceHelper(driveService, preferedServiceHelper);

            try {
                String drive_file_id = preferedServiceHelper.getDriveSession();
                if (!drive_file_id.isEmpty()){
                    retriveFileToDrive(drive_file_id);
                }else {
                    binding.layoutBtnReinsta.setVisibility(View.VISIBLE);
                    binding.btnimport.setEnabled(false);
                }
            }catch (Exception e){
                Toast.makeText(requireContext(), "echec 1 : "+e.getMessage(), Toast.LENGTH_LONG).show() ;
            }

        }

    }

    private void retriveReinstaToDriveAppFolder(AuthorizationResult authorizationResult) throws IOException {
        if (authorizationResult.toGoogleSignInAccount() != null){
            GoogleCredential credentials  =  new GoogleCredential.Builder()
                    .setJsonFactory(JSON_FACTORY)
                    .setTransport(transport)
                    .build()
                    .setAccessToken(authorizationResult.getAccessToken());

            Drive driveService = new Drive.Builder(transport, JSON_FACTORY, credentials)
                    .setApplicationName("easygest")
                    .build();

            driveServiceHelper = new DriveServiceHelper(driveService, preferedServiceHelper);

            try {
                retriveFileToDrive(drive_db_key);

            }catch (Exception e){
                Toast.makeText(requireContext(), "echec : ", Toast.LENGTH_LONG).show() ;
            }

        }
    }
    //### end 4. Handle the Sign-In Result

    private void uploadFileToDrive() {
        String mon_fichier = new java.io.File(getDatabasePath()).getPath();
        driveServiceHelper.createFile(mon_fichier)
                .addOnSuccessListener(s -> {
//                    try {

                        preferedServiceHelper.saveDriveFileSyncedState(true);
                        preferedServiceHelper.saveDriveSession(s.getId());

                        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                        builder.setTitle("sauvegarde de donnees");
                        builder.setMessage("ces donnees sont necessaires , notées et les conservées." +"\n"
                                +s.getId() );


                        builder.setPositiveButton("ok", (dialog, which) -> Toast.makeText(requireContext(), "succes de la sauvegarde ", Toast.LENGTH_SHORT).show());
//
//                        builder.setPositiveButton("ok", (dialog, which) -> {
//                            if (ActivityCompat.checkSelfPermission(requireContext(),
//                                    Manifest.permission.SEND_SMS) !=
//                                    PackageManager.PERMISSION_GRANTED) {
//                                ActivityCompat.requestPermissions(requireActivity(),
//                                        new String[]{Manifest.permission.SEND_SMS},
//                                        MY_PERMISSIONS_REQUEST_SEND_SMS);
//                                binding.btnimport.setEnabled(true);
//                            }else {
//
//                                String messageBody = getSmsMessage(s, appKessModel);
//                                String destinationAddress = VariablesStatique.DEVELOPER_PHONE;
//                                MesOutils.redirectToSmsSender(getContext(),destinationAddress,messageBody,0,"notification du developper", 0, true);
//                            }
//                        });
                        builder.create().show();
                        binding.btnexport.setEnabled(true);
//                    }catch (Exception e){
//                        Toast.makeText(requireContext(), "gestionnaire non notifié"  +e.getMessage(), Toast.LENGTH_SHORT).show();
//                        binding.btnexport.setEnabled(true);
//                    }
//                    Toast.makeText(requireContext(), "succes de la sauvegarde ", Toast.LENGTH_SHORT).show();

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "echec de la sauvegarde ", Toast.LENGTH_SHORT).show();
                    binding.btnexport.setEnabled(true);
                });
    }

    @NonNull
    private String getSmsMessage(File s, AppKessModel appKessModel) {
        return "\n"
                +"proprietaire "+ appKessModel.getOwner() +"\n"
                +"email "+ appKessModel.getAdresseelectro() +"\n"
                +"app id "+ appKessModel.getAppnumber() +"\n"
                +"tel "+ appKessModel.getTelephone() +"\n"
                +"drive "+ s.getId()+"\n";

    }


    private void updateDriveFile() {

        String mon_fichier = new java.io.File(getDatabasePath()).getPath();
        driveServiceHelper.updateFile(mon_fichier)
                .addOnSuccessListener(s -> {
                    try {
                        MesOutils.saveDriveFileSyncedState(getContext(),true);
                        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                        builder.setTitle("sauvegarde de donnees");
                        builder.setMessage("ces donnees sont necessaires , notées et les conservées." +"\n"
                                +s.getId() );

                        builder.setPositiveButton("ok", (dialog, which) ->{
                            Toast.makeText(requireContext(), "succes de la mise  a jour ", Toast.LENGTH_SHORT).show();
//                           PreferedServiceHelper preferedServiceHelper = new PreferedServiceHelper(getContext());
//                           if (!preferedServiceHelper.isDevNotified()){
//                               String messageBody = getSmsMessage(s, appKessModel);
////                               String destinationAddress = VariablesStatique.DEVELOPER_PHONE;
//                               String destinationAddress = VariablesStatique.DEVELOPER_PHONE;
//                               MesOutils.redirectToSmsSender(getContext(),destinationAddress,messageBody,0,"notification du developper", 0, true);
//                           }
                        });
                        builder.create().show();
                        binding.btnexport.setEnabled(true);
                    }catch (Exception e){
                        Toast.makeText(requireContext(), "echec de la synchronisation : "+e.getMessage(), Toast.LENGTH_SHORT).show();
                        binding.btnexport.setEnabled(true);
                    }

                } )
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "echec de la mise  jour ", Toast.LENGTH_SHORT).show();
                    binding.btnexport.setEnabled(true);
                });

    }

    public void mainUploadMethod(){
        binding.btnexport.setOnClickListener(v -> {
            binding.btnexport.setEnabled(false);
            launchsignInIntent();
        });
    }


    public void mainRestoreMethod(){
        binding.btnimport.setOnClickListener(v -> {
            binding.btnimport.setEnabled(false);
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("restoration de donnees");
            builder.setMessage("vous etes sur le point de restorer des donnees." +"\n"
                    +"si vous avez fait des modifications sans les enregistrées " +"\n"
                    +"ses modifications seront perdues" +"\n"
                    +"voulez vous continuer ?" +"\n"
            );
            builder.setPositiveButton("oui", (dialog, which) -> {
                main_restore_btn_clicked = 1;
                launchRestoresignInIntent();
            });
            builder.setNegativeButton("non",(dialog, which) -> binding.btnimport.setEnabled(true));
            builder.create().show();
        }); }

    public void mainRestoreReinstallMethod(){
        binding.btnImportReinsta.setOnClickListener(v ->{
            try {
                binding.btnImportReinsta.setEnabled(false);
                main_restore_btn_clicked = 2;
                drive_db_key  = Objects.requireNonNull(binding.editKeyReinsta.getText()).toString().trim();
                if (drive_db_key.isEmpty()){
                    Toast.makeText(getContext(), "champ obligatoire", Toast.LENGTH_SHORT).show();
                    binding.btnimport.setEnabled(true);
                }else {
                    launchRestoreReinstasignInIntent();
                }
            }catch (NullPointerException e){
                binding.btnimport.setEnabled(true);
                Toast.makeText(getContext(), "un probleme est survenu", Toast.LENGTH_SHORT).show();
            }


        }); }

    private void retriveFileToDrive(String drive_file_id) {
        driveServiceHelper.retriveFile(drive_file_id,getDatabasePath())
                .addOnSuccessListener(s -> {
                    if ( main_restore_btn_clicked ==  2){
                        preferedServiceHelper.saveDriveSession(drive_file_id);
                    }
                    binding.btnimport.setEnabled(true);
                    binding.btnImportReinsta.setEnabled(true);
                    binding.layoutBtnReinsta.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "donnees restorees", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    binding.btnimport.setEnabled(true);
                    binding.btnImportReinsta.setEnabled(true);
                    Toast.makeText(getContext(), "echec de la restoration", Toast.LENGTH_SHORT).show();
                });
    }


//    ### end 5. Use the Signed-In Account to Access Google Drive

    public void activityLauncherlistenersave(){

        activityResultLaunchersave = registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), result ->{
            if (result.getData() != null && result.getResultCode() == RESULT_OK){
                try {
                    AuthorizationResult authorizationResult = Identity.getAuthorizationClient(requireActivity()).getAuthorizationResultFromIntent(result.getData());
                    saveToDriveAppFolder(authorizationResult);
                } catch (ApiException | IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    public void activityLauncherlistenerrestore(){

        activityResultLauncherrestore = registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), result ->{
            if (result.getData() != null && result.getResultCode() == RESULT_OK){

                try {
                    AuthorizationResult  authorizationResult = Identity.getAuthorizationClient(requireActivity()).getAuthorizationResultFromIntent(result.getData());
                    retriveToDriveAppFolder(authorizationResult);
                } catch (ApiException | IOException e) {
                    throw new RuntimeException(e);
                }

            }
        });
    }

    public void activityLauncherlistenerreintall(){

        activityResultLauncherreinstall = registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), result ->{
            if (result.getData() != null && result.getResultCode() == RESULT_OK){

                try {
                    AuthorizationResult  authorizationResult = Identity.getAuthorizationClient(requireActivity()).getAuthorizationResultFromIntent(result.getData());
                    retriveToDriveAppFolder(authorizationResult);
                } catch (ApiException | IOException e) {
                    throw new RuntimeException(e);
                }

            }
        });
    }


}