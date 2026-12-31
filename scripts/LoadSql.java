import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Rebuilds a file database from the project's SQL scripts. Usage:
 *
 * <pre>
 * java -cp ~/.m2/repository/org/hsqldb/hsqldb/2.7.4/hsqldb-2.7.4.jar scripts/LoadSql.java \
 *     jdbc:hsqldb:file:/tmp/newdb/testdb \
 *     src/main/resources/com/haulmont/testtask/sql-scripts/create-tables.sql \
 *     src/main/resources/com/haulmont/testtask/sql-scripts/insert-doctor-specializations.sql \
 *     src/main/resources/com/haulmont/testtask/sql-scripts/insert-patients.sql \
 *     src/main/resources/com/haulmont/testtask/sql-scripts/insert-doctors.sql \
 *     src/main/resources/com/haulmont/testtask/sql-scripts/insert-medical-prescriptions.sql
 * </pre>
 *
 * <p>Statements are separated by blank lines, which is required because the DDL contains triggers
 * with {@code BEGIN ATOMIC ...; ...; END} bodies. {@code RUNSCRIPT FROM} is deliberately not used:
 * the HSQLDB artifact on Maven Central neither supports it through JDBC nor ships SqlTool/SqlFile.
 */
public final class LoadSql {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("usage: LoadSql <jdbc-url> <script-file>...");
            System.exit(2);
        }
        String prefix = "jdbc:hsqldb:file:";
        if (args[0].startsWith(prefix)) {
            String path = args[0].substring(prefix.length()).split(";", 2)[0];
            Path parent = Path.of(path).toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        }
        Class.forName("org.hsqldb.jdbc.JDBCDriver");
        try (Connection connection = DriverManager.getConnection(args[0], "SA", "")) {
            for (int i = 1; i < args.length; i++) {
                String script = Files.readString(Path.of(args[i]), StandardCharsets.UTF_8);
                int applied = 0;
                for (String block : script.split("\\n\\s*\\n")) {
                    String statement = block.trim();
                    if (statement.isEmpty()) {
                        continue;
                    }
                    try (Statement s = connection.createStatement()) {
                        s.execute(statement);
                        applied++;
                    }
                }
                System.out.println(Path.of(args[i]).getFileName() + ": " + applied + " statements");
            }
            try (Statement s = connection.createStatement()) {
                s.execute("SHUTDOWN");
            }
        }
    }
}
