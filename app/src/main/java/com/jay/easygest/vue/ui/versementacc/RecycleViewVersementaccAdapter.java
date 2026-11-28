package com.jay.easygest.vue.ui.versementacc;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jay.easygest.R;
import com.jay.easygest.model.VersementsaccModel;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.vue.AfficherCreditsClientActivity;

import java.util.ArrayList;
import java.util.Date;


public class RecycleViewVersementaccAdapter extends RecyclerView.Adapter<RecycleViewVersementaccAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<VersementsaccModel> versements;

    public RecycleViewVersementaccAdapter(Context context, ArrayList<VersementsaccModel> versements) {
        this.context = context;
        this.versements = versements;
    }

    @NonNull
    @Override
    public RecycleViewVersementaccAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_liste_versementacc,parent, false);
        return new RecycleViewVersementaccAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecycleViewVersementaccAdapter.ViewHolder holder, int position) {

        holder.listevsmtaccdate.setText(MesOutils.convertDateToString(new Date(versements.get(position).getDateversement()))  );
        holder.listevsmtaccsomme.setText(String.valueOf(versements.get(position).getSommeverse()));
        holder.listevsmtaccnacc.setText(String.valueOf(versements.get(position).getAccount().getNumeroaccount()));
        holder.llayoutlistevsmtacc.setTag(position);


        holder.llayoutlistevsmtacc.setOnClickListener(v -> {

            try{
                int position1 = (int) v.getTag();
                ((AfficherCreditsClientActivity)context).redirectToAfficheversementaccActivity(versements.get(position),position,this.getItemCount());
            } catch (Exception e){
                //do nothing
            }
        });

    }

    @Override
    public int getItemCount() {
        return versements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView listevsmtaccdate;
        TextView listevsmtaccsomme;
        TextView listevsmtaccnacc;
        LinearLayout llayoutlistevsmtacc;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            listevsmtaccdate = itemView.findViewById(R.id.listevsmtaccdate);
            listevsmtaccsomme = itemView.findViewById(R.id.listevsmtaccsomme);
            listevsmtaccnacc = itemView.findViewById(R.id.listevsmtaccnacc);
            llayoutlistevsmtacc = itemView.findViewById(R.id.llayoutlistevsmtacc);
        }
    }
}
