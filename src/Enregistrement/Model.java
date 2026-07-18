/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Enregistrement;

/**
 *
 * @author hp
 */
public class Model {
    private String nom;
    private String prénom;
    private int age;
    private int phone;
    
    public Model(String nom,String prénom,int age,int phone){
        this.nom = nom;
        this.prénom = prénom;
        this.age = age;
        this.phone = phone;
    }
    
    public String setNom(){
        return nom;
    }
    public void setNom(String nom){
        this.nom = nom;
    }
    public String getPrénom(){
        return prénom;
    }
    public void setPrénom(String prénom){
        this.prénom = prénom;
    }
    public int getPhone(){
        return phone;
    }
    public void setPhone(int phone){
        this.phone = phone;
    }
    public int getAge(){
        return age;
    }
    public void setAge(int age){
        this.age = age;
    }
    
    
}
