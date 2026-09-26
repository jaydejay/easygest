package com.jay.easygest.vue.ui.propos;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.jay.easygest.BuildConfig;
import com.jay.easygest.databinding.FragmentAproposBinding;


/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class AproposFragment extends Fragment {

    private FragmentAproposBinding binding;



    public AproposFragment() {
        // Required empty public constructor

    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAproposBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        init();
        return root;
    }

    private void init(){

        String version ="EasyGest version : " + BuildConfig.VERSION_NAME
                +"\n"+"database version : " + BuildConfig.VERSION_CODE
                +"\n"+ " app version : " + BuildConfig.APP_VERSION_NAME ;
        binding.txteasygestversion.setText(version);
    }
}