package com.marenegra.api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Capitao {
    @Id
    @GeneratedValue
    private long id;

    @Column(unique = true)
    private String nome;

    private int vida;
    private int ouro;
    private String bau;

    public Capitao() {

    }

    public long getId() {return id;}
    public String getNome() {return nome;}
    public int getVida() {return vida;}
    public int getOuro() {return ouro;}
    public String getBau() {return bau;}

    public void setNome(String nome) { this.nome = nome;}
    public void setVida(int vida) {this.vida = vida;}
    public void setOuro(int ouro) {this.ouro = ouro;}
    public void setBau(String bau) {this.bau = bau;}
}
