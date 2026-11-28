package com.jay.easygest.vue.ui.listeversement;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jay.easygest.R;
import com.jay.easygest.model.VersementsModel;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.vue.AfficherCreditsClientActivity;
import com.jay.easygest.vue.GestionActivity;
import com.jay.easygest.vue.ui.listecredit.RecycleViewCreditAdapter;

import java.util.ArrayList;
import java.util.Date;


public class RecycleViewVersementAdapter extends RecyclerView.Adapter<RecycleViewVersementAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<VersementsModel> versements;

    public RecycleViewVersementAdapter(Context context, ArrayList<VersementsModel> versements) {
        this.context = context;
        this.versements = versements;
    }

    @NonNull
    @Override
    public RecycleViewVersementAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_liste_versement,parent, false);
        return new RecycleViewVersementAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecycleViewVersementAdapter.ViewHolder holder, int position) {

        holder.txtlisteversementdate.setText(MesOutils.convertDateToString(new Date(versements.get(position).getDateversement()))  );
        holder.txtlisteversementsomme.setText(String.valueOf(versements.get(position).getSommeverse()));
        holder.llayouteversement.setTag(position);

        holder.llayouteversement.setOnClickListener(v -> {
            try{
                int position1 = (int) v.getTag();
                String activity = v.getContext().getClass().getName();
                if (activity.contains("GestionActivity")){
                    ((GestionActivity)context).redirectToAfficheversementActivity(versements.get(position),position,this.getItemCount());
                }else {((AfficherCreditsClientActivity)context).redirectToAfficheversementActivity(versements.get(position),position,this.getItemCount());}
            }catch (Exception e){
                //do nothing
            }


        });

    }

    @Override
    public int getItemCount() {
        return versements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtlisteversementdate;
        TextView txtlisteversementsomme;
        LinearLayout llayouteversement;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtlisteversementdate = itemView.findViewById(R.id.txtlisteversementdate);
            txtlisteversementsomme = itemView.findViewById(R.id.txtlisteversementsomme);
            llayouteversement = itemView.findViewById(R.id.llayouteversement);
        }
    }
}
