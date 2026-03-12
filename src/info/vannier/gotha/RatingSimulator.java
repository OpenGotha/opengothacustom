/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package info.vannier.gotha;

import java.awt.Color;
import java.awt.Component;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author kamys
 */
public class RatingSimulator {

    public static double getGorDiff(int gorStart, int gorOpp, double result) {
    //result 1 win, 0.5 tie, 0 loss    
        double con = Math.pow((3300 - gorStart) * 0.005, 1.6);
        double sa = result;
        double se = 1 / (1 + Math.exp(mappingEgd(gorOpp) - mappingEgd(gorStart)));
        double bonus = Math.log(1 + Math.exp((2300 - gorStart) * 0.0125)) / 5;
        return con * (sa - se) + bonus;
    }

    private static double mappingEgd(int gor) {
        return -7 * Math.log(3300 - gor);
    }

    public static double getGorDiff(Game g, Player p) {
        if (g == null || !g.isClearResult() || g.getHandicap()>9) {
            return 0;
        }        
        Player wP = g.getWhitePlayer();
        Player bP = g.getBlackPlayer();
        int gorCorr = getGorHandicapCorrection(g.getHandicap());
        int gorOpp;
        double res;
        if (wP.hasSameKeyString(p)) {
            gorOpp = bP.getRating() + gorCorr;
        } else if (bP.hasSameKeyString(p)) {
            gorOpp = wP.getRating() - gorCorr;
        } else {
            return 0;
        }
        res = getPlayerResult(g,p);
/*        
        if (g.getResult() == Game.RESULT_EQUAL || g.getResult() == Game.RESULT_EQUAL_BYDEF) {
            res = 0.5;
        } else if (g.isWinner(p)) {
            res = 1;
        } else {
            res = 0;
        }
*/
        return getGorDiff(p.getRating(), gorOpp, res);
    }

    public static double getPlayerResult(Game g, Player p){
        if (!g.isClearResult()){
            return -1;
        } else if (g.getResult() == Game.RESULT_EQUAL || g.getResult() == Game.RESULT_EQUAL_BYDEF) {
            return 0.5;
        } else if (g.isWinner(p)) {
            return 1;
        } else {
            return 0;
        }        
    }
    public static double getGorDiffSum(TournamentInterface tournament, Player p){
        double sum = 0;
        try {        
            ArrayList<Game> games = tournament.gamesPlayedBy(p);
            for(Game g:games){
                if(g!=null){
                    sum+=getGorDiff(g,p)*tournament.getTournamentParameterSet().getGeneralParameterSet().getTournamentClassMultiplier();
                }
            }
        } catch (RemoteException ex) {
            Logger.getLogger(RatingSimulator.class.getName()).log(Level.SEVERE, null, ex);
        }
        return sum;
    }
    public static int getGorHandicapCorrection(int handicap) {
        if (handicap == 0) {
            return 0;
        }
        if (handicap > 0) {
            return handicap * 100 - 50;
        }
        return -handicap * 100 + 50;
    }
    
    public static JTable playerOpponentsWithGor(JTable t, TournamentInterface tournament, Player p){
        try {
            ArrayList<Game> games = tournament.gamesPlayedBy(p);
            DefaultTableModel model = (DefaultTableModel) t.getModel();
            GameComparator gameComparator = new GameComparator(GameComparator.ROUND_ORDER);
            Collections.sort(games, gameComparator);
            model.setRowCount(games.size());

            for(int i=0;i<games.size();i++){
                Game g = games.get(i);
                Player pOpp = tournament.opponent(g, p);
                model.setValueAt(""+(g.getRoundNumber()+1), i, 0);
                model.setValueAt(pOpp.fullName(), i, 1);
                model.setValueAt(Player.convertIntToKD(pOpp.getRank()), i, 2);
                model.setValueAt(pOpp.getRating(), i, 3);
                model.setValueAt(g.getPlayerColor(p), i, 4);
                model.setValueAt(g.getHandicap(), i, 5);
                double tcm = tournament.getTournamentParameterSet().getGeneralParameterSet().getTournamentClassMultiplier();
                model.setValueAt(String.format("%.3f", getGorDiff(g,p)*tcm), i, 6);
                model.setValueAt(getPlayerResult(g,p), i, 7);              
            }
            t = getOpponentsRenderer(t);
        } catch (RemoteException ex) {
            Logger.getLogger(RatingSimulator.class.getName()).log(Level.SEVERE, null, ex);
        }
        return t;
    }
    
    private static JTable getOpponentsRenderer(JTable t){
t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer()
{
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
    {
        final Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        JLabel label = (JLabel)c;
        double res = Double.parseDouble(table.getValueAt(row, 7).toString());
        if(res==1){            
            c.setBackground(new Color(144, 238, 144));
        } else if(res==0){
            c.setBackground(new Color(255, 190, 190));
        } else if(res==0.5){
            c.setBackground(Color.yellow);
        } else {
            c.setBackground(Color.white);
        }
        switch(column){
            case 1:
        label.setHorizontalAlignment(JLabel.LEFT);        
                break;
            case 3:    
            case 6:
        label.setHorizontalAlignment(JLabel.RIGHT);                
                break;
            default:
        label.setHorizontalAlignment(JLabel.CENTER);        
        }        
        return label;
    }
});
return t;
    }
    public static JTable playersWithGor(JTable t, TournamentInterface tournament){
            DefaultTableModel model = (DefaultTableModel) t.getModel();
        ArrayList<ScoredPlayer> alOrderedScoredPlayers = null;
        try {
            TournamentParameterSet tps = tournament.getTournamentParameterSet();
            int roundNumber = tps.getGeneralParameterSet().getNumberOfRounds() - 1;
            alOrderedScoredPlayers = tournament.orderedScoredPlayersList(roundNumber, tps.getPlacementParameterSet());
            // Eliminate non-players
            for (Iterator<ScoredPlayer> it = alOrderedScoredPlayers.iterator(); it.hasNext();) {
                ScoredPlayer sP = it.next();
                if (!tournament.isPlayerImplied(sP)) {
                    it.remove();
                }
            }
            model.setRowCount(alOrderedScoredPlayers.size());
            DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
            rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
t.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);            
t.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
t.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
t.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
t.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);
for(ScoredPlayer sp: alOrderedScoredPlayers){
            Player p = tournament.getPlayerByKeyString(sp.getKeyString());
            int row = alOrderedScoredPlayers.indexOf(sp);
            model.setValueAt(""+(row+1), row, 0);
            model.setValueAt(p.getKeyString(), row, 1);
            model.setValueAt(p.fullName(), row, 2);
            model.setValueAt(Player.convertIntToKD(p.getRank()), row, 3);
            model.setValueAt(p.getRating(), row, 4);
            model.setValueAt(String.format("%.3f", getGorDiffSum(tournament,p)), row, 5);
            double gorFinal = p.getRating()+getGorDiffSum(tournament,p);
            if (gorFinal<-900)gorFinal=-900;
            model.setValueAt(String.format("%.0f",gorFinal), row, 6);
        }            
        } catch (RemoteException ex) {
            Logger.getLogger(RatingSimulator.class.getName()).log(Level.SEVERE, null, ex);
            return t;
        }

            return t;
    }
}

