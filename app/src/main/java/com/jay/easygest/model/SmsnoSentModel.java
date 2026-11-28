package com.jay.easygest.model;

import androidx.annotation.NonNull;

import com.jay.easygest.outils.MesOutils;

public class SmsnoSentModel {
    private Integer id;
    private Integer clientid;
    private ClientModel client;
    private final String message;
    private int smsid;
    private final String objet;


    public SmsnoSentModel(Integer clientid, String message,String objet) {

        this.clientid = clientid;
        this.message = message;
        this.objet = objet;
        calculUuid();
    }

    public SmsnoSentModel(Integer id, ClientModel client, String message, int smsid,String objet) {
        this.id = id;
        this.client = client;
        if (client != null) {
            this.clientid = client.getId();
        }
        this.message = message;
        this.smsid = smsid;
        this.objet = objet;

    }

    public Integer getId() {
        return id;
    }

    public Integer getClientid() {
        if (clientid == null && client != null) {
            return client.getId();
        }
        return clientid;
    }

    public ClientModel getClient() {
        return client;
    }

    public String getMessage() {
        return message;
    }

    public int getSmsid() {
        return smsid;
    }

    public String getObjet() {
        return objet;
    }

    public void calculUuid(){

        this.smsid = MesOutils.smsidnumbergenerator();
    }

    @NonNull
    @Override
    public String toString() {
        return ""+clientid;
    }
}
