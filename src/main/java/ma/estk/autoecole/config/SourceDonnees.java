package ma.estk.autoecole.config;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class SourceDonnees {
    private SourceDonnees() {
    }

    public static DataSource obtenir() throws NamingException {
        Context contexte = new InitialContext();
        try {
            return (DataSource) contexte.lookup("java:comp/env/jdbc/AutoEcoleDB");
        } finally {
            contexte.close();
        }
    }
}