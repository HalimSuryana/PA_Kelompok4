
package dao;

import java.sql.SQLException;
import model.DashboardStatistik;

public interface DashboardDAO {

    DashboardStatistik ambilStatistik()
            throws SQLException;
}
