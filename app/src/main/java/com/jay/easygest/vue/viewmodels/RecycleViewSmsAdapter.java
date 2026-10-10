package com.jay.easygest.vue.viewmodels;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.jay.easygest.R;
import com.jay.easygest.model.ArticlesModel;
import com.jay.easygest.model.SmsnoSentModel;
import com.jay.easygest.vue.GestionActivity;
import com.jay.easygest.vue.SmsSenderActivity;

import java.util.ArrayList;

public class RecycleViewSmsAdapter extends RecyclerView.Adapter<RecycleViewSmsAdapter.ViewHolder> {

    private final Context contexte;
    private final ArrayList<SmsnoSentModel> smsnoSentModels;
    public RecycleViewSmsAdapter(Context contexte, ArrayList<SmsnoSentModel> smsnoSentModels) {
        this.contexte = contexte;
        this.smsnoSentModels = smsnoSentModels;
    }


    @NonNull
    @Override
    public RecycleViewSmsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_sms,parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecycleViewSmsAdapter.ViewHolder holder, int position) {
        SmsnoSentModel smsnoSentModel = smsnoSentModels.get(position);
        String objet = "création de crédit" ;
        String client_ref = smsnoSentModel.getClient().getNom() +" "+ smsnoSentModel.getClient().getPrenoms() +"\n"
                +" objet: "+ objet;
        holder.smsclient.setText(client_ref);
        holder.btnsentsms.setOnClickListener(view -> ((SmsSenderActivity)contexte).resendSms(smsnoSentModel));
    }

    @Override
    public int getItemCount() {
        return smsnoSentModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView smsclient;
        ImageView btnsentsms ;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            smsclient = itemView.findViewById(R.id.smsclient);
            btnsentsms = itemView.findViewById(R.id.btnsentsms);
        }
    }
}
