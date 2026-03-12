/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package info.vannier.gotha;

import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.*;

/**
 *
 * @author kamys
 */
public class MacMahon39 implements java.io.Serializable {

    private final ArrayList<Player> players;
    private final ArrayList<Game> games;
    private final int rounds;
    private final String name;
    private final String mmBar;
    private final String mmFloor;
    private final boolean isMMBar;
    private final boolean isMMFloor;
    private final boolean rankFromRating;//no settings in Open Gotha
    private final boolean isHandicapBelow;
    private final boolean isHandicapReduction;
    private final boolean isHandicapLimit;
    private final boolean handicapUsed;
    private final boolean handicapByRank;
    private final String handicapBelow;
    private final int handicapReduction;
    private final int handicapLimit;
    private final ArrayList<String> breakers;
    private int[] plaCriteria;
    private final Player[] byePlayers;

    MacMahon39(Document doc) {
        NodeList nl = doc.getElementsByTagName("Tournament");
        Node n = nl.item(0);
        Element el = (Element) n;
        String strRoundNumbers = ExternalDocument.extractValueD("NumberOfRounds", el, "5");
        rounds = Integer.parseInt(strRoundNumbers);
        name = ExternalDocument.extractValueD("Name", el, "");
        mmBar = ExternalDocument.extractValueD("UpperMacMahonBarLevel", el, "1d");
        mmFloor = ExternalDocument.extractValueD("LowerMacMahonBarLevel", el, "30k");
        String strIsBar = ExternalDocument.extractValueD("UpperMacMahonBar", el, "true");
        isMMBar = strIsBar.equals("true");
        String strIsFloor = ExternalDocument.extractValueD("LowerMacMahonBar", el, "true");
        isMMFloor = strIsFloor.equals("true");
        String strRankFromRating = ExternalDocument.extractValueD("RatingDeterminesRank", el, "false");
        rankFromRating = strRankFromRating.equals("true");         
        String strHandicapUsed = ExternalDocument.extractValueD("HandicapUsed", el, "false");
        handicapUsed = strHandicapUsed.equalsIgnoreCase("true");
        String strIsHandicapBelow = ExternalDocument.extractValueD("HandicapBelow", el, "true");
        isHandicapBelow = strIsHandicapBelow.equalsIgnoreCase("true");
        handicapBelow = ExternalDocument.extractValueD("HandicapBelowLevel", el, "30k");
        String strIsHandicapReduction = ExternalDocument.extractValueD("HandicapAdjustment", el, "true");
        isHandicapReduction = strIsHandicapReduction.equalsIgnoreCase("true");
        String strHandicapReduction = ExternalDocument.extractValueD("HandicapAdjustmentValue", el, "0");
        handicapReduction = -1 * Integer.parseInt(strHandicapReduction);
        String strIsHandicapLimit = ExternalDocument.extractValueD("HandicapLimit", el, "true");
        isHandicapLimit = strIsHandicapLimit.equalsIgnoreCase("true");
        String strHandicapLimit = ExternalDocument.extractValueD("HandicapLimitValue", el, "9");
        handicapLimit = Integer.parseInt(strHandicapLimit);
        String strHandicapByRank = ExternalDocument.extractValueD("HandicapByLevel", el, "false");
        handicapByRank = strHandicapByRank.equalsIgnoreCase("true");
        NodeList nlwall = doc.getElementsByTagName("Walllist");
        Node nwall = nlwall.item(0);
        Element elwall = (Element) nwall;
        breakers = ExternalDocument.extractValues("ShortName", elwall);
        setPlacementCriteria();

        players = getPlayersFromMM39(doc);
        games = getGamesFromMM39(doc, players);
        byePlayers = getByePlayersFromMM39(doc);
    }

    private ArrayList<Player> getPlayersFromMM39(Document doc) {
        ArrayList<Player> alPl = new ArrayList<>();
        NodeList nl = doc.getElementsByTagName("GoPlayer");
        //NodeList nl = doc.getElementsByTagName("IndividualParticipant");
        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            Element el = (Element) n;
            Element elpar = (Element) n.getParentNode();
            String egfpin = ExternalDocument.extractValueD("EgdPin", el, "");
            if(egfpin.length()<8)egfpin = "";
            String id39 = ExternalDocument.extractValueD("Id", elpar, "1");
            String firstname = ExternalDocument.extractValueD("FirstName", el, " ");
            String surname = ExternalDocument.extractValueD("Surname", el, " ");
            String club = ExternalDocument.extractValueD("Club", el, "");
            String country = ExternalDocument.extractValueD("Country", el, "").toUpperCase();
            String strRank = ExternalDocument.extractValueD("GoLevel", el, "30k");
            int rank = Player.convertKDPToInt(strRank);
            String strGoR = ExternalDocument.extractValueD("Rating", el, "-901");
            int gor = Integer.parseInt(strGoR);
            if(ExternalDocument.extractValueD("Rating", el, "-901").equals("-901") && !strRank.toLowerCase().endsWith("p")){
                gor = Player.ratingFromRank(rank);
            }            
            String strSmms = ExternalDocument.extractValueD("SuperBarMember", elpar, "false");
            int smms = 0;
            if (strSmms.equals("true")) {
                smms = 1;
            }
            String strPreliminary = ExternalDocument.extractValueD("PreliminaryRegistration", elpar, "false");
            String regStatus = "FIN";
            if (strPreliminary.equals("true")) {
                regStatus = "PRE";
            }

            boolean[] participating = new boolean[Gotha.MAX_NUMBER_OF_ROUNDS];
            for (int r = 0; r < participating.length; r++) {
                participating[r] = true;
            }
            try {
                ArrayList<String> values = ExternalDocument.extractValues("NotPlayingInRound", elpar);
                for (String value : values) {
                    int missingRound = Integer.parseInt(value);
                    participating[missingRound - 1] = false;
                }
            } catch (Exception ex) {
                Logger.getLogger(MacMahon39.class.getName()).log(Level.SEVERE, null, ex);
            }
            try {
                Player p = new Player(surname, firstname, country, club, egfpin, "", "", "", "", rank, gor, "", strRank, smms, regStatus);
                p.setParticipating(participating);
                p.setUserName(id39);
                alPl.add(p);
            } catch (PlayerException ex) {
                Logger.getLogger(MacMahon39.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return alPl;
    }

    private ArrayList<Game> getGamesFromMM39(Document doc, ArrayList<Player> players) {
        ArrayList<Game> alG = new ArrayList<>();
        NodeList nl = doc.getElementsByTagName("Pairing");

        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            Element el = (Element) n;
            Element elpar = (Element) n.getParentNode();
            String strRoundNumber = ExternalDocument.extractValueD("RoundNumber", elpar, "1");
            int roundNumber = Integer.parseInt(strRoundNumber) - 1;
            String strBoardNumber = ExternalDocument.extractValueD("BoardNumber", el, "" + i);
            int boardNumber = Integer.parseInt(strBoardNumber) - 1;
            String strByeGame = ExternalDocument.extractValueD("PairingWithBye", el, "false");
            boolean byeGame = strByeGame.equalsIgnoreCase("true");
            if (byeGame) {
                continue;
            }
            String strWhiteId = ExternalDocument.extractValueD("White", el, "1");
            Player whitePlayer = getPlayerFromUserId(players, strWhiteId);
            String strBlackId = ExternalDocument.extractValueD("Black", el, "2");
            Player blackPlayer = getPlayerFromUserId(players, strBlackId);
            boolean knownColor = true;
            String strHandicap = ExternalDocument.extractValueD("Handicap", el, "0");
            int handicap = Integer.parseInt(strHandicap);
            String strResult = ExternalDocument.extractValueD("Result", el, "?-?");
            String strResultRef = ExternalDocument.extractValueD("ResultByReferee", el, "false");
            boolean resultRef = strResultRef.equalsIgnoreCase("true");
            if (resultRef) {
                strResult += "!";
            }
            try {
                Game g = new Game(roundNumber, boardNumber, whitePlayer, blackPlayer, knownColor, handicap, Game.RESULT_UNKNOWN);
                g.setResult(strResult, false);
                alG.add(g);
            } catch (Exception ex) {
                Logger.getLogger(MacMahon39.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        return alG;
    }

    private Player[] getByePlayersFromMM39(Document doc){
        Player[] bPlayers = new Player[Gotha.MAX_NUMBER_OF_ROUNDS];

        for (int r = 0; r < bPlayers.length; r++) {
            bPlayers[r] = null;
        }
        NodeList nl = doc.getElementsByTagName("Pairing");

        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            Element el = (Element) n;
            Element elpar = (Element) n.getParentNode();

            String strByeGame = ExternalDocument.extractValueD("PairingWithBye", el, "false");
            boolean byeGame = strByeGame.equalsIgnoreCase("true");
            if (byeGame) {
            String strRoundNumber = ExternalDocument.extractValueD("RoundNumber", elpar, "1");
            int roundNumber = Integer.parseInt(strRoundNumber) - 1;
            String strBlackId = ExternalDocument.extractValueD("Black", el, "2");
            Player blackPlayer = getPlayerFromUserId(players, strBlackId);
            bPlayers[roundNumber] = blackPlayer;
            }
        }
        return bPlayers;
    }
    
    private Player getPlayerFromUserId(ArrayList<Player> players, String uid) {
        for (Player p : players) {
            if (p.getUserName().equals(uid)) {
                return p;
            }
        }
        return new Player();
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public ArrayList<Game> getGames() {
        return games;
    }

    public int getRounds() {
        return rounds;
    }

    public String getName() {
        return name;
    }

    public String getMMBar() {
        if(!isMMBar)return "9d";
        return mmBar;
    }

    public String getMMFloor() {
        if(!isMMFloor)return "30k";
        return mmFloor;
    }

    public boolean isRankFromRating(){
        return rankFromRating;
    }
    public boolean isHandicap() {
        return handicapUsed;
    }

    public String getHandicapBelow() {
        if(!isHandicapBelow)return "9d";
        return handicapBelow;
    }

    public int getHandicapReduction() {
        if(!isHandicapReduction)return 0;
        return handicapReduction;
    }

    public int getHandicapLimit() {
        if (!handicapUsed) {
            return 0;
        }
        if(!isHandicapLimit)return 30;
        return handicapLimit;
    }
    
    public boolean getHandicapByRank(){
        return handicapByRank;
    }

    public ArrayList<String> getBreakers() {
        return breakers;
    }

    private void setPlacementCriteria() {
        plaCriteria = new int[PlacementParameterSet.PLA_MAX_NUMBER_OF_CRITERIA];
        for (int i = 0; i < PlacementParameterSet.PLA_MAX_NUMBER_OF_CRITERIA; i++) {
            plaCriteria[i] = getBreaker(i);
        }
    }

    public int[] getPlacementCriteria() {
        return plaCriteria;
    }

    public int getBreaker(int index) {
        if (index > breakers.size() - 1) {
            return PlacementParameterSet.PLA_CRIT_NUL;
        }
        if(breakers.get(0).equalsIgnoreCase("Points"))return translateBreaker(breakers.get(index), true);
        return translateBreaker(breakers.get(index), false);
    }

    public Player[] getByePlayers(){
        return byePlayers;
    }
    
    public int translateBreaker(String breaker, boolean swiss) {
        switch (breaker) {
            case "Points":
                return PlacementParameterSet.PLA_CRIT_NBW;
            case "Score"://0.5 score for not playing
            case "ScoreX"://0 score for not playing
                return PlacementParameterSet.PLA_CRIT_MMS;
            case "SOS":
                if (swiss) {
                    return PlacementParameterSet.PLA_CRIT_SOSW;
                }
                return PlacementParameterSet.PLA_CRIT_SOSM;
            case "SOSOS":
                if (swiss) {
                    return PlacementParameterSet.PLA_CRIT_SOSOSW;
                }
                return PlacementParameterSet.PLA_CRIT_SOSOSM;
            case "SODOS":
                if (swiss) {
                    return PlacementParameterSet.PLA_CRIT_SODOSW;
                }
                return PlacementParameterSet.PLA_CRIT_SODOSM;
            case "SORP"://sum of result points - not available in Open Gotha
                return PlacementParameterSet.PLA_CRIT_NUL;
            default:
                return PlacementParameterSet.PLA_CRIT_NUL;
        }
    }
}
