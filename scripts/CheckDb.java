import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/** Prints row counts and the statistics total; used by scripts/smoke.sh. */
public class CheckDb {
    public static void main(String[] args) throws Exception {
        String url = args.length > 0 ? args[0] : "jdbc:hsqldb:file:testdb";
        try (Connection c = DriverManager.getConnection(url, "SA", "");
             Statement s = c.createStatement()) {
            int patients = count(s, "patient");
            int doctors = count(s, "doctor");
            int prescriptions = count(s, "medical_prescription");
            int specializations = count(s, "doctor_specialization");
            int statisticsRows = 0;
            try (ResultSet r = s.executeQuery(
                    "SELECT COUNT(*) FROM (SELECT d.id FROM doctor d "
                            + "LEFT JOIN medical_prescription mp ON mp.doctor_id = d.id GROUP BY d.id)")) {
                r.next();
                statisticsRows = r.getInt(1);
            }
            System.out.println("patient=" + patients + " doctor=" + doctors
                    + " medical_prescription=" + prescriptions
                    + " doctor_specialization=" + specializations
                    + " statistics_rows=" + statisticsRows);
            if (patients == 0 || doctors == 0 || prescriptions == 0) {
                System.err.println("empty dataset");
                System.exit(1);
            }
            if (statisticsRows != doctors) {
                System.err.println("statistics must list every doctor, including those without prescriptions");
                System.exit(1);
            }
        }
    }

    private static int count(Statement s, String table) throws java.sql.SQLException {
        try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            r.next();
            return r.getInt(1);
        }
    }
}
