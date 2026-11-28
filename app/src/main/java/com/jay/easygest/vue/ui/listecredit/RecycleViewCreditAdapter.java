package com.jay.easygest.vue.ui.listecredit;

import android.content.Context;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jay.easygest.R;
import com.jay.easygest.model.CreditModel;
import com.jay.easygest.vue.AfficherclientActivity;
import com.jay.easygest.vue.GestionActivity;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;


public class RecycleViewCreditAdapter extends RecyclerView.Adapter<RecycleViewCreditAdapter.ViewHolder>{
    private final ArrayList<CreditModel> listeCredits;
    private final Context context;

    public RecycleViewCreditAdapter(@Nullable Context context, ArrayList<CreditModel> listeCredits) {
        this.context = context;
        this.listeCredits = listeCredits;

    }

    @NonNull
    @Override
    public RecycleViewCreditAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_liste_credits,parent, false);
        return new RecycleViewCreditAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecycleViewCreditAdapter.ViewHolder holder, int position) {

        try {
            SpannableString content = new SpannableString(listeCredits.get(position).toString2());
            content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
            holder.txtlisteviewcodeclient.setText(content);
        }catch(Exception ex){
//            do nothing
        }

        holder.txtlisteviewsommecredit.setText(String.valueOf(listeCredits.get(position).getSommecredit()));
        holder.txtlisteviewreste.setText(String.valueOf(listeCredits.get(position).getReste()));
        holder.ly_list_credits.setTag(position);

        holder.ly_list_credits.setOnClickListener(v -> {
//            int position3 = (int)v.getTag();
            String activity = v.getContext().getClass().getName();
            if (activity.contains("GestionActivity")){
                assert context != null;
                ((GestionActivity)context).redirectToAfficherCreditActivity(listeCredits.get(position));
            }else {
                assert context != null;
                ((AfficherclientActivity)context).redirectToAfficherCreditActivity(listeCredits.get(position));}
        });

    }

    @Override
    public int getItemCount() {
        return listeCredits.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtlisteviewcodeclient;
        TextView txtlisteviewsommecredit;
        TextView txtlisteviewreste;
        LinearLayout ly_list_credits;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtlisteviewcodeclient = itemView.findViewById(R.id.txtlisteviewcodeclient);
            txtlisteviewsommecredit = itemView.findViewById(R.id.txtlisteviewsommecredit);
            txtlisteviewreste = itemView.findViewById(R.id.txtlisteviewreste);
            ly_list_credits = itemView.findViewById(R.id.ly_list_credits);
        }
    }
}
