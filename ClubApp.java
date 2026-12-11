import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;


public class ClubApp {
    // Change these settings to match your PostgreSQL database.
    private static final String URL = "jdbc:postgresql://localhost:5433/psou002_DB";
    private static final String USER = "psou002";
    private static final String PASSWORD = "";

    private Connection db;
    private JFrame frame;
    private JTable clubTable;
    private JTable requestsTable;
    private int officerId = -1; // who is signed in currently, -1 as nobody
    private JTable reportTable;
    private JTable studentTable;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClubApp().start());
    }

    private void start() {
        try {
            Class.forName("org.postgresql.Driver");
            db = DriverManager.getConnection(URL, USER, PASSWORD);
            frame = new JFrame("R'Clubs");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 600);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout(8, 8));

            JLabel title = new JLabel("R'Clubs");
            title.setFont(new Font("SansSerif", Font.BOLD, 24));
            title.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));
            frame.add(title, BorderLayout.NORTH);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Clubs", clubTab());
            tabs.addTab("Students", studentsTab());
            tabs.addTab("Tags", tagsTab());
            tabs.addTab("Join Requests", joinRequestsTab());
            tabs.addTab("Queries", queriesTab());
            frame.add(tabs, BorderLayout.CENTER);

            JLabel status = new JLabel("Connected to " + URL);
            status.setBorder(BorderFactory.createEmptyBorder(4, 14, 10, 14));
            frame.add(status, BorderLayout.SOUTH);

            frame.setVisible(true);
            searchClubs("");
        } catch (SQLException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "Could not connect to PostgreSQL:\n" + e.getMessage()
                + "\n\nCheck the connection settings at the top of ClubApp.java.",
                "Connection error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private JPanel clubTab() { // tab for clubs where you can add, edit, and delete clubs
        // you can also add events and expenses related to the clubs
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        clubTable = table();

        JButton details = new JButton("Show club details");

        JPanel top = searchBar("Club name:", search, find);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(details);

        JButton addC = new JButton("Add new club");
        addC.addActionListener(e -> addClub());
        bottom.add(addC);

        JButton editC = new JButton("Edit selected club");
        editC.addActionListener(e -> {
            int row = clubTable.getSelectedRow();
            if (row < 0) { message("Select a club first."); return; }
            int modelRow = clubTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(clubTable.getValueAt(modelRow, 0).toString());
            editClub(id);
        });
        bottom.add(editC);

        JButton deleteC = new JButton("Delete selected club");
        deleteC.addActionListener(e -> {
            int row = clubTable.getSelectedRow();
            if (row < 0) { message("Select a club first."); return; }
            int modelRow = clubTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(clubTable.getValueAt(modelRow, 0).toString());
            String name = clubTable.getValueAt(modelRow, 1).toString();
            deleteClub(id, name);
        });
        bottom.add(deleteC);

        JButton addE = new JButton("Create new event for selected club");
        addE.addActionListener(e -> {
            int row = clubTable.getSelectedRow();
            if (row < 0) { message("Select a club first."); return; }
            int modelRow = clubTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(clubTable.getValueAt(modelRow, 0).toString());
            String name = clubTable.getValueAt(modelRow, 1).toString();
            addEvent(id, name);
        });
        bottom.add(addE);

        JButton addExp = new JButton("Add new expense for selected club");
        addExp.addActionListener(e -> {
            int row = clubTable.getSelectedRow();
            if (row < 0) { message("Select a club first."); return; }
            int modelRow = clubTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(clubTable.getValueAt(modelRow, 0).toString());
            String name = clubTable.getValueAt(modelRow, 1).toString();
            addExpense(id, name);
        });
        bottom.add(addExp);

        find.addActionListener(e -> searchClubs(search.getText().trim()));
        search.addActionListener(e -> searchClubs(search.getText().trim()));
        details.addActionListener(e -> {
            int row = clubTable.getSelectedRow();
            if (row < 0) { message("Select a club first."); return; }
            int modelRow = clubTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(clubTable.getValueAt(modelRow, 0).toString());
            clubDetails(id);
        });



        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(clubTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel studentsTab() { // search students by name and see their clubs
        // we can add, delete, or edit a student. only UCR students can be added (email ending with @ucr.edu)
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        studentTable = table();
        JButton related = new JButton("Show clubs joined by this student");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(related);

        JButton addS = new JButton("Add new student");
        addS.addActionListener(e -> addStudent());
        bottom.add(addS);

        JButton editS = new JButton("Edit selected student");
        editS.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row < 0) { message("Select a student first."); return; }
            row = studentTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(studentTable.getValueAt(row, 0).toString());
            editStudent(id);
        });
        bottom.add(editS);

        JButton deleteS = new JButton("Delete selected student");
        deleteS.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row < 0) { message("Select a student first."); return; }
            row = studentTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(studentTable.getValueAt(row, 0).toString());
            String name = studentTable.getValueAt(row, 1) + " " + studentTable.getValueAt(row, 2);
            deleteStudent(id, name);
        });
        bottom.add(deleteS);

        find.addActionListener(e -> searchStudents(search.getText().trim()));
        search.addActionListener(e -> searchStudents(search.getText().trim()));
        related.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row < 0) { message("Select a student first."); return; }
            row = studentTable.convertRowIndexToModel(row);
            int id = Integer.parseInt(studentTable.getValueAt(row, 0).toString());
            String name = studentTable.getValueAt(row, 1) + " " + studentTable.getValueAt(row, 2);
            studentClubs(id, name);
        });

        p.add(searchBar("Student name:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        searchStudents("");
        return p;
    }

    private JPanel tagsTab() { // search clubs by a tag/look at available tags for query 1
        JPanel p = basePanel();
        JTextField search = new JTextField();
        JButton find = new JButton("Search");
        JTable results = table();
        JButton related = new JButton("Show clubs with this tag");

        Runnable runSearch = () -> query(results,
            "SELECT tag_ID, name FROM Tag WHERE LOWER(name) LIKE LOWER(?) ORDER BY name",
            "%" + search.getText().trim() + "%", "ID", "Tag");
        find.addActionListener(e -> runSearch.run());
        search.addActionListener(e -> runSearch.run());
        related.addActionListener(e -> {
            int row = results.getSelectedRow();
            if (row < 0) { message("Select a tag first."); return; }
            row = results.convertRowIndexToModel(row);
            int id = Integer.parseInt(results.getValueAt(row, 0).toString());
            String name = results.getValueAt(row, 1).toString();
            tagClubs(id, name);
        });
        p.add(searchBar("Tag:", search, find), BorderLayout.NORTH);
        p.add(new JScrollPane(results), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(related);
        p.add(bottom, BorderLayout.SOUTH);
        runSearch.run();
        return p;
    }

    private JPanel joinRequestsTab() { // join requests tab meant for strictly officers of a club
        JPanel p = basePanel();
        JTextField emailField = new JTextField();
        JButton signInButton = new JButton("Sign in");
        requestsTable = table();

        JButton approve = new JButton("Approve selected request");
        JButton reject = new JButton("Reject selected request");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(approve);
        bottom.add(reject);

        signInButton.addActionListener(e -> signIn(emailField.getText().trim()));
        emailField.addActionListener(e -> signIn(emailField.getText().trim()));

        approve.addActionListener(e -> {
            int row = requestsTable.getSelectedRow();
            if (row < 0) { message("Select a request first."); return; }
            row = requestsTable.convertRowIndexToModel(row);
            int sid = Integer.parseInt(requestsTable.getValueAt(row, 0).toString());
            int cid = Integer.parseInt(requestsTable.getValueAt(row, 1).toString());
            approveRequest(sid, cid);
        });

        reject.addActionListener(e -> {
            int row = requestsTable.getSelectedRow();
            if (row < 0) { message("Select a request first."); return; }
            row = requestsTable.convertRowIndexToModel(row);
            int sid = Integer.parseInt(requestsTable.getValueAt(row, 0).toString());
            int cid = Integer.parseInt(requestsTable.getValueAt(row, 1).toString());
            rejectRequest(sid, cid, requestsTable.getValueAt(row, 2).toString());
        });

        p.add(searchBar("Your UCR email:", emailField, signInButton), BorderLayout.NORTH);
        p.add(new JScrollPane(requestsTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel queriesTab() { // the queries tab is just for easier viewing for the demo, if we used the app normally it would be in other tabs.
        JPanel p = basePanel();
        JComboBox<String> picker = new JComboBox<>(new String [] {
            "1. Find clubs that match a category and tags",
            "2. Upcoming events for selected club",
            "3. Show members of a club and their roles",
            "4. Spending and remaining total budget per club",
            "5. Members with no attendance in a time range",
            "6. Past events with the highest attendance"
        });
        JButton run = new JButton("Run");
        reportTable = table();

        run.addActionListener(e -> {
            switch (picker.getSelectedIndex()) {
                case 0: query1(); break; // query 1: find clubs that match selected category and tags - input based
                case 1: query2(); break; // query 2: find all upcoming events hosted by a specific club - input based choose club
                case 2: query3(); break; // query 3 display all members of a club and their roles, this is honestly already in club details..
                case 3: query4(); break; // query 4: calculated total spending of every club and its remaining budget - display every club based on current expenses
                case 4: query5(); break; // query 5: find members who haven't attended any events during a specific time period / i forgot abt the quarter system.
                case 5: query6(); break; // query 6: fidn which events have the highest attendance / rank based on event and attendance
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.add(new JLabel ("Query"), BorderLayout.WEST);
        top.add(picker, BorderLayout.CENTER);
        top.add(run, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel basePanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return p;
    }

    private JPanel searchBar(String label, JTextField field, JButton button) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.add(new JLabel(label), BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        p.add(button, BorderLayout.EAST);
        return p;
    }

    private JTable table() {
        JTable t = new JTable();
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        return t;
    }

    private void setRows(JTable table, String[] columns, java.util.List<Object[]> rows) {
        table.setModel(new DefaultTableModel(rows.toArray(new Object[0][]), columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        table.setFillsViewportHeight(true);
    }

    private void searchClubs(String term) {
        query(clubTable,
            "SELECT c.club_ID, c.name, cat.name FROM Club c, Category cat WHERE c.category_id = cat.category_ID AND LOWER(c.name) LIKE LOWER(?) ORDER BY c.name",
            "%" + term + "%", "ID", "Club", "Category");
    }

    private void searchStudents(String term) {
        query(studentTable,
            "SELECT student_ID, first_name, last_name, email FROM Student WHERE LOWER(first_name || ' ' || last_name) LIKE LOWER(?) ORDER BY last_name, first_name",
            "%" + term + "%", "ID", "First name", "Last name", "Email");
    }

    private void query(JTable table, String sql, Object parameter, String... columns) {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setObject(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                while (rs.next()) { // loop through the rows until we r at the end
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) row[i] = rs.getObject(i + 1);
                    rows.add(row);
                }
                setRows(table, columns, rows);
            }
        } 
        catch (SQLException e) { sqlError(e); }
    }

    private boolean update(String sql, Object... params) { // helper function for insert/update/delete queries
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                if (params[i] == null) ps.setNull(i + 1, Types.NULL); // checks for null values and sets them to SQL NULL
                else ps.setObject(i + 1, params[i]); // otherwise, it fills in the parameter with the provided input
            }
            ps.executeUpdate();
            return true; // if the update is successful, it returns true
        } 
        catch (SQLException e) { // if input is invalid, it will catch the exception and display an error message and return false 
        // (bc it failed to update the database)
            sqlError(e);
            return false; 
        }
    }
    private void clubDetails(int clubId) { // displays the details of a club (name, budget, members, events, category, tags)
        String sql = "SELECT name, budget FROM Club WHERE club_ID=?";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { message("Club not found."); return; }
                StringBuilder s = new StringBuilder(rs.getString("name") + ", Budget: $" + rs.getString("budget") + "\n\n");
                s.append("CATEGORY\n").append(listForClub( // rewritten to category
                    "SELECT cat.name FROM Club c, Category cat " +
                    "WHERE cat.category_ID = c.category_id AND c.club_ID=?", clubId));
                s.append("\nTAGS\n").append(listForClub( // rewritten to tags
                    "SELECT t.name FROM ClubTag ct, Tag t WHERE t.tag_ID = ct.tag_ID " +
                    "AND ct.club_ID=? ORDER BY t.name", clubId));
                s.append("\nEVENTS\n").append(listForClub( // rewritten to event
                    "SELECT e.name || ' - ' || e.start_time || ' @ ' || v.building " +
                    "FROM Event e, Venue v WHERE v.venue_ID = e.venue_ID " +
                    "AND e.club_ID=? ORDER BY e.start_time", clubId));
                s.append("\nMEMBERS\n").append(listForClub( // rewritten to members
                    "SELECT s.first_name || ' ' || s.last_name || ' (' || m.role || ')'" +
                    "FROM Membership m, Student s WHERE s.student_ID = m.student_ID AND m.club_ID=? " +
                    "ORDER BY m.role DESC, s.last_name", clubId));
                JTextArea area = new JTextArea(s.toString(), 22, 60);
                area.setEditable(false);
                area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
                JOptionPane.showMessageDialog(frame, new JScrollPane(area),
                    "Club details", JOptionPane.INFORMATION_MESSAGE);
            }
        } 
        catch (SQLException e) { sqlError(e); }
    }

    private String listForClub(String sql, int clubId) throws SQLException {
        StringBuilder result = new StringBuilder();
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.append("  • ").append(rs.getString(1)).append("\n");
            }
        }
        return result.length() == 0 ? "  (No records found)\n" : result.toString();
    }

    private void tagClubs(int tagId, String name) {
        showRelated("Clubs tagged with '" + name + "'",
            "SELECT c.name, cat.name FROM Club c, ClubTag ct, Category cat WHERE c.club_ID = ct.club_ID " +
            "AND cat.category_ID = c.category_id AND ct.tag_ID = ? ORDER BY c.name",
            tagId, "Club", "Category");
    }

    private void studentClubs(int studentId, String name) {
        showRelated("Clubs joined by " + name,
            "SELECT c.name, cat.name, m.role FROM Club c, Membership m, Category cat WHERE c.club_ID = m.club_ID " +
            "AND cat.category_ID = c.category_id AND m.student_ID = ? ORDER BY c.name",
            studentId, "Club", "Category", "Role");
    }

    private void addClub() { // function to add clubs to the clubtab
        JTextField name = new JTextField();
        JTextField budget = new JTextField();
        JTextField description = new JTextField();
        JComboBox<String> category = new JComboBox<>(loadNames("SELECT name FROM Category ORDER BY name"));

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Name:"));
        panel.add(name);
        panel.add(new JLabel("Budget:"));
        panel.add(budget);
        panel.add(new JLabel("Category:"));
        panel.add(category);
        panel.add(new JLabel("Description:"));
        panel.add(description);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Add new club", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return; // if user clicks cancel

        // validate user inputs
        String clubName = name.getText().trim();
        if (clubName.isEmpty()) { message("A name for the club is required."); return; }
        java.math.BigDecimal clubBudget;
        try { clubBudget = new java.math.BigDecimal(budget.getText().trim()); }
        catch (NumberFormatException e) { message("Budget must be a valid number. (ex: 1500.00)"); return; }
        String clubDescription = description.getText().trim();

        if (update("INSERT INTO Club (name, budget, description, category_ID) " +
                "VALUES (?, ?, ?, (SELECT category_ID FROM Category WHERE name=?))",
                clubName, clubBudget, clubDescription.isEmpty() ? null : clubDescription, 
                category.getSelectedItem().toString())) {
            message("Club \"" + clubName + "\" has been added successfully.");
            searchClubs(""); // refresh the club list
        }
    }

    private void editClub(int id) {
        String sql = "SELECT c.name, c.budget, c.description, cat.name AS category FROM Club c " +
                     ", Category cat WHERE c.category_id = cat.category_ID AND c.club_ID=?";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { message("Club not found."); return; }
                JTextField name = new JTextField(rs.getString("name"), 25);
                JTextField budget = new JTextField(rs.getString("budget"), 25);
                JTextField description = new JTextField(rs.getString("description"), 25);
                JComboBox<String> category = new JComboBox<>(loadNames("SELECT name FROM Category ORDER BY name"));
                category.setSelectedItem(rs.getString("category"));
                JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));

                panel.add(new JLabel("Name:"));
                panel.add(name);
                panel.add(new JLabel("Budget:"));
                panel.add(budget);
                panel.add(new JLabel("Category:"));
                panel.add(category);
                panel.add(new JLabel("Description:"));
                panel.add(description);

                int ok = JOptionPane.showConfirmDialog(frame, panel, "Edit club", JOptionPane.OK_CANCEL_OPTION);
                if (ok != JOptionPane.OK_OPTION) return;

                String clubName = name.getText().trim();
                if (clubName.isEmpty()) { message("A name for the club is required."); return; }
                java.math.BigDecimal clubBudget;
                try { clubBudget = new java.math.BigDecimal(budget.getText().trim()); }
                catch (NumberFormatException e) { message("Budget must be a valid number. (ex: 1500.00)"); return; }
                String clubDescription = description.getText().trim();

                if (update("UPDATE Club SET name=?, budget=?, description=?, " +
                           "category_ID =(SELECT category_ID FROM Category WHERE name=?) WHERE club_ID=?",
                            clubName, clubBudget, clubDescription.isEmpty() ? null : clubDescription, category.getSelectedItem().toString(), id)) {
                    message("Club \"" + clubName + "\" has been updated successfully.");
                    searchClubs(""); // refresh the club list
                }
            } 
        } catch (SQLException e) { sqlError(e); }
    }

    private void deleteClub(int id, String name) {
        int confirm = JOptionPane.showConfirmDialog(frame,
            "Are you sure you want to delete the club \"" + name + "\"?\nThis action cannot be undone.",
            "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (update("DELETE FROM Club WHERE club_ID=?", id)) {
            message("Club \"" + name + "\" has been deleted.");
            searchClubs(""); // refresh the club list
        }
    }

    private void addStudent() { // similar to addclub, we can add students to studenttab
        JTextField first_name = new JTextField();
        JTextField last_name = new JTextField();
        JTextField email = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("First Name:"));
        panel.add(first_name);
        panel.add(new JLabel("Last Name:"));
        panel.add(last_name);
        panel.add(new JLabel("Email:"));
        panel.add(email);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Add new student", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return; // if user clicks cancel

        // validate user inputs
        String firstName = first_name.getText().trim();
        if (firstName.isEmpty()) { message("First name is required."); return; }
        String lastName = last_name.getText().trim();
        if (lastName.isEmpty()) { message("Last name is required."); return; }
        String emailAddr = email.getText().trim();
        if (emailAddr.isEmpty()) { message("Email is required."); return; }

        if (update("INSERT INTO Student (first_name, last_name, email) " +
                "VALUES (?, ?, ?)",
                firstName, lastName, emailAddr)) {
            message("Student \"" + firstName + " " + lastName + "\" has been added successfully.");
            searchStudents(""); // refresh the student list
        }
    }

    private void editStudent(int id) {
        String sql = "SELECT first_name, last_name, email FROM Student WHERE student_ID=?";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { message("Student not found."); return; }
                JTextField first_name = new JTextField(rs.getString("first_name"), 25);
                JTextField last_name = new JTextField(rs.getString("last_name"), 25);
                JTextField email = new JTextField(rs.getString("email"), 25);
                JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));

                panel.add(new JLabel("First Name:"));
                panel.add(first_name);
                panel.add(new JLabel("Last Name:"));
                panel.add(last_name);
                panel.add(new JLabel("Email:"));
                panel.add(email);

                int ok = JOptionPane.showConfirmDialog(frame, panel, "Edit student", JOptionPane.OK_CANCEL_OPTION);
                if (ok != JOptionPane.OK_OPTION) return;

                String firstName = first_name.getText().trim();
                if (firstName.isEmpty()) { message("First name is required."); return; }
                String lastName = last_name.getText().trim();
                if (lastName.isEmpty()) { message("Last name is required."); return; }
                String emailAddr = email.getText().trim();
                if (emailAddr.isEmpty()) { message("Email is required."); return; }

                if (update("UPDATE Student SET first_name=?, last_name=?, email=? WHERE student_ID=?",
                            firstName, lastName, emailAddr, id)) {
                    message("Student \"" + firstName + " " + lastName + "\" has been updated successfully.");
                    searchStudents(""); // refresh the student list
                }
            } 
        } catch (SQLException e) { sqlError(e); }
    }

    private void deleteStudent(int id, String name) { // deletion of a student, students cant be deleted if being used somewhere
        // for instance, a student cant be deleted if they submitted an expense for a club
        int confirm = JOptionPane.showConfirmDialog(frame,
            "Are you sure you want to delete the student \"" + name + "\"?\nThis action cannot be undone.",
            "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (update("DELETE FROM Student WHERE student_ID=?", id)) {
            message("Student \"" + name + "\" has been deleted.");
            searchStudents(""); // refresh the student list
        }
    }
    
    private void addEvent(int clubId, String clubName) {
        JTextField event = new JTextField();
        JTextField start_time = new JTextField();
        JTextField end_time = new JTextField();
        JComboBox<String> venue = new JComboBox<>(loadNames("SELECT building || ' ' || room_number FROM Venue ORDER BY building, room_number"));

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Name:")); panel.add(event);
        panel.add(new JLabel("Start Time:")); panel.add(start_time);
        panel.add(new JLabel("End Time:")); panel.add(end_time);
        panel.add(new JLabel("Venue:")); panel.add(venue);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Add new event for " + clubName, JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        // validate user inputs
        String eventName = event.getText().trim();
        if (eventName.isEmpty()) { message("A name for the event is required."); return; }
        java.sql.Timestamp eventStartTime;
        try { eventStartTime = java.sql.Timestamp.valueOf(start_time.getText().trim() + ":00"); }
        catch (IllegalArgumentException e) { message("Start time must be a valid timestamp. (ex: 2026-10-15 14:30)"); return; }
        java.sql.Timestamp eventEndTime;
        try { eventEndTime = java.sql.Timestamp.valueOf(end_time.getText().trim() + ":00"); }
        catch (IllegalArgumentException e) { message("End time must be a valid timestamp. (ex: 2026-10-15 16:30)"); return; }

        // check overlapping events for the same venue
        String venueName = venue.getSelectedItem().toString();
        String overlapSql = "SELECT 1 FROM Event WHERE venue_ID = (SELECT venue_ID FROM Venue WHERE building || ' ' || room_number = ?) " +
               "AND start_time < ? AND end_time > ?"; // the subquery turns the building and room number into a venue_ID as comparison
        try (PreparedStatement ps = db.prepareStatement(overlapSql)) {
            ps.setString(1, venueName);
            ps.setTimestamp(2, eventEndTime);
            ps.setTimestamp(3, eventStartTime);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    message("The selected venue is already booked for another event during this time.");
                    return;
                }
            }
        } catch (SQLException e) { sqlError(e); return; }

        if (update("INSERT INTO Event (name, start_time, end_time, venue_ID, club_ID) " +
                "VALUES (?, ?, ?, (SELECT venue_ID FROM Venue WHERE building || ' ' || room_number = ?), ?)",
                eventName, eventStartTime, eventEndTime, venueName, clubId)) {
            message("Event \"" + eventName + "\" has been added successfully.");
        }
    } // delete and edit functions for events were left out, but events can still be added for specific clubs

    private void addExpense(int clubId, String clubName) {
        JTextField amount = new JTextField();
        JTextField description = new JTextField();
        JComboBox<String> submitted_by = new JComboBox<>(loadNames("SELECT s.student_ID || ' - ' || s.first_name || ' ' || s.last_name FROM Student s, Membership m " +
                "WHERE s.student_ID = m.student_ID AND m.role = 'officer' AND m.club_ID = " + clubId));
        JComboBox<String> eventId = new JComboBox<>(loadNames("SELECT event_ID || ' - ' || name FROM Event WHERE club_ID = " + clubId + " ORDER BY start_time"));
        eventId.insertItemAt("(none)", 0); // allow for no event to be selected
        eventId.setSelectedIndex(0); // default to no event selected

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Amount:"));
        panel.add(amount);
        panel.add(new JLabel("Description:"));
        panel.add(description);
        panel.add(new JLabel("Officer:"));
        panel.add(submitted_by);
        panel.add(new JLabel("Event:"));
        panel.add(eventId);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Add new expense for " + clubName, JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        // validate user inputs, related event and description isnt required, but the expense's amount and date are
        java.math.BigDecimal expenseAmount;
        try { expenseAmount = new java.math.BigDecimal(amount.getText().trim()); }
        catch (NumberFormatException e) { message("Amount must be a valid number. (ex: 150.00)"); return; }
        if (submitted_by.getSelectedItem() == null) { message("This club does not have an officer to submit an expense."); return; }

        int submitted_by_id = Integer.parseInt(submitted_by.getSelectedItem().toString().split(" - ")[0]);
        String selectedEvent = eventId.getSelectedItem().toString();
        Integer eventID = selectedEvent.equals("(none)") ? null : Integer.parseInt(selectedEvent.split(" - ")[0]);
        String clubDescription = description.getText().trim();
        // if spent + budget, show a warning message that the budget is exceeded, but still allow the expense to be added anyways. (they can go into debt if they want)
        try (PreparedStatement ps = db.prepareStatement(
                "SELECT c.budget - COALESCE(SUM(e.amount), 0) AS remaining_budget " +
                "FROM Club c LEFT JOIN Expense e ON c.club_ID = e.club_ID WHERE c.club_ID = ? GROUP BY c.budget")) {
            ps.setInt(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.math.BigDecimal remainingBudget = rs.getBigDecimal("remaining_budget");
                    if (remainingBudget.compareTo(expenseAmount) < 0) {
                        String msg = remainingBudget.signum() < 0 ? "This club is already over its budget by $" + remainingBudget.negate() + "."
                                : "This expense exceeds the remaining budget of $" + remainingBudget + ".";
                        int confirm = JOptionPane.showConfirmDialog(frame, msg + "\nDo you want to proceed?", "Budget exceeded", JOptionPane.YES_NO_OPTION);
                        if (confirm != JOptionPane.YES_OPTION) return;
                    }
                }
            }
        } catch (SQLException e) { sqlError(e); return; }

        if (update("INSERT INTO Expense (amount, description, submitted_by, club_ID, event_ID) " +
                "VALUES (?, ?, ?, ?, ?)",
                expenseAmount, clubDescription.isEmpty() ? null : clubDescription, submitted_by_id, clubId, eventID)) {
            message("Expense has been added successfully.");
        }
    }

    private void signIn(String email) { // function for requeststab bc only officesr should be allowed to accept join requests for clubs
        // similar to "acting as student" feature i guess
        // if an officer is found, we call loadRequests() to load the join requests for that officer's club(s)
        // if no officer is found we sent officerId to -1 and display a message that no officer was found with that email etc.
        officerId = -1;
        setRows(requestsTable, new String[]{}, new java.util.ArrayList<>()); // clear the requests table

        if (email.isEmpty()) { message("Please enter your UCR email."); return; }
        try {
            int studentId;
            try (PreparedStatement ps = db.prepareStatement("SELECT student_ID FROM Student WHERE email=?")) { // look for their email
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) { // if not found, theyre probably not a student/officer
                    if (!rs.next()) { message("No officer found with that email."); return; }
                    studentId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = db.prepareStatement(
                    "SELECT m.role, m.club_ID FROM Membership m WHERE m.student_ID=? AND m.role='officer'")) { // check if the ucr email is an officer in any club
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { message("Only officers can approve join requests."); return; }
                }
            }
            officerId = studentId; // store the officer's student ID for later use
            loadRequests(); // load the join requests for the officer's club(s)
        } catch (SQLException e) { sqlError(e); }
    }

    private void loadRequests() { // loads the join requests for the officer's club(s) into the requestsTable
         if (officerId == -1) return; // no officer is signed in, do nothing
        query(requestsTable,
            "SELECT jr.student_ID, jr.club_ID, s.first_name || ' ' || s.last_name, s.email, c.name " +
            "FROM JoinRequest jr, Student s, Club c WHERE s.student_ID = jr.student_ID " +
            "AND c.club_ID = jr.club_ID AND jr.club_ID IN (SELECT club_ID FROM Membership WHERE student_ID = ? AND role = 'officer') " +
            "ORDER BY c.name, s.last_name", officerId, "Student ID", "Club ID", "Student", "Email", "Club");
    }

    private void approveRequest(int studentId, int clubId) { // approves a join request and adds the student to the club's membership
        try {
            db.setAutoCommit(false); // start the transaction
            // we need the transaction to fulfill data integrity part of the project. 
            try (PreparedStatement insertS = db.prepareStatement(
                     "INSERT INTO Membership (student_ID, club_ID, role) VALUES (?, ?, 'member')"); // when a request is accepted
                 PreparedStatement deleteS = db.prepareStatement(
                     "DELETE FROM JoinRequest WHERE student_ID = ? AND club_ID = ?")) {
                insertS.setInt(1, studentId); insertS.setInt(2, clubId); insertS.executeUpdate();
                deleteS.setInt(1, studentId); deleteS.setInt(2, clubId); deleteS.executeUpdate(); // gets deleted afterwards
            }
            db.commit(); // BOTH insert and delete worked, so we can commit
            message("Student has been approved and added to the club.");
        } catch (SQLException e) {
            try { db.rollback(); } catch (SQLException ignored) {} // something failed -> undo both
            sqlError(e);
        } finally {
            try { db.setAutoCommit(true); } catch (SQLException ignored) {} // back to normal
        }
        loadRequests(); // refresh the requests table
    }

    private void rejectRequest(int studentId, int clubId, String studentName) { // rejects a join request and deletes their request from the db
        int confirm = JOptionPane.showConfirmDialog(frame,
            "Reject " + studentName + "'s request to join this club?", "Confirm rejection", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (update("DELETE FROM JoinRequest WHERE student_ID=? AND club_ID=?", studentId, clubId)) {
            message(studentName + "'s request has been rejected.");
            loadRequests(); // refresh the requests table
        }
    }

    private String[] loadNames(String sql) { // function to load categories and name into a dropdown so we dont have to use category_IDs directly
        java.util.List<String> names = new java.util.ArrayList<>();
        try (PreparedStatement ps = db.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) names.add(rs.getString(1));
        } catch (SQLException e) { sqlError(e); }
        return names.toArray(new String[0]);
    }

    private void runReport(String sql, String[] columns, Object... params) { // helper function for queries tab, similar to query func.
        // but can take in any number of parameters. allows for more flexibility 
        try (PreparedStatement ps = db.prepareStatement(sql)) {
          for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
          try (ResultSet rs = ps.executeQuery()) {
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            while (rs.next()) {
                Object[] row = new Object[columns.length];
                for (int i = 0; i < columns.length; i++) row[i] = rs.getObject(i+1);
                rows.add(row);
            }
            setRows(reportTable, columns, rows);
          }
        } catch (SQLException e) { sqlError(e); }
    }

    private void query1() { // query 1: find clubs based on user selected category and tags
        JComboBox<String> category = new JComboBox<>(loadNames("SELECT name FROM Category ORDER BY name"));
        category.insertItemAt("(any)", 0);
        category.setSelectedIndex(0);

        String[] tagNames = loadNames("SELECT name FROM Tag ORDER BY name");
        JComboBox<String> tag1 = new JComboBox<>(tagNames);
        JComboBox<String> tag2 = new JComboBox<>(tagNames);
        JComboBox<String> tag3 = new JComboBox<>(tagNames);
        for (JComboBox<String> t : java.util.Arrays.asList(tag1, tag2, tag3)) {
            t.insertItemAt("(none)", 0);
            t.setSelectedIndex(0);
        }
        JComboBox<String> matchChoice = new JComboBox<>(new String[] {"Match All", "Match Any"}); // match all option is new but match any is similar to the one in tagsTab

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Category:")); panel.add(category);
        panel.add(new JLabel("Tag 1:")); panel.add(tag1);
        panel.add(new JLabel("Tag 2:")); panel.add(tag2);
        panel.add(new JLabel("Tag 3:")); panel.add(tag3);
        panel.add(new JLabel("Type of Match:")); panel.add(matchChoice);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Find clubs by tags", JOptionPane.OK_CANCEL_OPTION); // prompt
        if (ok != JOptionPane.OK_OPTION) return; // user cancels

        String selectedCat = category.getSelectedItem().toString();
        String t1 = tag1.getSelectedItem().toString();
        String t2 = tag2.getSelectedItem().toString();
        String t3 = tag3.getSelectedItem().toString();

        // check the tags, check if user doesnt choose any tags, we can display all clubs obeying their category choice
        // we use a hashset instead of an arraylist because hashsets removes duplicate tags while arraylist doesnt
        // we also need to check for if user picks the same tag more than once
        // NOTE: user must select a minimum of one thing be it a category or a tag
        java.util.Set<String> pickedTags = new java.util.HashSet<>(java.util.Arrays.asList(t1, t2, t3));
        pickedTags.remove("(none)");
        if (pickedTags.isEmpty()) { 
            runReport("SELECT c.name, cat.name, 0 FROM Club c, Category cat WHERE cat.category_ID = c.category_ID " +
            "AND (? = '(any)' OR cat.name = ?) ORDER BY c.name", new String[] {"Club", "Category", "Tags Matched"}, selectedCat, selectedCat);
            return;
        }
        // when user wants to match all three tags
        int matchAll = (matchChoice.getSelectedIndex() == 0) ? pickedTags.size() : 1;

        runReport("SELECT c.name, cat.name, COUNT(*) AS matched FROM Club c, Category cat, ClubTag ct, Tag t WHERE cat.category_ID = c.category_ID " + 
                  "AND ct.club_ID = c.club_ID AND t.tag_ID = ct.tag_ID AND t.name IN (?, ?, ?) AND (? = '(any)' OR cat.name = ?) " +
                  "GROUP BY c.club_ID, c.name, cat.name HAVING COUNT(DISTINCT t.tag_ID) >= ? " +
                  "ORDER BY matched DESC, c.name", new String[] {"Club", "Category", "Tags matched"}, t1, t2, t3, selectedCat, selectedCat, matchAll);
    // planned dropdowns for category and 2-3 tags, input is optional for multiple tags and a category
    }
    private void query2() { // query 2: upcoming events for a club
        JComboBox<String> club = new JComboBox<>(loadNames("SELECT name FROM Club ORDER BY name"));
        int ok = JOptionPane.showConfirmDialog(frame, club, "Choose a club", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        runReport("SELECT e.name, e.start_time, e.end_time, v.building || ' ' || v.room_number FROM Event e, Venue v WHERE v.venue_ID = e.venue_ID " + 
                  "AND e.club_ID = (SELECT club_ID FROM Club WHERE name =?) AND e.start_time > CURRENT_TIMESTAMP " + // we compare it to current time as these events havent started yet
                  "ORDER BY e.start_time", new String[] {"Event", "Start Time", "End Time", "Venue"}, club.getSelectedItem().toString()); // runreport takes a sql, columns, and value..
    }
    private void query3() { // query 3: display all members and roles of selected club
        JComboBox<String> club = new JComboBox<>(loadNames("SELECT name FROM Club ORDER BY name"));
        int ok = JOptionPane.showConfirmDialog(frame, club, "Choose a club", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        runReport("SELECT s.first_name || ' ' || s.last_name, s.email, m.role" + // sql is similar to one in clubDetails
                  " FROM Membership m, Student s WHERE s.student_ID = m.student_ID AND m.club_ID= (SELECT club_ID FROM Club WHERE name = ?) " +
                  " ORDER BY m.role DESC, s.last_name", new String[] {"Student", "Email", "Role"}, club.getSelectedItem().toString()); // input sql, columns, and value
    }
    private void query4() { // query 4: spending and budget total of every club
        runReport("SELECT c.name, c.budget, COALESCE(SUM(e.amount), 0), c.budget - COALESCE(SUM(e.amount), 0) AS remaining " + 
                  "FROM Club c LEFT JOIN Expense e ON e.club_ID = c.club_ID GROUP BY c.club_ID, c.name, c.budget ORDER BY remaining",
                  new String[] {"Club", "Budget", "Spent", "Remaining"});
        // for each club, we join its expenses and group by the club. we sum their amounts (assuming no expenses are zero) and subtract from the budget.
    }
    private void query5() { // query 5: find members who havent attended an event in a chosen time range
        JTextField start = new JTextField("2026-09-10", 12); // 12 characters required
        JTextField end = new JTextField("2026-10-25", 12);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Start date (YYYY-MM-DD:)"));
        p.add(start);
        p.add(new JLabel("End date (YYYY-MM-DD:)"));
        p.add(end);

        int ok = JOptionPane.showConfirmDialog(frame, p, "Choose a date range", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        java.sql.Date startDate, endDate;

        try { // verify user inputs
            startDate = java.sql.Date.valueOf(start.getText().trim());
            endDate = java.sql.Date.valueOf(end.getText().trim());
        } catch (IllegalArgumentException e) { message("Dates must be a valid timestamp. (ex: 2026-10-15)"); return; }
        if (endDate.before(startDate)) { message ("End date must be after start date."); return; }

        runReport("SELECT s.first_name || ' ' || s.last_name, s.email, c.name, m.role FROM Membership m " + 
                  ", Student s, Club c WHERE s.student_ID = m.student_ID AND c.club_ID = m.club_ID " + 
                  "AND m.student_ID NOT IN (SELECT a.student_ID FROM Attendance a, Event e WHERE e.event_ID = a.event_ID " + 
                  "AND CAST(e.start_time AS DATE) BETWEEN ? AND ?) ORDER BY c.name, s.last_name", new String[] {"Student", "Email", "Club", "Role"}, startDate, endDate);
    } // we use subqueries and joins here in order to get from student membership club event to attendance

    private void query6() { // query 6: find events with the highest attendance, rank by highest attendance ORDER BY COUNT(*) DESC, name for ties
        runReport("SELECT e.name, c.name, COUNT(*) AS attendance FROM Attendance a, Event e, Club c WHERE e.event_ID = a.event_ID " + 
                  "AND c.club_ID = e.club_ID GROUP BY e.event_ID, e.name, c.name ORDER BY attendance DESC, e.name LIMIT 5 ",
                new String[] {"Event", "Club", "Attendance"});
        // for every event, we have to connect from attendance to event to club for their name. we use ORDER BY DESC to rank largest to smallest
    }

    private void showRelated(String title, String sql, int id, String... columns) {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) row[i] = rs.getObject(i + 1);
                    rows.add(row);
                }
                JTable t = table();
                setRows(t, columns, rows);
                JScrollPane scroll = new JScrollPane(t);
                scroll.setPreferredSize(new Dimension(650, 350));
                JOptionPane.showMessageDialog(frame, scroll, title, JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) { sqlError(e); }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(frame, text);
    }

    private void sqlError(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        String error;
        // we have to account for multiple errors that may occur when inserting/updating a record
        // duplicate key, foreign key violation where its still being used
        // foreign key violation where referenced thing doesnt exist
        // check constraint where budget is < 0
        // input is empty when it shouldnt be
        if (msg.contains("duplicate key")) error = "That record already exists. (A name or email must be unique.)";
        else if (msg.contains("foreign key") && msg.contains("update or delete")) {
            error = "That record is still being used by another record and cannot be deleted.";
        } else if (msg.contains("foreign key") && msg.contains("insert or update")) {
            error = "The referenced record does not exist. (Check the category or tag.)";
        } else if (msg.contains("check constraint")) {
            error = "Invalid value. (e.g., Budget should be more than 0, Emails should end in @ucr.edu, and events should end after they start.)";
        } else if (msg.contains("not-null")) {
            error = "A required field is missing.";
        } else {
            error = msg;
        }
        JOptionPane.showMessageDialog(frame, error, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
