/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package info.vannier.gotha;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

/**
 *
 * @author kamys
 */
public class Custom {
public static String getParameterDescription(String par){
    String txt = "";
    switch(par){
        case "defaultCountry":
            txt = "default country exported alongside location to h9 file";
            break;
        case "handicapAlternative":
            txt = "with True in MMS tournaments rank of stronger player is not lowered to handicap threshold";
            txt+= "\n example: player1 17k, player2 23k, threshold 20k, handicap by rank with no reduction";
            txt+= "\nwithout parameter handicap 3 stones, with parameter 6 stones";
            break;
        case "h9pin":
            txt = "with True EGD pin is added (if available) at the end of all rows in h9 file";
            break;
        case "h9win":
            txt = "with True number of wins will always be in h9 file (for better readability in EGD)";
            txt+= "\nit will be placed in the first free column or in the 4th one if all are used for breakers";
            break;
        case "playersManagerSearch":
            txt = "with True you can search already added players in Players Manager window";
            txt+="\nit will work similar to search in Games window";                    
            break;
        case "pageSizeDefault":
            txt = "with True you use default page size of your system instead of letter";
            break;
        case "printGrade":
            txt = "with True you always print and export/publish grade instead of rank";
            break;
        case "resultSheetsAlternative":
            txt = "with True sheets are printed in sorted order (after mass cut, minimum 8 tables)";
            txt+="\nexample for 18 tables:";
            txt+="\n(default) Page 1 - 1,2,3,4 ; 2 - 5,6,7,8 ; 3 - 9,10,11,12 ; 4 - 13,14,15,16 ; 5 - 17,18";
            txt+="\n(with par) Page 1 - 1,6,11,16 ; 2 - 2,7,12,17 ; 3 - 3,8,13,18 ; 4 - 4,9,14 ; 5 - 5,10,15";
            break;
        case "topFin":
            txt = "with True in McMahon groups window you see only players with FIN status";
            //txt+="\nin TopBar and TopBar-1 tables";
            break;
        case "tourName":
            txt = "default tournament full name";
            break;
        case "tourShortName":
            txt = "default tournament short name";
            break;
        case "tourLocation":
            txt = "default tournament location";
            break;
        case "tourDirector":
            txt = "default tournament director";
            break;
        case "tourRounds":
            txt = "default tournament number of rounds";
            break;
        case "rankPL":
            txt = "wartość True pozwala na opcję przeliczania stopni:";
            txt+="\nawans modelowy +50 i spadek -101(bliższe systemowi PSG)";
            txt+="\ngłówna niedogodność to brak uwzględnienia resetów GoR";
            break;
        case "zeroFloor":
            txt = "wartość True pozwala ustawić poziom McMahon 0 na wartości McMahon Floor";
            txt+="\n(eksperymentalne - tylko tryb Stand-Alone)";
            txt+= "\nniewskazane w turniejach McMahonowych stosujących handicapy";
            break;
        case "mcmahonHandicap":
        case "swissHandicap":
        case "swisscatHandicap":    
        case "swisshandiHandicap":
        case "cupHandicap":
        case "breizhHandicap":    
            txt = "default handicap settings for a system";
            break;
        case "mcmahonPlacement":
        case "swissPlacement":
        case "swisscatPlacement":    
        case "swisshandiPlacement":
        case "cupPlacement":
        case "breizhPlacement":    
            txt = "default breakers for a system";
            break;
        case "mcmahonSpecialResults":
        case "swissSpecialResults":
        case "swisscatSpecialResults":    
        case "swisshandiSpecialResults":
        case "cupSpecialReesults":
        case "breizhSpecialResults":    
            txt = "default special results for a system";
            break;   
        case "mcmahonGames":
        case "swissGames":
        case "swisscatGames":    
        case "swisshandiGames":
        case "cupGames":
        case "breizhGames":    
            txt = "default game settings for a system";
            break;            
        case "mcmahonPairing":
        case "swissPairing":
        case "swisscatPairing":    
        case "swisshandiPairing":
        case "cupPairing":
        case "breizhPairing":    
            txt = "default pairing settings for a system";
            break; 
        case "teamPlacement":
            txt = "default breakers for a team tournament";
            break;
        case "publish":
            txt = "default publish settings";
            break;
        case "publishGames":
            txt = "default publish games settings";
            break;
        case "publishStandings":
            txt = "default publish standings settings";
            break;            
        default:
            return "";
    }
    return txt;
}

public static ArrayList<String> getParametersTrueFalse(){
ArrayList<String> alPar = new ArrayList<>();
alPar.add("choose");
alPar.add("handicapAlternative");
alPar.add("h9pin");
alPar.add("h9win");
alPar.add("pageSizeDefault");
alPar.add("playersManagerSearch");
alPar.add("printGrade");
if(Gotha.getPreference("defaultCountry").equalsIgnoreCase("PL"))alPar.add("rankPL");
alPar.add("resultSheetsAlternative");
alPar.add("topFin");
if(Gotha.getPreference("defaultCountry").equalsIgnoreCase("PL"))alPar.add("zeroFloor");
return alPar;
}
@SuppressWarnings("unchecked")
public static JComboBox addParametersTrueFalseToComboBox(JComboBox cb){
    return ArrayListToComboBox(cb,getParametersTrueFalse());
}
public static ArrayList<String> getParametersToSet(){
ArrayList<String> alPar = new ArrayList<>();
alPar.add("defaultCountry");
alPar.add("tourDirector");
alPar.add("tourLocation");
alPar.add("tourRounds");
alPar.add("tourName");
alPar.add("tourShortName");
alPar.add("mcmahonHandicap");
alPar.add("swissHandicap");
alPar.add("swisscatHandicap");
alPar.add("swisshandiHandicap");
alPar.add("cupHandicap");
alPar.add("breizhHandicap");
alPar.add("mcmahonPlacement");
alPar.add("swissPlacement");
alPar.add("swisscatPlacement");
alPar.add("swisshandiPlacement");
alPar.add("cupPlacement");
alPar.add("breizhPlacement");
alPar.add("mcmahonSpecialResults");
alPar.add("swissSpecialResults");
alPar.add("swisscatSpecialResults");
alPar.add("swisshandiSpecialResults");
alPar.add("cupSpecialReesults");
alPar.add("breizhSpecialResults");
alPar.add("mcmahonGames");
alPar.add("swissGames");
alPar.add("swisscatGames");
alPar.add("swisshandiGames");
alPar.add("cupGames");
alPar.add("breizhGames");
alPar.add("mcmahonPairing");
alPar.add("swissPairing");
alPar.add("swisscatPairing");
alPar.add("swisshandiPairing");
alPar.add("cupPairing");
alPar.add("breizhPairing");
alPar.add("teamPlacement");
  
return alPar;
}

public static ArrayList<String> getParametersAll(){
    ArrayList<String> alPar = getParametersTrueFalse();
    alPar.addAll(getParametersToSet());
    return alPar;
}
public static String getFeatureDescription(String feat){
    String txt = "";
    switch(feat){
        case "defaultKomi":
            txt = "default komi changed from 7.5 to 6.5";
            break;
        case "h9koma":
            txt = "handling a comma with export of Location to h9 file (for example CZ,Praha)";
            break;
        case "importModelGor":
            txt = "when importing players from xml, GoR for amateur players is set to model one if it is missing in a file";
            break;
        case "importMacMahon39":
            txt = "import tournament from MacMahon 3.9 (players,games,some settings)";
            break;
        case "mmsWithoutHandi":
            txt = "handicaps switched off by default in McMahon system (threshold set to 30k)";
            break;
        case "playersNotImported":
            txt = "listing not imported players (from xml)";
            break;
        case "proRankExport":
            txt = "pro players in all exports and prints have their real ranks instead of 7d-8d-9d";
            break;
        case "setDefault":
            txt = "possibility to set default value for handicap settings, breakers";
            txt+="\ntournament name, country, location, director, number of rounds";
            break;
        case "swissHandi":
            txt = "new system Swiss with handicaps so you don't waste a breaker slot for CAT in handicap tournaments";
            break;
        case "topBar34":
            txt = "adding 2 McMahon groups (top bar +3 i +4)";
            break;
        case "mmsLimitations":
            txt = "removal of mcmahon floor/bar limitations";
            break;
        default:
    return "";            
    }
return txt;
}
public static void generatePreferences(File f){
        Writer output;
        try {
            output = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), "UTF-8"));
        } catch (IOException ex) {
            Logger.getLogger(ExternalDocument.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }
        try{
        output.write("OpenGothaCustom_Preferences"); 
        for(String par:getParametersAll()){
         if(!Gotha.getPreference(par).isEmpty())output.write("\n"+par+";"+Gotha.getPreference(par));
        }
        output.close();
        JOptionPane.showMessageDialog(null, "Preferences have been save to file "+f.getAbsolutePath());
        } catch (IOException ex) {
            Logger.getLogger(ExternalDocument.class.getName()).log(Level.SEVERE, null, ex);
        }
}
public static void importPreferences(File f){
        ArrayList<String> alLines = new ArrayList<>();    
        try {
            FileInputStream fis = new FileInputStream(f);
            try (BufferedReader d = new BufferedReader(new InputStreamReader(fis, java.nio.charset.Charset.forName("UTF-8")))) {
                String s;
                do {
                    s = d.readLine();
                    if (s != null) {
                        alLines.add(s);
                    }
                } while (s != null);
            }
        } catch (IOException ex) {
            Logger.getLogger(ExternalDocument.class.getName()).log(Level.SEVERE, null, ex);
        }
        if(!alLines.get(0).equalsIgnoreCase("OpenGothaCustom_Preferences")){
            JOptionPane.showMessageDialog(null, "Wrong file format!");
            return;
        }
        for(String strLine:alLines){
         if(strLine.contains(";")){
             String[] line = strLine.split(";");
             Gotha.setPreference(line[0], line[1]);
         }   
        }
        JOptionPane.showMessageDialog(null, "Custom Preferences have been imported");
}

   public static String handicapToKomi(int handicap){
       switch(handicap){
           case 0: return "6.5";
           case 10: return "-4.5";
           case 11: return "-9.5";
           case 12: return "-14.5";
           case 13: return "-19.5";
           case 14: return "-24.5";
           case 15: return "-29.5";
           case 16: return "-34.5";
           case 17: return "-39.5";
           case 18: return "-44.5";
           case 19: return "-49.5";
           case 20: return "-54.5";
           case 21: return "-59.5";
           case 22: return "-64.5";
           case 23: return "-69.5";
           case 24: return "-74.5";
           case 25: return "-79.5";
           case 26: return "-84.5";
           case 27: return "-89.5";
           case 28: return "-94.5";
           case 29: return "-99.5";
           case 30: return "-104.5";
           default: return "0.5";
       }
   }

@SuppressWarnings("unchecked")
    public static JComboBox ArrayListToComboBox(JComboBox cmb, ArrayList<String> al){
                String[] items = new String[al.size()];
                al.toArray(items);
                cmb.setModel(new DefaultComboBoxModel<>(items));
                return cmb;
    }
    
}
