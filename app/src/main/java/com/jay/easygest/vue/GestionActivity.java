package com.jay.easygest.vue;


import static android.view.View.GONE;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;
import com.jay.easygest.R;
import com.jay.easygest.controleur.Accountcontroller;
import com.jay.easygest.controleur.Articlescontrolleur;
import com.jay.easygest.controleur.Clientcontrolleur;
import com.jay.easygest.controleur.Creditcontrolleur;
import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.controleur.Versementcontrolleur;
import com.jay.easygest.databinding.ActivityGestionBinding;
import com.jay.easygest.model.AccountModel;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.model.ArticlesModel;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.model.CreditModel;
import com.jay.easygest.model.UserModel;
import com.jay.easygest.model.VersementsModel;
import com.jay.easygest.outils.AccessLocalAccount;
import com.jay.easygest.outils.AccessLocalCredit;
import com.jay.easygest.outils.CheckProductKey;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.PasswordHascher;
import com.jay.easygest.outils.SessionManagement;
import com.jay.easygest.outils.VariablesStatique;
import com.jay.easygest.vue.ui.account.AccountViewModel;
import com.jay.easygest.vue.ui.articles.ArticlesViewModel;
import com.jay.easygest.vue.ui.clients.ClientViewModel;
import com.jay.easygest.vue.ui.credit.CreditViewModel;
import com.jay.easygest.vue.ui.versement.VersementViewModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

public class GestionActivity extends AppCompatActivity implements CheckProductKey {
    private ActivityGestionBinding binding;
    private AppBarConfiguration mAppBarConfiguration;
    private Creditcontrolleur creditcontrolleur;
    private SessionManagement sessionManagement;
    private Accountcontroller accountcontrolleur;
    private Clientcontrolleur clientcontrolleur;
    private Articlescontrolleur articlescontrolleur;
    private CreditViewModel creditViewModel;
    private ClientViewModel clientViewModel;
    private VersementViewModel versementViewModel;
    TextInputEditText settingpassw;
    private SharedPreferences sharedPreferences;
    private PasswordHascher passwordHascher;
    private Usercontrolleur usercontrolleur ;
    private AccountViewModel accountViewModel;
    private ArticlesViewModel articlesViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGestionBinding.inflate(getLayoutInflater());

        sessionManagement = new SessionManagement(this);

        creditcontrolleur = Creditcontrolleur.getCreditcontrolleurInstance(this);
        Versementcontrolleur versementcontrolleur = Versementcontrolleur.getVersementcontrolleurInstance(this);
        clientcontrolleur = Clientcontrolleur.getClientcontrolleurInstance(this);
        accountcontrolleur = Accountcontroller.getAccountcontrolleurInstance(this);
        usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(this);
        articlescontrolleur = Articlescontrolleur.getArticlescontrolleurInstance(this);


        versementViewModel = new ViewModelProvider(this).get(VersementViewModel.class);
        clientViewModel = new ViewModelProvider(this).get(ClientViewModel.class);
        creditViewModel = new ViewModelProvider(this).get(CreditViewModel.class);
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);
        articlesViewModel = new ViewModelProvider(this).get(ArticlesViewModel.class);

        passwordHascher = new PasswordHascher();
        sharedPreferences = this.getSharedPreferences(VariablesStatique.SETTING_SHARED_PREF_NAME, Context.MODE_PRIVATE);

        try {
//            ArrayList<ClientModel> listeClients = clientcontrolleur.listeClients();
//            ArrayList<CreditModel> credits = creditcontrolleur.listecredits();
            accountcontrolleur.listeaccounts();
            articlescontrolleur.listeArticles();
            clientViewModel.getListeClients().setValue(clientcontrolleur.listeClients());
            creditViewModel.getCredits().setValue(creditcontrolleur.listecredits());
            versementViewModel.getMversements().setValue(versementcontrolleur.listeversements());

        }catch (Exception e){
            //
        }
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarGestion.toolbar);
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_clients, R.id.nav_articles, R.id.nav_listecredit, R.id.nav_credit, R.id.nav_account,R.id.nav_listeaccount, R.id.nav_changepsssword,R.id.nav_changeusername,R.id.nav_import_export,R.id.nav_upgrade_app, R.id.nav_a_propos )
                .setOpenableLayout(drawer)
                .build();
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_gestion);
        assert navHostFragment != null;
        NavController navController = navHostFragment.getNavController();
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        checkProductKey(navController);
        afficheRecap();

    }

    @Override
    public void checkProductKey(@Nullable NavController navController) {
        AppKessModel appKessModel = usercontrolleur.getAppCredentials();
        MesOutils.checkProductKey(navController,appKessModel);
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.gestion, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_settings) {
            UserModel user = usercontrolleur.recupProprietaire();
            String setting_pass = sharedPreferences.getString(VariablesStatique.SETTING_SHARED_PREF_VARIABLE,user.getPassword());
            View view = LayoutInflater.from(GestionActivity.this).inflate(R.layout.layout_settings,null);
            settingpassw = view.findViewById(R.id.update_credit_date);

            AlertDialog.Builder builder = getSettingMenuBuilder(view, setting_pass, user);
            builder.create().show();

            return true;

        } else if (item.getItemId() == R.id.action_ask_key) {
            Intent intent = new Intent(this, DemandeCleActivity.class);
            startActivity(intent);
            return true;

        } else if (item.getItemId() == R.id.action_send_sms) {
            Intent intent = new Intent(this, SmsSenderActivity.class);
            startActivity(intent);
            return true;

        } else if (item.getItemId() == R.id.action_deconnecter) {
            sessionManagement.removeSession();
            finish();
            return true;

        } else { return super.onOptionsItemSelected(item);}
    }
    @NonNull
    private AlertDialog. Builder getSettingMenuBuilder(View view, String setting_pass, UserModel user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this) ;
        builder.setTitle("mot de passe");
        builder.setView(view);

        builder.setPositiveButton("oui", (dialog, which) -> {

            if (passwordHascher.verifyHashingPass(settingpassw.getText().toString().trim(), setting_pass)){
                Intent intent = new Intent(this, SettingsActivity.class);
                intent.putExtra("mdp",settingpassw.getText().toString().trim());
                UserModel user2 = new UserModel(user.getId(), user.getUsername(), user.getPassword(), user.getDateInscription(), user.getStatus(),true,0);
                usercontrolleur.modifierUser(user2);
                usercontrolleur.setUser(user2);
                startActivity(intent);
            }else {
                UserModel userModel = usercontrolleur.recupProprietaire();
                int compteur = incrementCompteur(userModel);
                if (compteur >= 3){
                    sessionManagement.removeSession();
                    finish();
                }
            }

        });
        builder.setNegativeButton("annuller",(dialog, which) ->{

        });
        return builder;
    }

    /**
     *
     * @param userModel l'utilisateur qui se connecte
     * @return le nbr de tentative de connexion
     */
    private Integer incrementCompteur( UserModel userModel){
        int compteur = userModel.getCompteur() ;
        try {
            compteur = compteur + 1;
            UserModel user = new UserModel(userModel.getId(),userModel.getUsername(),userModel.getPassword(),userModel.getDateInscription(),userModel.getStatus(),userModel.isActif(),compteur);
            Usercontrolleur usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(this);
            usercontrolleur.modifierUser(user);
            usercontrolleur.setUser(user);
        }catch (Exception e){
            //do nothing
        }
        return compteur;

    }
    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_gestion);
        assert navHostFragment != null;
        NavController navController = navHostFragment.getNavController();
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    public void afficheRecap(){
        try {
            accountViewModel.getAccounts().observe(this, accounts -> {
                NavigationView navigationView = binding.navView;
                MenuItem nbr_account_menuItem = navigationView.getMenu().findItem(R.id.nav_listeaccount);
                TextView nbr_accountTextView = Objects.requireNonNull(nbr_account_menuItem.getActionView()).findViewById(R.id.nbr_account);
                if (!accounts.isEmpty() ){
                    nbr_accountTextView.setText(String.valueOf(accounts.size()));
                }else {
                    nbr_accountTextView.setVisibility(GONE);
                }


            });
            accountViewModel.getTotalrestes().observe(this, integer -> {
                NavigationView navigationView = binding.navView;
                MenuItem total_account_menuItem = navigationView.getMenu().findItem(R.id.nav_account);
                TextView total_accountTextView = Objects.requireNonNull(total_account_menuItem.getActionView()).findViewById(R.id.total_account);
                if (integer > 0){
                    total_accountTextView.setText(String.valueOf(integer));
                }else {
                    total_accountTextView.setVisibility(GONE);
                }


            });
            //pour afficher le nbr totale de clients effectifs
            clientViewModel.getListeClients().observe(this, clients -> {
                NavigationView navigationView = binding.navView;
                MenuItem nbr_client_menuItem = navigationView.getMenu().findItem(R.id.nav_clients);
                TextView nbr_clientTextView = Objects.requireNonNull(nbr_client_menuItem.getActionView()).findViewById(R.id.nbr_client);
               if (!clients.isEmpty()){
                   nbr_clientTextView.setText(String.valueOf(clients.size()));
               }else{
                   nbr_clientTextView.setVisibility(GONE);
               }


            });
            //pour afficher la somme totale des credits actifs
            creditViewModel.getTotalcredits().observe(this, integer -> {
                TextView total_credit = findViewById(R.id.totalcredit);
                total_credit.setText(String.valueOf(integer));

            });
            //pour afficher la somme des credits effectifs
            creditViewModel.getTotalrestes().observe(this, integer -> {
                TextView totalreste = findViewById(R.id.totalreste);
                totalreste.setText(String.valueOf(integer));
                NavigationView navigationView = binding.navView;
                MenuItem credit_menuItem = navigationView.getMenu().findItem(R.id.nav_credit);
                TextView total_creditTextView = Objects.requireNonNull(credit_menuItem.getActionView()).findViewById(R.id.total_credit);
                if (integer > 0){
                    total_creditTextView.setText(String.valueOf(integer));
                }else {
                    total_creditTextView.setVisibility(GONE);
                }

            });

            //pour afficher le nbr total de credits actifs
            creditViewModel.getCredits().observe(this, credits -> {
                NavigationView navigationView = binding.navView;
                MenuItem nbr_credit_menuItem = navigationView.getMenu().findItem(R.id.nav_listecredit);
                TextView nbr_creditTextView = Objects.requireNonNull(nbr_credit_menuItem.getActionView()).findViewById(R.id.nbr_credit);

                if (!credits.isEmpty()){
                    nbr_creditTextView.setText(String.valueOf(credits.size()));
                }else {
                    nbr_creditTextView.setVisibility(GONE );
                }


            });

            //pour afficher le nbr total de credits'
            creditViewModel.getCredits().observe(this, credits -> {
                NavigationView navigationView = binding.navView;
                MenuItem nbr_credit_menuItem = navigationView.getMenu().findItem(R.id.nav_listecredit);
                TextView nbr_creditTextView = Objects.requireNonNull(nbr_credit_menuItem.getActionView()).findViewById(R.id.nbr_credit);

                if (!credits.isEmpty()){
                    nbr_creditTextView.setText(String.valueOf(credits.size()));
                }else {
                    nbr_creditTextView.setVisibility(GONE );
                }


            });

            //pour afficher la somme totale de versements pour les credits actifs
            creditViewModel.getTotalversements().observe(this, integer -> {
                TextView total_versement = findViewById(R.id.totalversement);
                total_versement.setText(String.valueOf(integer));
            });

            //pour afficher le nbr total d'articles'
            articlesViewModel.getArticlelivedatas().observe(this, articles -> {
                NavigationView navigationView = binding.navView;
                MenuItem nbr_article_menuItem = navigationView.getMenu().findItem(R.id.nav_articles);
                TextView nbr_creditTextView = Objects.requireNonNull(nbr_article_menuItem.getActionView()).findViewById(R.id.nbr_articles);

                if (!articles.isEmpty()){
                    nbr_creditTextView.setText(String.valueOf(articles.size()));
                }else {
                    nbr_creditTextView.setVisibility(GONE );
                }


            });
        }catch (NullPointerException e){
            Log.d("TAG", "afficheRecap: errure");
        }
        //pour afficher le nbr totale d'account effectifs






//        accountViewModel.getTotalaccounts().observe(this, integer -> {
//            TextView total_credit = findViewById(R.id.totalcredit);
//            total_credit.setText(String.valueOf(integer));
//        });
//
//        accountViewModel.getTotalversements().observe(this, integer -> {
//            TextView total_versement = findViewById(R.id.totalversement);
//            this.totalversements = integer;
//            total_versement.setText(String.valueOf(integer));
//        });
//
//        accountViewModel.getTotalrestes().observe(this, integer -> {
//            TextView totalreste = findViewById(R.id.totalreste);
//            totalreste.setText(String.valueOf(integer));
//        });


    }


    public void redirectToNouveauCreditActivity(ClientModel client) {
        clientcontrolleur.setClient(client);
        Intent intent = new Intent(this, AjouterCreditActivity.class);
        startActivity(intent);
    }

    public void redirectToAfficherClientActivity(ClientModel client) {
        clientViewModel.getClient().setValue(client);
        Intent intent = new Intent(this, AfficherclientActivity.class);
        startActivity(intent);
    }

    /**
     * affiche les détails d'un credit
     * @param credit le credit à détaillé
     */
    public void redirectToAfficherCreditActivity(CreditModel credit) {

        creditcontrolleur.setCredit(credit);
        Intent intent = new Intent(this, AffichercreditActivity.class);
        startActivity(intent);

    }

    /**
     * permet de supprimer un client
     * @param client le client à supprimer
     */
    public void supprimerClient(ClientModel client) {
        boolean success_credit = creditcontrolleur.isClientOwnCredit(client);
        boolean success_account = accountcontrolleur.isClientOwnAccount(client);
        if (success_credit || success_account) {
            Toast.makeText(this, "impossible de supprimer le client il a un credit ou un account en cours", Toast.LENGTH_LONG).show();
        }else {

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("supprimer un client");
            builder.setMessage("vous etes sur le point de supprimer le client, son compte sera supprimé");

            builder.setPositiveButton("oui", (dialog, which) -> {
                clientcontrolleur.supprimerclient(client);
                Intent intent = new Intent(GestionActivity.this, GestionActivity.class);
                startActivity(intent);
            });
            builder.setNegativeButton("non", (dialog, which) -> {
            });
            builder.create().show();
        }
    }


    /**
     * afficher les details d'un versement
     * @param versement le versement
     * @param position sa position dans la liste
     * @param nbrversement le nombre total de versement
     */
    public void redirectToAfficheversementActivity(VersementsModel versement,int position, int nbrversement) {
        versementViewModel.getMversement().setValue(versement);
        CreditModel credit = creditcontrolleur.recupUnCreditById(versement.getCredit_id());
        creditViewModel.getCredit().setValue(credit);
        Intent intent = new Intent(this, AfficheversementActivity.class);
        intent.putExtra("versementposition",position);
        intent.putExtra("nbrversement",nbrversement);
        startActivity(intent);
    }

//    public void redirectToModifierArticleActivity(ArticlesModel articlesModel) {
//        Articlescontrolleur articlescontrolleur = Articlescontrolleur.getArticlescontrolleurInstance(this);
//        articlescontrolleur.setMarticle(articlesModel);
//        Intent intent = new Intent(this, ModifierArticleActivity.class);
//        startActivity(intent);
//    }

//    public void redirectToModifierArticleImgesActivity(ArticlesModel articlesModel) {
//        Articlescontrolleur articlescontrolleur = Articlescontrolleur.getArticlescontrolleurInstance(this);
//        articlescontrolleur.setMarticle(articlesModel);
//        Intent intent = new Intent(this, ModifierArticleActivity.class);
////        intent.putExtra("articleid",articlesModel.getId());
//        startActivity(intent);
//    }

    public void redirectToArticleDetailsActivity(ArticlesModel articlesModel) {
        Articlescontrolleur articlescontrolleur = Articlescontrolleur.getArticlescontrolleurInstance(this);
        articlescontrolleur.setMarticle(articlesModel);
        Intent intent = new Intent(this, ArticleDetailsActivity.class);
        startActivity(intent);
    }



    @Override
    protected void onResume() {
        super.onResume();
        if (!sessionManagement.getSession()){
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
//        sessionManagement.removeSession();
        creditViewModel.getCredits().setValue(creditcontrolleur.listecredits());
        if (getIntent().getExtras() != null && getIntent().getExtras().getString("smssentmessge") != null){
            Toast.makeText(this, getIntent().getExtras().getString("smssentmessge"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        supprimerCreditsSoldes();
        supprimerAccounttsSoldes();
//        smsresender();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    public void redirectToAfficherAccountActivity(AccountModel accountModel) {
        accountcontrolleur.setAccount(accountModel);
        Intent intent = new Intent(this, AfficherAccountActivity.class);
        startActivity(intent);
    }

    public void refreshPage() {
        Intent intent = new Intent(this, GestionActivity.class);
        startActivity(intent);
    }

    public void supprimerAccounttsSoldes() {
        AccessLocalAccount accessLocalAccount = new AccessLocalAccount(this);
        ArrayList<AccountModel> accounts = accessLocalAccount.listeAccountsSoldes();
        long now = new Date().getTime();
        new Thread(() -> {
            if (!accounts.isEmpty()){
                for (AccountModel account : accounts) {
                    if (MesOutils.getSppressionDate2(account.getSoldedat()) <= now){
                        accountcontrolleur.supprimerAccountsSoldes(account);
                    }
                }
            }
        });
    }
    public void supprimerCreditsSoldes() {
        AccessLocalCredit accessLocalCredit = new AccessLocalCredit(this);
        ArrayList<CreditModel> credits = accessLocalCredit.listeCreditsSoldes();
        long now = new Date().getTime();
        new Thread(() -> {
            if (!credits.isEmpty()){
                for (CreditModel credit : credits) {
                    if (MesOutils.getSppressionDate2(credit.getSoldedat()) <= now){
                        creditcontrolleur.supprimeCreditSoldes(credit);
                    }
                }
            }
        });
    }



}