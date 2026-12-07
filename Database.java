package com.callidentifybd;
import java.sql.*;
import java.util.*;
public class Database {
 private static final String URL="jdbc:sqlite:callidentify.db";
 private static Connection open() throws SQLException { return DriverManager.getConnection(URL); }
 public static void init() {
  try(Connection c=open(); Statement s=c.createStatement()) {
   s.execute("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY, username TEXT UNIQUE, password TEXT)");
   s.execute("CREATE TABLE IF NOT EXISTS contacts(id INTEGER PRIMARY KEY, name TEXT, phone TEXT UNIQUE, category TEXT)");
   s.execute("CREATE TABLE IF NOT EXISTS history(id INTEGER PRIMARY KEY, phone TEXT, result TEXT, details TEXT, created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");
  } catch(Exception e){ e.printStackTrace(); }
 }
 public static boolean register(String u,String p) {
  try(Connection c=open(); PreparedStatement s=c.prepareStatement("INSERT INTO users(username,password) VALUES(?,?)")) {
   s.setString(1,u); s.setString(2,p); s.executeUpdate(); return true;
  } catch(Exception e){ return false; }
 }
 public static boolean login(String u,String p) {
  try(Connection c=open(); PreparedStatement s=c.prepareStatement("SELECT id FROM users WHERE username=? AND password=?")) {
   s.setString(1,u); s.setString(2,p); try(ResultSet r=s.executeQuery()){return r.next();}
  } catch(Exception e){return false;}
 }
 public static boolean saveContact(String n,String p,String cat) {
  try(Connection c=open(); PreparedStatement s=c.prepareStatement("INSERT INTO contacts(name,phone,category) VALUES(?,?,?)")) {
   s.setString(1,n); s.setString(2,p); s.setString(3,cat); s.executeUpdate(); return true;
  } catch(Exception e){return false;}
 }
 public static void updateContact(int id,String n,String p,String cat) {
  try(Connection c=open(); PreparedStatement s=c.prepareStatement("UPDATE contacts SET name=?,phone=?,category=? WHERE id=?")) {
   s.setString(1,n);s.setString(2,p);s.setString(3,cat);s.setInt(4,id);s.executeUpdate();
  } catch(Exception e){e.printStackTrace();}
 }
 public static void deleteContact(int id) {
  try(Connection c=open();PreparedStatement s=c.prepareStatement("DELETE FROM contacts WHERE id=?")){s.setInt(1,id);s.executeUpdate();}
  catch(Exception e){e.printStackTrace();}
 }
 public static String[] find(String phone) {
  try(Connection c=open();PreparedStatement s=c.prepareStatement("SELECT name,category FROM contacts WHERE phone=?")) {
   s.setString(1,phone);try(ResultSet r=s.executeQuery()){if(r.next())return new String[]{r.getString(1),r.getString(2)};}
  } catch(Exception e){e.printStackTrace();} return null;
 }
 public static List<String[]> contacts() {
  List<String[]> a=new ArrayList<>();
  try(Connection c=open();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id,name,phone,category FROM contacts ORDER BY id DESC")){
   while(r.next())a.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4)});
  }catch(Exception e){e.printStackTrace();}return a;
 }
 public static void addHistory(String phone,String result,String details) {
  try(Connection c=open();PreparedStatement s=c.prepareStatement("INSERT INTO history(phone,result,details) VALUES(?,?,?)")){
   s.setString(1,phone);s.setString(2,result);s.setString(3,details);s.executeUpdate();
  }catch(Exception e){e.printStackTrace();}
 }
 public static List<String[]> history() {
  List<String[]> a=new ArrayList<>();
  try(Connection c=open();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT phone,result,details,created_at FROM history ORDER BY id DESC")){
   while(r.next())a.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4)});
  }catch(Exception e){e.printStackTrace();}return a;
 }
 public static void clearHistory(){try(Connection c=open();Statement s=c.createStatement()){s.executeUpdate("DELETE FROM history");}catch(Exception e){e.printStackTrace();}}
}