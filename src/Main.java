import java.sql.*;
import java.util.Scanner;

class Main {
    static Connection con;
    static Statement st;
    static Scanner scan = new Scanner(System.in);

    public static void main(String[] args) throws Exception{
        DriverManager.registerDriver (new oracle.jdbc.driver.OracleDriver());
       con=DriverManager.getConnection("jdbc:oracle:thin:@//174.50.132.143:1521/FREEPDB1", "csus", "spring");
       st=con.createStatement();

       try {
           st.executeQuery("drop table test");
       } catch (SQLException e){
           System.out.println( " the error is " + e) ;
       }

       //my code
        boolean running = true;
        while(running) {
            //Prompt user for options
            System.out.println("Pick an option (Insert, Delete, Update, View, Quit)");
            String choice = scan.nextLine();

            switch (choice.toLowerCase()) {
                case "insert":
                    System.out.println("Which table would you like to insert into (paw_type, paw_friend)");
                    String input = scan.nextLine();
                    if (input.equalsIgnoreCase("paw_type")) {
                        insertPawType();
                    } else if (input.equalsIgnoreCase("paw_friend")) {
                        insertPawFriend();
                    } else {
                        System.out.println("Invalid input. Please type either paw_type or paw_friend");
                        continue;
                    }
                    break;

                case "delete":
                    //call delete function
                    deletePawFriend();
                    break;

                case "update":
                    //call update function
                    updatePawType();
                    break;

                case "view":
                    //call view function
                    viewPaw();
                    break;

                case "quit":
                    //call quit function
                    running = false;
                    break;

                default:
                    System.out.println("Unrecognized command, please try again from given command list");
            }
        }
    }

    public static void insertPawType() throws SQLException  {
        //Ask for name
        System.out.println("Enter a value for type_name: ");
        String type_name = scan.nextLine();
        st.executeQuery("INSERT INTO paw_type VALUES(paw_type_seq.NEXTVAL, '" + type_name + "')");
        System.out.println("Paw type inserted.");
    }

    public static void insertPawFriend () throws SQLException {
        //Ask for name
        System.out.println("Enter a value for friend_name: ");
        String friend_name = scan.nextLine();
        // Ask for species
        System.out.println("Enter a value for type_name: ");
        String type_name = scan.nextLine();

        //Look for that species from parent table
        ResultSet rs = st.executeQuery( "SELECT type_id FROM paw_type " + "WHERE LOWER(type_name) = LOWER('" + type_name + "')");
        //species exists in parent
        if(rs.next()) {
            //get type_id
            int type_id = rs.getInt("type_id");
            st.executeQuery("INSERT INTO paw_friend VALUES(friend_seq.NEXTVAL, " + type_id + ", '" + friend_name + "')");
            System.out.println("Friend inserted");
        }
        else {
            System.out.println("That paw type does not exist.");
        }
    }

    public static void deletePawFriend() throws SQLException {
        System.out.println("Enter the friend_id you would like to delete: ");
        int friend = scan.nextInt();
        ResultSet rs = st.executeQuery("SELECT type_id FROM paw_friend WHERE friend_id = " + friend);

        if(rs.next()) {
            // extract id number
            int type_id = rs.getInt("type_id");
            //delete paw_friend
            st.executeQuery("DELETE FROM paw_friend WHERE friend_id = " + friend);
            //check paw_type
            ResultSet countRs = st.executeQuery("SELECT COUNT(*) AS total FROM paw_friend WHERE type_id = " + type_id);
            countRs.next();
            int total = countRs.getInt("total");

            if(total == 0) {
                st.executeQuery("DELETE FROM paw_type WHERE type_id = " + type_id);
                System.out.println("Paw friend deleted. Paw type also deleted because no other friends use it.");
            }
            else {
                System.out.println("Paw friend deleted. Paw type was kept because other friends still use it.");
            }
        }
        else {
            System.out.println("No paw friend found with that friend_id.");
        }
    }

    public static void updatePawType() throws SQLException {
        System.out.println("Enter the type_id you would like to update: ");
        int type_id = scan.nextInt();
        scan.nextLine();

        System.out.println("What new name you you like to update it to: ");
        String new_type_name = scan.nextLine();

        int rows = st.executeUpdate("UPDATE paw_type SET type_name = '" + new_type_name + "' WHERE type_id = " + type_id);

        if(rows > 0) {
            System.out.println("Updated successfully!");
        }
        else {
            System.out.println("No record found for that type_id");
        }
    }

    public static void viewPaw() throws SQLException {
        ResultSet rs = st.executeQuery("SELECT friend_name, type_name FROM paw_friend JOIN paw_type ON paw_friend.type_id = paw_type.type_id");
        while(rs.next()) {
            String friendName = rs.getString("friend_name");
            String typeName = rs.getString("type_name");

            System.out.println(friendName + " " + typeName);
        }
    }
}
