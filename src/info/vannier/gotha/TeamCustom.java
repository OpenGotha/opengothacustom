/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package info.vannier.gotha;

import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 *
 * @author kamys
 */
public class TeamCustom {

    public static TournamentInterface initTeamPB(TournamentInterface tournament, ArrayList<ScoredPlayer> scoredPlayers, int round) throws RemoteException {
        if (tournament.numberOfTeams() == 0) {
            return tournament;
        }
        TeamTournamentParameterSet ttps = tournament.getTeamTournamentParameterSet();
        TeamTournamentParameterSet displayedTeamTPS = new TeamTournamentParameterSet(ttps);
        TeamPlacementParameterSet displayedTeamPPS = displayedTeamTPS.getTeamPlacementParameterSet();
        //displayedTeamPPS.setPlaCriteria(displayedTeamCriteria);       
        ScoredTeamsSet sts = tournament.getAnUpToDateScoredTeamsSet(displayedTeamPPS, round);
        ArrayList<ScoredTeam> alOrderedScoredTeams = sts.getOrderedScoredTeamsList();

        outerLoop:
        for (Player p : tournament.playersList()) {
            for (int i = 0; i < alOrderedScoredTeams.size(); i++) {
                ScoredTeam st = alOrderedScoredTeams.get(i);
                for (int j = 0; j < 10; j++) {
                    if (st.boardNumber(j, p) > -1) {
                        int tpb = (99 - i) * 100 + (99 - st.boardNumber(j, p));
                        p.setTeamPB(tpb);
                        continue outerLoop;
                    }
                }
            }
            p.setTeamPB(0);
        }

        for (ScoredPlayer sp : scoredPlayers) {
            Player p = tournament.getPlayerByKeyString(sp.getKeyString());
            if (p != null) {
                sp.setTeamPB(p.getTeamPB());
            }
        }
        return tournament;
    }

    public static String getTeamBPExport(int teamBP) {
        int place = 100 - (teamBP / 100);
        String strPlace = place + "";
        while (strPlace.length() < 4) {
            strPlace = " " + strPlace;
        }
        int board = 100 - (teamBP % 100);
        String strBoard = board + "";
        while (strBoard.length() < 3) {
            strBoard = " " + strBoard;
        }
        return strPlace + strBoard;
    }
}
