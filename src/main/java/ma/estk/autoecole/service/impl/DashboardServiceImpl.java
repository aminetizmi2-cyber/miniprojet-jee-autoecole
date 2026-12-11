package ma.estk.autoecole.service.impl;

import java.sql.SQLException;

import ma.estk.autoecole.dao.jdbc.JdbcDashboardDao;
import ma.estk.autoecole.modele.StatistiquesDashboard;
import ma.estk.autoecole.service.DashboardService;

public final class DashboardServiceImpl implements DashboardService {
    private final JdbcDashboardDao dao;

    public DashboardServiceImpl(JdbcDashboardDao dao) {
        this.dao = dao;
    }

    @Override
    public StatistiquesDashboard obtenirStatistiques() throws SQLException {
        return dao.charger();
    }
}
