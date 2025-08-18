/*
 * CountriesList.java
 * @author Luc Vannier
 *
 */

package info.vannier.gotha;

import java.io.*;
import java.util.*;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * contains a static method designed to import country list from a xml file
 * @author Luc Vannier
 */
public class CountriesList {
    public static ArrayList<Country> importCountriesFromXMLFile(File sourceFile){
        Document doc = ExternalDocument.getDocumentFromXMLFile(sourceFile);
        if (doc == null){
            return null;
        }
        ArrayList<Country> alCountries = new ArrayList<Country>();

        NodeList nl = doc.getElementsByTagName("ISO_3166-1_Entry");
        for (int i = 0; i < nl.getLength(); i++){
            Country country = new Country();
            Node n = nl.item(i);
            NodeList cnl = n.getChildNodes();
            for (int j = 0; j < cnl.getLength(); j++){
                Node cn = cnl.item(j);
                if (cn.getNodeName().equals("ISO_3166-1_Country_name")){
                    country.name = cn.getTextContent();
                }
                if (cn.getNodeName().equals("ISO_3166-1_Alpha-2_Code_element")){
                    country.setAlpha2Code(cn.getTextContent().replace("GB", "UK"));
                }
            }
            
            alCountries.add(country);
        }
        return alCountries;
    }
    
       public static ArrayList<String> getCountriesAbbr(){
        File f = new File(Gotha.runningDirectory, "documents/iso_3166-1_list_en.xml");
        if (f == null) {
            System.out.println("Country list file not found");
            return new ArrayList<>();
        }
        ArrayList<Country> alCountries = CountriesList.importCountriesFromXMLFile(f);
        if (alCountries == null) return new ArrayList<>();

        ArrayList<String> alAbbr = new ArrayList<>();
        for(Country c : alCountries){
            alAbbr.add(c.getAlpha2Code().replace("GB", "UK"));
        }
        return alAbbr;
    }
       
       public static String[] getCountriesAbbrList(){
        File f = new File(Gotha.runningDirectory, "documents/iso_3166-1_list_en.xml");
        if (f == null) {
            System.out.println("Country list file not found");
            return new String[0];
        }
        ArrayList<Country> alCountries = CountriesList.importCountriesFromXMLFile(f);
        if (alCountries == null) return new String[0];

        String[] listAbbr = new String[alCountries.size()];
        for(int i=0;i<alCountries.size();i++){
            listAbbr[i] = alCountries.get(i).getAlpha2Code();
        }

        return listAbbr;
    }       
       public static String[] getCountriesList(){
        File f = new File(Gotha.runningDirectory, "documents/iso_3166-1_list_en.xml");
        if (f == null) {
            System.out.println("Country list file not found");
            return new String[0];
        }
        ArrayList<Country> alCountries = CountriesList.importCountriesFromXMLFile(f);
        if (alCountries == null) return new String[0];

        String[] listAbbr = new String[alCountries.size()];
        for(int i=0;i<alCountries.size();i++){
            listAbbr[i] = alCountries.get(i).getAlpha2Code()+" ("+alCountries.get(i).name+")";
        }

        return listAbbr;
    }        
}




