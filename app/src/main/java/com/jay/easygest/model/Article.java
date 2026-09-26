package com.jay.easygest.model;

import androidx.annotation.NonNull;

public class Article {
    private int id;
    private String designation;
    private Integer prix;
    private Integer nbrarticle;
    private Integer somme;

    public Article() {}

    public Article(String designation, Integer prix, Integer nbrarticle) {
        this.designation = designation;
        this.prix = prix;
        this.nbrarticle = nbrarticle;
        calculSomme();
    }
    public Article(int id, Integer prix, Integer nbrarticle) {
        this.id = id;
        this.prix = prix;
        this.nbrarticle = nbrarticle;
        calculSomme();
    }

    public int getId() {
        return id;
    }

    public Integer getPrix() {
        return prix;
    }

    public Integer getNbrarticle() {
        return nbrarticle;
    }

    public Integer getSomme() {
        return somme;
    }
    public String getDesignation() {
        return designation;
    }

    private void calculSomme(){

        this.somme = prix*nbrarticle;
    }

    public void setSomme(Integer somme) {
        this.somme = somme;
    }


    @NonNull
    @Override
    public String toString() {
        if (designation != null)
            return designation;
        else
            return "" + id;
    }


}
