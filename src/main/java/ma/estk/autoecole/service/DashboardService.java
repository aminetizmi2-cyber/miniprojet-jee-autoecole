package ma.estk.autoecole.service;

import java.sql.SQLException;

import ma.estk.autoecole.modele.StatistiquesDashboard;

public interface DashboardService {
    StatistiquesDashboard obtenirStatistiques() throws SQLException;
}
