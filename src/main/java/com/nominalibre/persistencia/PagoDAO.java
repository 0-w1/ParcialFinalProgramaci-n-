package com.nominalibre.persistencia;

import com.nominalibre.modelo.Pago;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PagoDAO {
    public void guardar(Pago p)throws Exception{
        String q="INSERT INTO pago(documento,mes,fecha_liquidacion,pago,bono,total) VALUES(?,?,?,?,?,?)";
        try(Connection c=Database.conectar();PreparedStatement s=c.prepareStatement(q)){
            s.setString(1,p.getDocumento());s.setString(2,p.getMes());s.setString(3,p.getFecha().toString());
            s.setDouble(4,p.getPago());s.setDouble(5,p.getBono());s.setDouble(6,p.getTotal());s.executeUpdate();
        }
    }
    public List<Object[]> listar()throws Exception{
        List<Object[]> l=new ArrayList<>();
        String q="SELECT p.id,p.documento,t.nombre,t.tipo,p.mes,p.pago,p.bono,p.total FROM pago p JOIN trabajador t ON p.documento=t.documento ORDER BY p.mes DESC";
        try(Connection c=Database.conectar();PreparedStatement s=c.prepareStatement(q);ResultSet r=s.executeQuery()){
            while(r.next())l.add(new Object[]{r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getDouble(6),r.getDouble(7),r.getDouble(8)});
        }return l;
    }
    public Map<String,Double> totalPorTipo(String mes)throws Exception{
        Map<String,Double> m=new LinkedHashMap<>();
        String q="SELECT t.tipo,SUM(p.total) FROM pago p JOIN trabajador t ON p.documento=t.documento WHERE p.mes=? GROUP BY t.tipo";
        try(Connection c=Database.conectar();PreparedStatement s=c.prepareStatement(q)){s.setString(1,mes);try(ResultSet r=s.executeQuery()){while(r.next())m.put(r.getString(1),r.getDouble(2));}}
        return m;
    }
    public List<String> sinLiquidar(String mes)throws Exception{
        List<String> l=new ArrayList<>();
        String q="SELECT documento,nombre FROM trabajador WHERE documento NOT IN (SELECT documento FROM pago WHERE mes=?) ORDER BY nombre";
        try(Connection c=Database.conectar();PreparedStatement s=c.prepareStatement(q)){s.setString(1,mes);try(ResultSet r=s.executeQuery()){while(r.next())l.add(r.getString(1)+" - "+r.getString(2));}}
        return l;
    }
}
