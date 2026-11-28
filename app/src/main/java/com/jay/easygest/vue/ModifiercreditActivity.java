package com.jay.easygest.vue;

import static com.jay.easygest.outils.VariablesStatique.MY_PERMISSIONS_REQUEST_SEND_SMS;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.jay.easygest.controleur.Clientcontrolleur;
import com.jay.easygest.controleur.Creditcontrolleur;
import com.jay.easygest.databinding.ActivityModifiercreditBinding;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.model.Article;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.model.CreditModel;
import com.jay.easygest.model.SmsnoSentModel;
import com.jay.easygest.outils.AccessLocalAppKes;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.vue.ui.clients.ClientViewModel;
import com.jay.easygest.vue.ui.credit.CreditViewModel;

import java.util.Date;
import java.util.Objects;

public class ModifiercreditActivity extends AppCompatActivity {
    private Creditcontrolleur creditcontrolleur;
    private CreditViewModel creditViewModel;
    private Clientcontrolleur clientcontrolleur;
    private ClientViewModel clientViewModel;
    private ActivityModifiercreditBinding binding;
    private CreditModel credit;
    private ClientModel client;
//    private SmsSender smsSender;
    private AppKessModel appKessModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityModifiercreditBinding.inflate(getLayoutInflater());
        creditViewModel= new ViewModelProvider(this).get(CreditViewModel.class);
        clientViewModel= new ViewModelProvider(this).get(ClientViewModel.class);
        client = clientViewModel.getClient().getValue();
        credit = creditViewModel.getCredit().getValue();

        creditcontrolleur = Creditcontrolleur.getCreditcontrolleurInstance(this);
        clientcontrolleur = Clientcontrolleur.getClientcontrolleurInstance(this);

        AccessLocalAppKes accessLocalAppKes = new AccessLocalAppKes(this);
//        smsSender = new SmsSender(this, this);

        appKessModel = accessLocalAppKes.getAppkes();
        afficherCredit();
        modifierCredit();
        setContentView(binding.getRoot());


    }

    public void afficherCredit(){
        Article article1 = credit.getArticle1();
        Article article2 =credit.getArticle2();
        binding.modifcredrnom.setText(client.getNom());
        binding.modifcredprenoms.setText(client.getPrenoms());
        binding.modifcredcodeclt.setText(client.getCodeclient());

        binding.modifcredarticle1.setText(article1.getId());
        binding.modifcredarticle1somme.setText(String.valueOf(article1.getPrix()));
        binding.modifcredNbrarticle1.setText(String.valueOf(article1.getNbrarticle()));

        binding.modifaccarticle2.setText(article2.getId());
        binding.modifcredarticle2somme.setText(String.valueOf(article2.getPrix()));
        binding.modifcredNbrarticle2.setText(String.valueOf(article2.getNbrarticle()));

        binding.modifcredDate.setText(MesOutils.convertDateToString(new Date(credit.getDatecredit())));
    }

    public void modifierCredit(){
        binding.btnmodifcredit.setOnClickListener(view -> {
            try {
                binding.btnmodifcredit.setEnabled(false);
                String designationarticle1 = Objects.requireNonNull(binding.modifcredarticle1.getText()).toString().trim();
                String prix_article1 = Objects.requireNonNull(binding.modifcredarticle1somme.getText()).toString().trim();
                String qte_article1 = Objects.requireNonNull(binding.modifcredNbrarticle1.getText()).toString().trim();
                String date = Objects.requireNonNull(binding.modifcredDate.getText()).toString().trim();
                Date date_credit = MesOutils.convertStringToDate(date);

                if ( designationarticle1.isEmpty() || prix_article1.isEmpty() ||qte_article1.isEmpty()
                        ||date.isEmpty() )
                {
                    Toast.makeText(ModifiercreditActivity.this, "remplissez les champs obligatoires", Toast.LENGTH_SHORT).show();
                    binding.btnmodifcredit.setEnabled(true);
                } else if (date_credit == null) {
                    Toast.makeText(ModifiercreditActivity.this, "format de date incorrect", Toast.LENGTH_SHORT).show();
                    binding.btnmodifcredit.setEnabled(true);
                }else if (!Objects.requireNonNull(binding.modifaccarticle2.getText()).toString().trim().isEmpty() && Objects.requireNonNull(binding.modifcredarticle2somme.getText()).toString().trim().isEmpty() ||
                        !binding.modifaccarticle2.getText().toString().trim().isEmpty() & Objects.requireNonNull(binding.modifcredNbrarticle2.getText()).toString().trim().isEmpty()) {
                    Toast.makeText(ModifiercreditActivity.this, "renseigner le nombre ou le prix du deuxième article", Toast.LENGTH_SHORT).show();
                    binding.btnmodifcredit.setEnabled(true);
                } else {

                    if (ActivityCompat.checkSelfPermission(this,
                            android.Manifest.permission.SEND_SMS) !=
                            PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this,
                                new String[]{android.Manifest.permission.SEND_SMS},
                                MY_PERMISSIONS_REQUEST_SEND_SMS);
                        binding.btnmodifcredit.setEnabled(true);
                    } else {

                        int sommearticle1 =Integer.parseInt(prix_article1) ;
                        int nbrarticle1 = Integer.parseInt(qte_article1);

                        String designation_article2 ;
                        String designationarticle2 ;
                        int sommearticle2 ;
                        int nbrarticle2 ;
                        String somme_article2 ;
                        String nbr_article2 ;

                        if (!binding.modifaccarticle2.getText().toString().trim().isEmpty() && Objects.requireNonNull(binding.modifcredarticle2somme.getText()).toString().trim().equals("0") ||
                                !binding.modifaccarticle2.getText().toString().trim().isEmpty() & binding.modifcredNbrarticle2.getText().toString().trim().equals("0")){
                            designation_article2 = "";
                            somme_article2 = "0";
                            nbr_article2 = "0";
                        }else if (binding.modifaccarticle2.getText().toString().trim().isEmpty()){
                            designation_article2 = binding.modifaccarticle2.getText().toString().trim();
                            somme_article2 = "0";
                            nbr_article2 = "0";
                        }else {
                            designation_article2 = binding.modifaccarticle2.getText().toString().trim();
                            somme_article2 = Objects.requireNonNull(binding.modifcredarticle2somme.getText()).toString().trim();
                            nbr_article2 = binding.modifcredNbrarticle2.getText().toString().trim();
                        }
                        designationarticle2 = designation_article2;
                        sommearticle2 = Integer.parseInt(somme_article2);
                        nbrarticle2 = Integer.parseInt(nbr_article2);
                        long datecredit = date_credit.getTime();

                        Article article1 = new Article(designationarticle1, sommearticle1,nbrarticle1);
                        Article article2 =  new Article(designationarticle2, sommearticle2,nbrarticle2);
                        int sommecredit = article1.getSomme() + article2.getSomme();

                        int versement;

                        if (credit.getVersement() < sommecredit){
                            versement = credit.getVersement();
                        }else {
                            versement = sommecredit;
                        }

                        CreditModel nouveau_credit = new CreditModel(credit.getId(),client,article1,article2,versement,datecredit,credit.getNumerocredit());
                        int ancienne_somme_credit = credit.getSommecredit();
                        boolean success = creditcontrolleur.modifierCredit( nouveau_credit, client,ancienne_somme_credit);
                        if (success) {
                            MesOutils.saveDriveFileSyncedState(this,false);
                            ClientModel clientModel = clientcontrolleur.recupererClient(client.getId());
                            CreditModel credit_modifier = creditViewModel.getCredit().getValue();
                            CreditModel creditModel = new CreditModel(credit_modifier.getId(),clientModel,credit_modifier.getArticle1(),credit_modifier.getArticle2(),credit_modifier.getVersement(),credit_modifier.getDatecredit(),credit_modifier.getNumerocredit());
                            creditViewModel.getCredit().setValue(creditModel);
                            clientViewModel.getClient().setValue(clientModel);

                            if (sommecredit != ancienne_somme_credit){
                                creditcontrolleur.setRecapTresteClient(clientModel);
                                creditcontrolleur.setRecapTcreditClient(clientModel);

                                int total_reste_client = creditcontrolleur.getRecapTresteClient().getValue();
//                                String destinationAdress = "+225"+clientModel.getTelephone();
                                String messageBody = appKessModel.getOwner() +"\n"
                                        + clientModel.getNom() + " "+clientModel.getPrenoms() +"\n"
                                        +"vous avez modifier le credit "+creditModel.getNumerocredit()+"\n"
                                        +"le "+MesOutils.convertDateToString(new Date())+"\n"
                                        +"ancien credit : "+credit.getSommecredit()+"\n"
                                        +"nouveau credit : "+credit_modifier.getSommecredit()+"\n"
                                        +"reste à payer : "+total_reste_client;

                                SmsnoSentModel lesms = MesOutils.getSmsnoSentModel(this,client, messageBody,"modifier credit");
                                MesOutils.redirectToSmsSender(this,lesms, 0 );

                            }else {
                                Intent intent = new Intent(ModifiercreditActivity.this, AffichercreditActivity.class);
                                startActivity(intent);
                                finish();
                            }

                        } else {
                            Toast.makeText(this, "un problème est survenu : modification avortée", Toast.LENGTH_SHORT).show();
                            binding.btnmodifcredit.setEnabled(true);
                        }
                    }

                }
            }catch (NullPointerException e){
                Toast.makeText(this, "erreur structurelle", Toast.LENGTH_SHORT).show();
            }

        });
    }


    @Override
    protected void onResume() {
        super.onResume();
    }
}