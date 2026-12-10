# CS166-Final-Project-R-Club-App
Team: Dillon Hoang and Priscilla Sou
> Files required for submitting the Final Project of CS166.

# Steps to Configure and Run App (on CS166 Server):
> Requirements: Installation of Java or JDK on local device
1. `ssh <netid>@cs166.cs.ucr.edu`
2. Start the local database with: `cs166_db_start`
3. Assuming a folder holds all provided .sql, .csv files: `cd cs166_project`
4. `cs166_psql -p $PGPORT <netid>_DB`
5. `\i create-tablesP1.sql`
6. `\i load.sql` then `\q` to exit
7. Open a PowerShell Tab and do: `\ssh -L 5433:localhost:<PGPORT> <netid>@cs166.cs.ucr.edu`
8. Open another PowerShell Tab and `cd rclub` (a folder with ClubApp.java, pg73jdbc3.jar)
9. In the PowerShell Tab in the folder, compile the app with `javac -cp pg73jdbc3.jar ClubApp.java` and `java -cp ".;pg73jdbc3.jar" ClubApp` <- may be different for Mac users.
10. For the indexes, in the database, run `\i load_largeDB.sql` before and after DROP INDEX / CREATE INDEX in create-tablesP1.sql
11. When done, run `cs166_db_stop` to stop database.
