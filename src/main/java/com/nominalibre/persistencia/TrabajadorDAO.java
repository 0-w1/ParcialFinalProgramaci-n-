package com.nominalibre.persistencia;

import com.nominalibre.modelo.*;
import com.nominalibre.excepciones.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class TrabajadorDAO {
    public void guardar(Trabajador t) throws Exception {
        String q="INSERT INTO trabajador(documento,nombre,fecha_ingreso,tipo,salario_base,valor_contrato,horas,valor_hora) VALUES(?,?,?,?,?,?,?,?)";
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement(q)){
            llenar(p,t);p.executeUpdate();
        }
    }
    public void actualizar(Trabajador t) throws Exception {
        String q="UPDATE trabajador SET nombre=?,fecha_ingreso=?,tipo=?,salario_base=?,valor_contrato=?,horas=?,valor_hora=? WHERE documento=?";
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement(q)){
            p.setString(1,t.getNombre());p.setString(2,t.getFechaIngreso().toString());p.setString(3,t.getTipo());
            p.setObject(4,t instanceof EmpleadoPlanta ? ((EmpleadoPlanta)t).getSalarioBase():null);
            p.setObject(5,t instanceof Contratista ? ((Contratista)t).getValorContrato():null);
            p.setObject(6,t instanceof EmpleadoPorHoras ? ((EmpleadoPorHoras)t).getHoras():null);
            p.setObject(7,t instanceof EmpleadoPorHoras ? ((EmpleadoPorHoras)t).getValorHora():null);
            p.setString(8,t.getDocumento());p.executeUpdate();
        }
    }
    private void llenar(PreparedStatement p,Trabajador t)throws Exception{
        p.setString(1,t.getDocumento());p.setString(2,t.getNombre());p.setString(3,t.getFechaIngreso().toString());p.setString(4,t.getTipo());
        p.setObject(5,t instanceof EmpleadoPlanta?((EmpleadoPlanta)t).getSalarioBase():null);
        p.setObject(6,t instanceof Contratista?((Contratista)t).getValorContrato():null);
        p.setObject(7,t instanceof EmpleadoPorHoras?((EmpleadoPorHoras)t).getHoras():null);
        p.setObject(8,t instanceof EmpleadoPorHoras?((EmpleadoPorHoras)t).getValorHora():null);
    }
    public List<Trabajador> listar() throws Exception {
        List<Trabajador> r=new ArrayList<>();
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("SELECT * FROM trabajador ORDER BY nombre");ResultSet rs=p.executeQuery()){
            while(rs.next()){
                String tipo=rs.getString("tipo"); LocalDate f=LocalDate.parse(rs.getString("fecha_ingreso"));
                Trabajador t;
                switch(tipo){
                    case "PLANTA" -> t=new EmpleadoPlanta(rs.getString("documento"),rs.getString("nombre"),f,rs.getDouble("salario_base"));
                    case "CONTRATISTA" -> t=new Contratista(rs.getString("documento"),rs.getString("nombre"),f,rs.getDouble("valor_contrato"));
                    case "POR HORAS" -> t=new EmpleadoPorHoras(rs.getString("documento"),rs.getString("nombre"),f,rs.getInt("horas"),rs.getDouble("valor_hora"));
                    default -> throw new SQLException("Tipo de trabajador desconocido: "+tipo);
                }
                r.add(t);
            }
        }return r;
    }
    public void eliminar(String doc)throws Exception{
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("DELETE FROM trabajador WHERE documento=?")){p.setString(1,doc);p.executeUpdate();}
    }
    public boolean existe(String doc)throws Exception{
        try(Connection c=Database.conectar();PreparedStatement p=c.prepareStatement("SELECT 1 FROM trabajador WHERE documento=?")){p.setString(1,doc);try(ResultSet r=p.executeQuery()){return r.next();}}
    }
}
