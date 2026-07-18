/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Enregistrement;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author hp
 */
public class Controller {
    private String nom;
    private String prénom;
    private String phone;
    private String age;
    private int tél;
    private int Age;
    private Connection connecte;
    PreparedStatement prstmt;
    private View view;
    private List<Model> list;
    // Table pour afficher les données
    private DefaultTableModel table;
    
    public Controller(View view){
        this.view = view;
        this.table = (DefaultTableModel) view.getjTableClient().getModel();
        list = new ArrayList<>();
        
        // Action Boutton Ajouter
        view.getjButtonAjouter().addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent ae) {
            BouttonAjouter();
            }
        });
        
        // Action Boutton Recherche
        view.getjButtonRecherche().addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent ae) {
                try {
                    Recherche(view.getjTextFieldRecherche().getText());
                } catch (SQLException ex) {
                    Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
                }
              view.getjTextFieldRecherche().setText("");
            }
        });
        
        //Action Boutton Supprimer 
        view.getjButtonSupprimer().addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent ae) {
                try {
                    Supprimer();
                } catch (ClassNotFoundException ex) {
                    Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
        
        //Action Boutton Effacer
        view.getjButtonEffacer().addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent ae) {
                 ButtonEfaccer();
            }
        });
        
        // Action Boutton Fermer
        view.getjButtonFermer().addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent ae) {
                BoutonFermer();
            }
        });
        
        // Action Boutton Modifier
        view.getjButtonModifier().addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent ae) {
             Modifier();
            }
        });
    }
    
 /////////////////////////////////////////////////////////////////////////////////////////////////////////////   
    //Fonction Boutton Ajouter
    private void BouttonAjouter(){
     nom = view.getjTextFieldNom().getText();
     prénom = view.getjTextFieldPrénom().getText();
     phone = view.getjTextFieldPhone().getText();
     age = view.getjTextFieldAge().getText();
    int comp = 0;//initialisation de textField complete de départ vide
    String verification = view.getjTextFieldPhone().getText();
    if(verification.length()>9 && verification.length()<11){
     try{
         tél = Integer.parseInt(phone);
         Age = Integer.parseInt(age);     
     } catch(NumberFormatException ex){
      JOptionPane.showMessageDialog(view, "type entrer en Age est letter", "Message", JOptionPane.ERROR_MESSAGE);
      comp++;  
     }
     
     if(nom.isEmpty() || prénom.isEmpty() || phone.isEmpty() || age.isEmpty()){
         JOptionPane.showMessageDialog(view, "Tableau est vide complete", "Attantion", JOptionPane.ERROR_MESSAGE);
     }
     else 
         if(comp <1){
             try{
                 String ajouter = "INSERT INTO Tableau(Nom,Prénoms,Phone,Age) VALUES(?,?,?,?)";
                 ConnecteSqlite();
                 try{
                     prstmt = connecte.prepareStatement(ajouter);
                     prstmt.setString(1, nom);
                     prstmt.setString(2, prénom);
                     prstmt.setInt(3, tél);
                     prstmt.setInt(4, Age);
                     prstmt.executeUpdate();
                     table.addRow(new Object[]{nom,prénom,tél,Age});
                     JOptionPane.showMessageDialog(view, "Ajouter est réçue!");
                 } catch(SQLException e){
                     JOptionPane.showMessageDialog(view, e.getMessage());
                 } finally {
                     fermerConnexion();
                 }
                 // Effacer les Champs de texte après ajout
                 view.getjTextFieldNom().setText("");
                 view.getjTextFieldPrénom().setText("");
                 view.getjTextFieldPhone().setText("");
                 view.getjTextFieldAge().setText("");
             } catch(ClassNotFoundException ex){
             Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);    
             }
             
         }else{
             
         }
     
        
    }
    else{
        JOptionPane.showMessageDialog(view, "non +261 et debut 03 l'introduire et ", "Attantion!", JOptionPane.ERROR_MESSAGE);
    }
}
    
    
    // Fonction Boutton Supprimer 
    private void Supprimer() throws ClassNotFoundException{
        DefaultTableModel tableModel = (DefaultTableModel) view.getjTableClient().getModel();
        int row = view.getjTableClient().getSelectedRow();
        if(view.getjTableClient().getRowCount() == 0){
            JOptionPane.showMessageDialog(view, "TableClients est vide!");
        }
        else if(row <0){
            JOptionPane.showMessageDialog(view, "Selectionné la ligne supprimer", "Selectionne", JOptionPane.ERROR_MESSAGE);
        }
        else{
       int validation = JOptionPane.showConfirmDialog(view, "vous-voulez vraiment suprimer?", "Choix", JOptionPane.YES_NO_OPTION);
       if(validation == JOptionPane.YES_OPTION){
       try{
          String supprimer = "DELETE FROM Tableau WHERE Nom = ?"; 
          ConnecteSqlite();
          PreparedStatement pstmt = connecte.prepareStatement(supprimer);
          pstmt.setString(1, tableModel.getValueAt(view.getjTableClient().getSelectedRow(), 0).toString());
          pstmt.executeUpdate();
          JOptionPane.showMessageDialog(view, "d'après la selectionne,la supprimer est réçue");
          tableModel.removeRow(row);
            }catch(SQLException e){
               JOptionPane.showMessageDialog(view, " erreur:"+e.getMessage());
            } finally {
               fermerConnexion();
            }
       }
        }
        
    }
    
    
    // Fonction Boutton Recherche
    private void Recherche(String rechercheTerm) throws SQLException{
        try{
            ConnecteSqlite();
            String rechercheSqlite = "SELECT * FROM Tableau WHERE Nom LIKE? OR Prénoms LIKE? OR Phone LIKE? OR Age LIKE? ";
            PreparedStatement stmt = connecte.prepareStatement(rechercheSqlite);
            String recherche = "%" + rechercheTerm + "%";
            stmt.setString(1, recherche);
            stmt.setString(2, recherche);
            stmt.setString(3, recherche);
            stmt.setString(4, recherche);
            ResultSet rs = stmt.executeQuery();
            
            if(!rs.next()){  // si le condition false
          JOptionPane.showMessageDialog(view, "l'element ne trouve!", "Message", JOptionPane.INFORMATION_MESSAGE);
                 }
            else{
                String noms = rs.getString("Nom");
                String prénoms = rs.getString("Prénoms");
                String phones = rs.getString("Phone");
                String ages = rs.getString("Age");
                DefaultTableModel model = (DefaultTableModel) view.getjTableClient().getModel();
                model.addRow(new Object[]{noms,prénoms,phones,ages});   
            }
                 
        } catch(ClassNotFoundException ex){
            Logger.getLogger(Controller.class.getName()).log(Level.SEVERE,null,ex);
        } finally {
            fermerConnexion();
        }
        
    }
    
    
    // Fonction Boutton Effacer
    private void ButtonEfaccer(){
        view.getjTextFieldNom().setText("");
        view.getjTextFieldPrénom().setText("");
        view.getjTextFieldPhone().setText("");
        view.getjTextFieldAge().setText("");
    }
    
    //Fonction Boutton Fermer
    private void BoutonFermer(){
        int accepter = JOptionPane.showConfirmDialog(view, "Est-ce que vous vraiment quitter?", "Confirmation",JOptionPane.YES_NO_OPTION);
        if(accepter == JOptionPane.YES_OPTION){
            System.exit(0);
        }
    }
    
    // Fonction Boutton Modifier
    private void Modifier(){
    
   int comp = 0;
   int TEL = 0;
   int ageVraie = 0;
   DefaultTableModel tableauClient = (DefaultTableModel) view.getjTableClient().getModel();
   int row = view.getjTableClient().getSelectedRowCount();
   // Récupération des nouvelles valeurs depuis les champs de texte
   String nouveauNom = view.getjTextFieldNom().getText();
   String nouveauPrénoms = view.getjTextFieldPrénom().getText();
   String nouveauPhone = view.getjTextFieldPhone().getText();
   String nouveauAge = view.getjTextFieldAge().getText();
 
   
    // Vérification de la validité des données
   if(row >=  1){
       try{
         TEL = Integer.parseInt(nouveauPhone);
         ageVraie = Integer.parseInt(nouveauAge);
          } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(view, "Le téléphone doivent être des nombres!", "Message", JOptionPane.ERROR_MESSAGE);
            comp++;
        }
       if(comp < 1){
          try{
                
                ConnecteSqlite();
                connecte.setAutoCommit(false);

                String delete = "DELETE FROM Tableau WHERE Nom = ?";   
                PreparedStatement pstmt = connecte.prepareStatement(delete);
                pstmt.setString(1, tableauClient.getValueAt(view.getjTableClient().getSelectedRow(), 0).toString());
                pstmt.executeUpdate(); 
                
                // Insertion de la nouvelle entrée avec les colonnes réelles de la table
                String modify = "INSERT INTO Tableau(Nom,Prénoms,Phone,Age) VALUES(?,?,?,?)";
                PreparedStatement stmt = connecte.prepareStatement(modify);
                stmt.setString(1, nouveauNom);
                stmt.setString(2, nouveauPrénoms);
                stmt.setInt(3, TEL);
                stmt.setInt(4, ageVraie);
                stmt.executeUpdate();
                
                connecte.commit();
                
                tableauClient.removeRow(view.getjTableClient().getSelectedRow());
                tableauClient.addRow(new Object[]{nouveauNom, nouveauPrénoms, TEL, ageVraie});
                JOptionPane.showMessageDialog(view, "Modifier est bien succès","Modification",JOptionPane.INFORMATION_MESSAGE);

                view.getjTextFieldNom().setText("");
                view.getjTextFieldPrénom().setText("");
                view.getjTextFieldPhone().setText("");
                view.getjTextFieldAge().setText("");
            } catch (ClassNotFoundException | SQLException e){
                try {
                    if (connecte != null) connecte.rollback();
                } catch (SQLException ex) {
                    Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
                }
                JOptionPane.showMessageDialog(view, e.getMessage(), "Message", JOptionPane.ERROR_MESSAGE);
            } finally {
                fermerConnexion();
            }
           }else {
                    JOptionPane.showMessageDialog(view, "Lettre n'est pas valider par l'age", "Message", JOptionPane.ERROR_MESSAGE);
                    }
       }else{
                    JOptionPane.showMessageDialog(view, "Selectionné la ligne de tableau que vous modifier", "ERREUR", JOptionPane.ERROR_MESSAGE);
   }
}
    
 /////////////////////////////////////////////////////////////////////////////////////////////////////////////  
    // Fonction Connection se connecte en base de donnné
    private void ConnecteSqlite() throws ClassNotFoundException{
        try{
         //Connexion à la base de donnés SQLite
         Class.forName("org.sqlite.JDBC");
         connecte = DriverManager.getConnection("jdbc:sqlite:/media/amede/Disque/BASE DE DONNE/MVC/GestionPersonne/mvc.db");
        }catch(SQLException e){
          JOptionPane.showMessageDialog(view, e.getMessage());   
        }
    }

    // Ferme proprement la connexion, remet autoCommit à true pour la prochaine utilisation
    private void fermerConnexion(){
        if(connecte != null){
            try{
                if(!connecte.getAutoCommit()){
                    connecte.setAutoCommit(true);
                }
                connecte.close();
            } catch(SQLException e){
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, e);
            }
        }
    }
    
//////////////////////////////////////////////////////////////////////////////////////////////////////////////    

}