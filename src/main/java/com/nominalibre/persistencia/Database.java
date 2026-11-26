package com.nominalibre.persistencia;

import java.sql.*;

public class Database {
    private static final String URL="jdbc:sqlite:nominalibre.db";
    public static Connection conectar() throws SQLException { return DriverManager.getConnection(URL); }
    public static void inicializar(){
        String[] sql={
          "PRAGMA foreign_keys=ON",
          "CREATE TABLE IF NOT EXISTS trabajador(documento TEXT PRIMARY KEY,nombre TEXT NOT NULL,fecha_ingreso TEXT NOT NULL,tipo TEXT NOT NULL,salario_base REAL,valor_contrato REAL,horas INTEGER,valor_hora REAL)",
          "CREATE TABLE IF NOT EXISTS pago(id INTEGER PRIMARY KEY AUTOINCREMENT,documento TEXT NOT NULL,mes TEXT NOT NULL,fecha_liquidacion TEXT NOT NULL,pago REAL NOT NULL,bono REAL NOT NULL,total REAL NOT NULL,UNIQUE(documento,mes),FOREIGN KEY(documento) REFERENCES trabajador(documento) ON DELETE CASCADE)"
        };
        try(Connection c=conectar();Statement st=c.createStatement()){for(String s:sql)st.execute(s);}
        catch(SQLException e){System.err.println("No se pudo inicializar la base de datos: "+e.getMessage());}
    }
}
