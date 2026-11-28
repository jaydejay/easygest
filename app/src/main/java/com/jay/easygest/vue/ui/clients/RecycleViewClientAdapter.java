package com.jay.easygest.vue.ui.clients;

import android.content.Context;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jay.easygest.R;
import com.jay.easygest.controleur.Clientcontrolleur;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.vue.GestionActivity;
import com.jay.easygest.vue.ui.listecredit.RecycleViewCreditAdapter;

import java.util.ArrayList;


public class RecycleViewClientAdapter extends RecyclerView.Adapter<RecycleViewClientAdapter.ViewHolder> {
    private final ArrayList<ClientModel> listeClients;
    private final Context context;

    public RecycleViewClientAdapter(Context context, ArrayList<ClientModel> listeClients) {
        this.context = context;
        this.listeClients = listeClients;
    }

    @NonNull
    @Override
    public RecycleViewClientAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_client,parent, false);
        return new RecycleViewClientAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecycleViewClientAdapter.ViewHolder holder, int position) {

        try {
            SpannableString content = new SpannableString(listeClients.get(position).getCodeclient());
            content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
            holder.txtlstcodeclient.setText(content);
        }catch (Exception ex){
//            do nothing
        }

        holder.txtlstnom.setText(String.valueOf(listeClients.get(position).getNom()));
        holder.txtlstprenoms.setText(String.valueOf(listeClients.get(position).getPrenoms()));
        holder.btnlstnewcredit.setTag(position);
        holder.btnlstsupprimer.setTag(position);
        holder.txtlstcodeclient.setTag(position);

        holder.btnlstnewcredit.setOnClickListener(v -> {
            int position3 = (int)v.getTag();
            Clientcontrolleur clientcontrolleur = Clientcontrolleur.getClientcontrolleurInstance(context);
            clientcontrolleur.setClient(listeClients.get(position));
            ((GestionActivity)context).redirectToNouveauCreditActivity(listeClients.get(position));
        });

        holder.btnlstsupprimer.setOnClickListener(v -> {
            int position2 = (int)v.getTag();
            ((GestionActivity)context).supprimerClient(listeClients.get(position));

        });

        holder.txtlstcodeclient.setOnClickListener(v -> {
            int position1 = (int)v.getTag();
            ((GestionActivity)context).redirectToAfficherClientActivity(listeClients.get(position));

        });
    }

    @Override
    public int getItemCount() {
        return listeClients.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtlstcodeclient;
        TextView txtlstnom;
        TextView txtlstprenoms;
        ImageButton btnlstnewcredit;
        ImageButton btnlstsupprimer;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtlstcodeclient = itemView.findViewById(R.id.txtlstcodeclient);
            txtlstnom = itemView.findViewById(R.id.txtlstnom);
            txtlstprenoms = itemView.findViewById(R.id.txtlstprenoms);
            btnlstnewcredit = itemView.findViewById(R.id.btnlstnewcredit);
            btnlstsupprimer = itemView.findViewById(R.id.btnlstsupprimer);
        }
    }
}
